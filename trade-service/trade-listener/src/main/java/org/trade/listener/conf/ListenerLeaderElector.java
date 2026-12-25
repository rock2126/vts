package org.trade.listener.conf;

import io.micrometer.core.instrument.Gauge;
import io.micrometer.core.instrument.MeterRegistry;
import jakarta.annotation.PreDestroy;
import lombok.extern.slf4j.Slf4j;
import org.springblade.core.redis.cache.BladeRedis;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.lang.management.ManagementFactory;
import java.net.InetAddress;
import java.time.Duration;
import java.util.Collections;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Lightweight Redis-lease leader election for trade-listener HA deployments.
 * Uses SET NX PX for acquisition and Lua compare-and-renew / compare-and-release
 * so only one active leader maintains WebSocket market subscriptions and quote
 * processing while standby replicas remain hot-ready for automatic failover.
 */
@Slf4j
@Component
public class ListenerLeaderElector {

	public static final String DEFAULT_LOCK_KEY = "vts:trade-listener:leader";
	public static final long DEFAULT_LEASE_MS = 30_000L;

	private static final DefaultRedisScript<Long> RENEW_SCRIPT = createLongScript(
		"if redis.call('GET', KEYS[1]) == ARGV[1] then " +
			"return redis.call('PEXPIRE', KEYS[1], tonumber(ARGV[2])) " +
			"else return 0 end"
	);

	private static final DefaultRedisScript<Long> RELEASE_SCRIPT = createLongScript(
		"if redis.call('GET', KEYS[1]) == ARGV[1] then " +
			"return redis.call('DEL', KEYS[1]) " +
			"else return 0 end"
	);

	@Autowired(required = false)
	private BladeRedis bladeRedis;

	@Value("${vts.listener.leader-election.enabled:true}")
	private boolean enabled = true;

	@Value("${vts.listener.leader-election.lock-key:" + DEFAULT_LOCK_KEY + "}")
	private String lockKey = DEFAULT_LOCK_KEY;

	@Value("${vts.listener.leader-election.lease-ms:" + DEFAULT_LEASE_MS + "}")
	private long leaseMs = DEFAULT_LEASE_MS;

	private final String instanceId;
	private final Object electionLock = new Object();
	private final AtomicBoolean leader = new AtomicBoolean(false);
	private final AtomicBoolean shuttingDown = new AtomicBoolean(false);
	private final AtomicBoolean redisUnavailableWarned = new AtomicBoolean(false);
	private final AtomicLong lastRenewEpochMs = new AtomicLong(0L);
	private final AtomicLong acquireCount = new AtomicLong(0L);
	private final AtomicLong lossCount = new AtomicLong(0L);
	private final AtomicLong errorCount = new AtomicLong(0L);

	public ListenerLeaderElector() {
		this(buildDefaultInstanceId());
	}

	ListenerLeaderElector(String instanceId) {
		this.instanceId = instanceId;
	}

	ListenerLeaderElector(BladeRedis bladeRedis, boolean enabled, String lockKey, long leaseMs, String instanceId) {
		this.bladeRedis = bladeRedis;
		this.enabled = enabled;
		this.lockKey = (lockKey == null || lockKey.isBlank()) ? DEFAULT_LOCK_KEY : lockKey;
		this.leaseMs = leaseMs > 0 ? leaseMs : DEFAULT_LEASE_MS;
		this.instanceId = (instanceId == null || instanceId.isBlank()) ? buildDefaultInstanceId() : instanceId;
	}

	@Autowired(required = false)
	public void bindMetrics(MeterRegistry meterRegistry) {
		if (meterRegistry == null) {
			return;
		}
		Gauge.builder("vts.listener.leader.active", this, e -> e.isLeader() ? 1.0 : 0.0)
			.description("Whether this trade-listener instance currently holds leadership (1=leader, 0=standby)")
			.register(meterRegistry);
		Gauge.builder("vts.listener.leader.acquisitions", acquireCount, AtomicLong::doubleValue)
			.description("Total number of times this instance acquired trade-listener leadership")
			.register(meterRegistry);
		Gauge.builder("vts.listener.leader.losses", lossCount, AtomicLong::doubleValue)
			.description("Total number of times this instance lost trade-listener leadership")
			.register(meterRegistry);
		Gauge.builder("vts.listener.leader.errors", errorCount, AtomicLong::doubleValue)
			.description("Total number of Redis errors encountered during trade-listener leader election")
			.register(meterRegistry);
	}

	/**
	 * Periodic heartbeat to acquire or renew the Redis leader lease.
	 */
	@Scheduled(fixedDelayString = "${vts.listener.leader-election.renew-interval-ms:5000}")
	public void renewLease() {
		tryAcquireOrRenew();
	}

