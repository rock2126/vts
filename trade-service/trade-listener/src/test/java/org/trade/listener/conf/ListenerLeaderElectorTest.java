package org.trade.listener.conf;

import io.micrometer.core.instrument.simple.SimpleMeterRegistry;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springblade.core.redis.cache.BladeRedis;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ValueOperations;
import org.springframework.data.redis.core.script.RedisScript;
import org.trade.listener.job.SubscribeMarketCron;
import org.trade.listener.service.IRedisService;
import org.trade.listener.ws.WebSocketConnectCorn;
import org.trade.listener.ws.WebSocketService;

import java.lang.reflect.Field;
import java.time.Duration;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class ListenerLeaderElectorTest {

	@AfterEach
	void tearDown() {
		SubscribeMarketCron.symbolOldSet.clear();
	}

	@Test
	void leaderAcquisitionRenewalContentionFailoverAndRelease() {
		FakeLeaseRedis fakeRedis = new FakeLeaseRedis(1_000_000L);
		BladeRedis bladeRedis = fakeRedis.asBladeRedis();

		ListenerLeaderElector node1 = new ListenerLeaderElector(bladeRedis, true, "vts:test:leader", 30_000L, "node-1");
		ListenerLeaderElector node2 = new ListenerLeaderElector(bladeRedis, true, "vts:test:leader", 30_000L, "node-2");

		// Node 1 acquires initial lease
		assertTrue(node1.tryAcquireOrRenew());
		assertTrue(node1.isLeader());
		assertEquals(1L, node1.getAcquireCount());

		// Node 2 remains standby while node 1 holds lease
		assertFalse(node2.tryAcquireOrRenew());
		assertFalse(node2.isLeader());
		assertEquals(0L, node2.getAcquireCount());

		// Advance 20s and renew node 1 lease before 30s expiry
		fakeRedis.advanceMillis(20_000L);
		assertTrue(node1.tryAcquireOrRenew());
		assertTrue(node1.isLeader());

		// Advance another 20s (40s total, 20s after renew): node 1 still holds lease, node 2 still standby
		fakeRedis.advanceMillis(20_000L);
		assertFalse(node2.tryAcquireOrRenew());

		// Advance 35s without node 1 renewing: lease expires -> node 2 automatically takes over!
		fakeRedis.advanceMillis(35_000L);
		assertTrue(node2.tryAcquireOrRenew());
		assertTrue(node2.isLeader());
		assertEquals(1L, node2.getAcquireCount());

		// Fencing check: node 1 tries to renew, Lua script rejects it and node 1 steps down
		assertFalse(node1.tryAcquireOrRenew());
		assertFalse(node1.isLeader());
		assertEquals(1L, node1.getLossCount());

		// Fencing check on release: node 1 shutdown must NOT delete node 2's lease
		node1.release();
		assertEquals("node-2", fakeRedis.getOwner("vts:test:leader"));

		// Node 2 graceful release clears the lock so another replica can immediately take over
		node2.release();
		assertFalse(node2.isLeader());
		assertEquals(null, fakeRedis.getOwner("vts:test:leader"));

		ListenerLeaderElector node3 = new ListenerLeaderElector(bladeRedis, true, "vts:test:leader", 30_000L, "node-3");
		assertTrue(node3.tryAcquireOrRenew());
		assertTrue(node3.isLeader());
	}

	@Test
	void disabledElectionAndNullRedisFallbackSafelyToLeader() {
		ListenerLeaderElector disabled = new ListenerLeaderElector(null, false, "vts:test:leader", 30_000L, "node-disabled");
		assertTrue(disabled.isLeader());
		assertTrue(disabled.tryAcquireOrRenew());
		disabled.release();
		assertFalse(disabled.isLeader());

		ListenerLeaderElector noRedis = new ListenerLeaderElector(null, true, "vts:test:leader", 30_000L, "node-no-redis");
		assertTrue(noRedis.tryAcquireOrRenew());
		assertTrue(noRedis.isLeader());
		noRedis.release();
		assertFalse(noRedis.isLeader());
	}

	@Test
	@SuppressWarnings("unchecked")
	void redisFailureStepsDownFailClosedAndRecordsErrorMetric() {
		BladeRedis bladeRedis = mock(BladeRedis.class);
		StringRedisTemplate template = mock(StringRedisTemplate.class);
		ValueOperations<String, String> valueOps = mock(ValueOperations.class);
		when(bladeRedis.getStringRedisTemplate()).thenReturn(template);
		when(template.opsForValue()).thenReturn(valueOps);
		when(valueOps.setIfAbsent(anyString(), anyString(), any(Duration.class))).thenReturn(true);

		SimpleMeterRegistry registry = new SimpleMeterRegistry();
		ListenerLeaderElector elector = new ListenerLeaderElector(bladeRedis, true, "vts:test:leader", 30_000L, "node-err");
		elector.bindMetrics(registry);

		assertTrue(elector.tryAcquireOrRenew());
		assertEquals(1.0, registry.get("vts.listener.leader.active").gauge().value());

		when(template.execute(any(RedisScript.class), anyList(), any(), any()))
			.thenThrow(new RuntimeException("Redis connection refused"));

		assertFalse(elector.tryAcquireOrRenew());
		assertFalse(elector.isLeader());
		assertEquals(1L, elector.getErrorCount());
		assertEquals(1L, elector.getLossCount());
		assertEquals(0.0, registry.get("vts.listener.leader.active").gauge().value());
		assertEquals(1.0, registry.get("vts.listener.leader.errors").gauge().value());
	}

	@Test
	void subscribeMarketCronAndWebSocketConnectCornOnlyRunOnActiveLeader() throws Exception {
		FakeLeaseRedis fakeRedis = new FakeLeaseRedis(2_000_000L);
		BladeRedis bladeRedis = fakeRedis.asBladeRedis();

		ListenerLeaderElector leader1 = new ListenerLeaderElector(bladeRedis, true, "vts:test:ha", 30_000L, "replica-1");
		ListenerLeaderElector leader2 = new ListenerLeaderElector(bladeRedis, true, "vts:test:ha", 30_000L, "replica-2");
		assertTrue(leader1.tryAcquireOrRenew());

		// Replica 2 (standby) should disconnect if previously connected and skip subscribe/reconnect
		WebSocketService ws2 = mock(WebSocketService.class);
		when(ws2.isConnected()).thenReturn(true);
		IRedisService redisService2 = mock(IRedisService.class);

		SubscribeMarketCron.symbolOldSet.add("/000000/symbol/XAUUSD/1");

		WebSocketConnectCorn wsCron2 = new WebSocketConnectCorn();
		inject(wsCron2, "webSocketService", ws2);
		inject(wsCron2, "leaderElector", leader2);

		SubscribeMarketCron subCron2 = new SubscribeMarketCron();
		inject(subCron2, "webSocketService", ws2);
		inject(subCron2, "redisService", redisService2);
		inject(subCron2, "bladeRedis", bladeRedis);
		inject(subCron2, "leaderElector", leader2);

		wsCron2.reconnect();
		verify(ws2, times(1)).disconnect();
		verify(ws2, never()).sendPing();
		verify(ws2, never()).connect();
		assertTrue(SubscribeMarketCron.symbolOldSet.isEmpty());

		subCron2.syncMarketOnOff();
		verify(redisService2, never()).getKeys(anyString());

		// Failover: replica 1 releases leadership -> replica 2 takes over and runs normally
		leader1.release();
		when(ws2.isConnected()).thenReturn(false);
		wsCron2.reconnect();
		verify(ws2, times(1)).connect();

		when(ws2.isConnected()).thenReturn(true);
		when(redisService2.getKeys(anyString())).thenReturn(Collections.emptyList());
		subCron2.syncMarketOnOff();
		verify(redisService2, times(2)).getKeys(anyString());
	}

	private static void inject(Object target, String fieldName, Object value) throws Exception {
		Field field = target.getClass().getDeclaredField(fieldName);
		field.setAccessible(true);
		field.set(target, value);
	}

	/**
	 * Minimal in-memory Redis lease simulator supporting SET NX PX, Lua compare-and-renew, and Lua compare-and-delete.
	 */
	private static final class FakeLeaseRedis {
		private final AtomicLong clockMs;
		private final Map<String, LeaseEntry> store = new ConcurrentHashMap<>();

		FakeLeaseRedis(long initialMs) {
			this.clockMs = new AtomicLong(initialMs);
		}

		void advanceMillis(long deltaMs) {
			clockMs.addAndGet(deltaMs);
		}

		String getOwner(String key) {
			LeaseEntry entry = store.get(key);
			if (entry == null || clockMs.get() >= entry.expiresAtMs) {
				store.remove(key);
				return null;
			}
			return entry.owner;
		}

		@SuppressWarnings("unchecked")
		BladeRedis asBladeRedis() {
			BladeRedis bladeRedis = mock(BladeRedis.class);
			ValueOperations<String, String> valueOps = mock(ValueOperations.class);

			when(valueOps.setIfAbsent(anyString(), anyString(), any(Duration.class))).thenAnswer(inv -> {
				String key = inv.getArgument(0);
				String owner = inv.getArgument(1);
				Duration ttl = inv.getArgument(2);
				long now = clockMs.get();
				LeaseEntry existing = store.get(key);
				if (existing != null && now < existing.expiresAtMs) {
					return false;
				}
				store.put(key, new LeaseEntry(owner, now + ttl.toMillis()));
				return true;
			});

			StringRedisTemplate template = new StringRedisTemplate() {
				@Override
				public ValueOperations<String, String> opsForValue() {
					return valueOps;
				}

				@Override
				public <T> T execute(RedisScript<T> script, List<String> keys, Object... args) {
					String key = keys.get(0);
					long now = clockMs.get();
					LeaseEntry existing = store.get(key);
					if (script == ListenerLeaderElector.getRenewScript()) {
						String owner = String.valueOf(args[0]);
						long leaseMs = Long.parseLong(String.valueOf(args[1]));
						if (existing != null && now < existing.expiresAtMs && existing.owner.equals(owner)) {
							store.put(key, new LeaseEntry(owner, now + leaseMs));
							return (T) Long.valueOf(1L);
						}
						return (T) Long.valueOf(0L);
					}
					if (script == ListenerLeaderElector.getReleaseScript()) {
						String owner = String.valueOf(args[0]);
						if (existing != null && now < existing.expiresAtMs && existing.owner.equals(owner)) {
							store.remove(key);
							return (T) Long.valueOf(1L);
						}
						return (T) Long.valueOf(0L);
					}
					return (T) Long.valueOf(0L);
				}
			};
			when(bladeRedis.getStringRedisTemplate()).thenReturn(template);
			return bladeRedis;
		}

		private static final class LeaseEntry {
			final String owner;
			final long expiresAtMs;

			LeaseEntry(String owner, long expiresAtMs) {
				this.owner = owner;
				this.expiresAtMs = expiresAtMs;
			}
		}
	}
}