	/**
	 * Attempts to acquire or renew leadership atomically via Redis SET NX PX / Lua PEXPIRE.
	 *
	 * @return true if this instance is the active leader, false if standby or failed closed.
	 */
	public boolean tryAcquireOrRenew() {
		if (shuttingDown.get()) {
			return false;
		}
		if (!enabled) {
			leader.set(true);
			return true;
		}
		StringRedisTemplate stringRedisTemplate = resolveStringRedisTemplate();
		if (stringRedisTemplate == null) {
			if (redisUnavailableWarned.compareAndSet(false, true)) {
				log.warn("Listener leader election Redis client unavailable; falling back to active leader mode (instanceId={})", instanceId);
			}
			leader.set(true);
			return true;
		}

		synchronized (electionLock) {
			if (shuttingDown.get()) {
				return false;
			}
			long effectiveLeaseMs = leaseMs > 0 ? leaseMs : DEFAULT_LEASE_MS;
			String effectiveLockKey = (lockKey == null || lockKey.isBlank()) ? DEFAULT_LOCK_KEY : lockKey;
			try {
				if (leader.get()) {
					Long renewed = stringRedisTemplate.execute(
						RENEW_SCRIPT,
						Collections.singletonList(effectiveLockKey),
						instanceId,
						String.valueOf(effectiveLeaseMs)
					);
					if (Long.valueOf(1L).equals(renewed)) {
						lastRenewEpochMs.set(System.currentTimeMillis());
						return true;
					}
					Boolean reacquired = stringRedisTemplate.opsForValue().setIfAbsent(
						effectiveLockKey,
						instanceId,
						Duration.ofMillis(effectiveLeaseMs)
					);
					if (Boolean.TRUE.equals(reacquired)) {
						leader.set(true);
						lastRenewEpochMs.set(System.currentTimeMillis());
						acquireCount.incrementAndGet();
						log.info("Re-acquired trade-listener leadership lockKey={}, instanceId={}, leaseMs={}",
							effectiveLockKey, instanceId, effectiveLeaseMs);
						return true;
					}
					leader.set(false);
					lossCount.incrementAndGet();
					log.warn("Lost trade-listener leadership lockKey={}, instanceId={}; transitioning to standby",
						effectiveLockKey, instanceId);
					return false;
				} else {
					Boolean acquired = stringRedisTemplate.opsForValue().setIfAbsent(
						effectiveLockKey,
						instanceId,
						Duration.ofMillis(effectiveLeaseMs)
					);
					if (Boolean.TRUE.equals(acquired)) {
						leader.set(true);
						lastRenewEpochMs.set(System.currentTimeMillis());
						acquireCount.incrementAndGet();
						log.info("Acquired trade-listener leadership lockKey={}, instanceId={}, leaseMs={}",
							effectiveLockKey, instanceId, effectiveLeaseMs);
						return true;
					}
					return false;
				}
			} catch (Exception e) {
				errorCount.incrementAndGet();
				boolean wasLeader = leader.getAndSet(false);
				if (wasLeader) {
					lossCount.incrementAndGet();
				}
				log.error("Trade-listener leader election Redis error (stepping down to standby) lockKey={}, instanceId={}: {}",
					effectiveLockKey, instanceId, e.getMessage());
				return false;
			}
		}
	}

	/**
	 * Gracefully releases leadership on shutdown using Lua compare-and-delete so we never
	 * delete a lease owned by another replica.
	 */
	@PreDestroy
	public void release() {
		shuttingDown.set(true);
		synchronized (electionLock) {
			boolean wasLeader = leader.getAndSet(false);
			if (!enabled || !wasLeader) {
				return;
			}
			StringRedisTemplate stringRedisTemplate = resolveStringRedisTemplate();
			if (stringRedisTemplate == null) {
				return;
			}
			String effectiveLockKey = (lockKey == null || lockKey.isBlank()) ? DEFAULT_LOCK_KEY : lockKey;
			try {
				Long released = stringRedisTemplate.execute(
					RELEASE_SCRIPT,
					Collections.singletonList(effectiveLockKey),
					instanceId
				);
				if (Long.valueOf(1L).equals(released)) {
					log.info("Released trade-listener leadership lockKey={}, instanceId={}", effectiveLockKey, instanceId);
				} else {
					log.info("Skipped releasing trade-listener leadership (lease already expired or owned elsewhere) lockKey={}, instanceId={}",
						effectiveLockKey, instanceId);
				}
			} catch (Exception e) {
				errorCount.incrementAndGet();
				log.warn("Failed to release trade-listener leadership lockKey={}, instanceId={}: {}",
					effectiveLockKey, instanceId, e.getMessage());
			}
		}
	}

	public boolean isLeader() {
		if (shuttingDown.get()) {
			return false;
		}
		if (!enabled) {
			return true;
		}
		return leader.get();
	}

	public String getInstanceId() {
		return instanceId;
	}

	public String getLockKey() {
		return lockKey;
	}

	public long getLeaseMs() {
		return leaseMs;
	}

	public boolean isEnabled() {
		return enabled;
	}

	public long getLastRenewEpochMs() {
		return lastRenewEpochMs.get();
	}

	public long getAcquireCount() {
		return acquireCount.get();
	}

	public long getLossCount() {
		return lossCount.get();
	}

	public long getErrorCount() {
		return errorCount.get();
	}

	static DefaultRedisScript<Long> getRenewScript() {
		return RENEW_SCRIPT;
	}

	static DefaultRedisScript<Long> getReleaseScript() {
		return RELEASE_SCRIPT;
	}

	private StringRedisTemplate resolveStringRedisTemplate() {
		if (bladeRedis == null) {
			return null;
		}
		return bladeRedis.getStringRedisTemplate();
	}

	private static DefaultRedisScript<Long> createLongScript(String scriptText) {
		DefaultRedisScript<Long> script = new DefaultRedisScript<>();
		script.setScriptText(scriptText);
		script.setResultType(Long.class);
		return script;
	}

	private static String buildDefaultInstanceId() {
		String host = "unknown";
		try {
			host = InetAddress.getLocalHost().getHostName();
		} catch (Exception ignored) {
			// fallback to unknown
		}
		String jvm = ManagementFactory.getRuntimeMXBean().getName();
		return host + "-" + jvm + "-" + UUID.randomUUID().toString().substring(0, 8);
	}
}
