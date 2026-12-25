package org.trade.listener.service.impl;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import io.micrometer.core.instrument.simple.SimpleMeterRegistry;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springblade.common.constant.RedisKey;
import org.springblade.core.redis.cache.BladeRedis;
import org.springframework.data.redis.core.ZSetOperations;
import org.trade.core.entity.BagOrderEntity;
import org.trade.core.entity.SymbolConfEntity;
import org.trade.core.enums.MarginType;
import org.trade.core.enums.TradeDirection;
import org.trade.listener.conf.StaticCache;
import org.trade.listener.service.IOrderService;
import org.trade.listener.service.IRedisService;

import java.lang.reflect.Field;
import java.math.BigDecimal;
import java.util.Collections;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyDouble;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class ListenerThreadPoolObservabilityTest {

	private ThreadPoolExecutor originalMarginPool;
	private ThreadPoolExecutor originalLimitPool;

	@BeforeEach
	void setUp() {
		originalMarginPool = OrderMarginListenerImpl.orderProfitThreadPool;
		originalLimitPool = OrderLimitListenerImpl.orderLimitThreadPool;
		OrderMarginListenerImpl.resetMetricsForTest();
		OrderLimitListenerImpl.resetMetricsForTest();
		StaticCache.bagOrderMap.clear();
	}

	@AfterEach
	void tearDown() {
		if (OrderMarginListenerImpl.orderProfitThreadPool != originalMarginPool) {
			OrderMarginListenerImpl.orderProfitThreadPool.shutdownNow();
			OrderMarginListenerImpl.orderProfitThreadPool = originalMarginPool;
		}
		if (OrderLimitListenerImpl.orderLimitThreadPool != originalLimitPool) {
			OrderLimitListenerImpl.orderLimitThreadPool.shutdownNow();
			OrderLimitListenerImpl.orderLimitThreadPool = originalLimitPool;
		}
		OrderMarginListenerImpl.resetMetricsForTest();
		OrderLimitListenerImpl.resetMetricsForTest();
		StaticCache.bagOrderMap.clear();
	}

	@Test
	void marginPoolAppliesCallerRunsBackpressureAndExposesMetrics() throws Exception {
		ThreadPoolExecutor smallPool = OrderMarginListenerImpl.createBoundedExecutor(1, 1, 2);
		OrderMarginListenerImpl.orderProfitThreadPool = smallPool;

		IOrderService orderService = mock(IOrderService.class);
		CountDownLatch workerOccupied = new CountDownLatch(1);
		CountDownLatch releaseWorker = new CountDownLatch(1);
		AtomicInteger totalExecuted = new AtomicInteger(0);

		// Occupy the single worker thread deterministically before submitting business tasks
		smallPool.execute(() -> {
			workerOccupied.countDown();
			try {
				releaseWorker.await(5, TimeUnit.SECONDS);
			} catch (InterruptedException ignored) {
				Thread.currentThread().interrupt();
			}
		});
		assertTrue(workerOccupied.await(5, TimeUnit.SECONDS));

		doAnswer(inv -> {
			totalExecuted.incrementAndGet();
			return null;
		}).when(orderService).profitOrLoss(any(), any(), any(), any(), any(), any(), any(), any(), any(), any(), any(), any(), any(), any());

		OrderMarginListenerImpl listener = new OrderMarginListenerImpl();
		inject(listener, "orderService", orderService);
		listener.configureThresholdsForTest(1, 2, 10_000L);

		SimpleMeterRegistry registry = new SimpleMeterRegistry();
		listener.bindMetrics(registry);

		// Populate 3 bag orders: 2 fill the bounded queue, 3rd triggers caller-runs backpressure deterministically
		ConcurrentHashMap<Object, Object> bagOrders = new ConcurrentHashMap<>();
		SymbolConfEntity conf = new SymbolConfEntity();
		conf.setContractSize(1);
		conf.setProfitCurrency("USD");
		String confJson = JSON.toJSONString(conf);
		for (long i = 1; i <= 3; i++) {
			BagOrderEntity bo = new BagOrderEntity();
			bo.setId(i);
			bo.setTradeAccountId(100L);
			bo.setAccountGroupId(1L);
			bo.setSymbol("XAUUSD");
			bo.setBuySell(TradeDirection.BUY);
			bo.setMarginType(MarginType.CROSS_MARGIN);
			bo.setStartPrice(new BigDecimal("2500.00"));
			bo.setOrderVolume(BigDecimal.ONE);
			bo.setHandlingFees(BigDecimal.ZERO);
			bo.setPaidHandlingFees(BigDecimal.ZERO);
			bo.setInterestFees(BigDecimal.ZERO);
			bo.setConf(confJson);
			bagOrders.put(String.valueOf(i), bo);
		}
		StaticCache.bagOrderMap.put(RedisKey.BAG_ORDER_ORDERS + ":XAUUSD:1", bagOrders);

		// 3rd task runs synchronously on caller thread via caller-runs backpressure without throwing
		int count = listener.orderProfitThread(new BigDecimal("2501.00"), new BigDecimal("2500.50"), "XAUUSD", "1");
		assertEquals(3, count);

		OrderMarginListenerImpl.PoolMetricsSnapshot snapshot = listener.getPoolMetricsSnapshot();
		assertEquals(OrderMarginListenerImpl.POOL_NAME, snapshot.getPoolName());
		assertEquals(3L, snapshot.getSubmittedTasks());
		assertEquals(1L, snapshot.getRejectedOrThrottledTasks(), "Expected exactly 1 backpressure caller-run task");
		assertTrue(snapshot.getWarnAlerts() + snapshot.getCriticalAlerts() >= 1L, "Expected backlog threshold alert");
		assertEquals(3.0, registry.get("vts.listener.pool.submitted").tag("pool", "order-margin").gauge().value());
		assertEquals(1.0, registry.get("vts.listener.pool.rejected").tag("pool", "order-margin").gauge().value());

		// Unblock worker and verify all 3 tasks ran (zero silent drops!)
		releaseWorker.countDown();
		smallPool.shutdown();
		assertTrue(smallPool.awaitTermination(5, TimeUnit.SECONDS));
		assertEquals(3, totalExecuted.get());
	}

	@Test
	void marginPoolRateLimitsBacklogAlertsAndHandlesTaskFailures() throws Exception {
		ThreadPoolExecutor smallPool = OrderMarginListenerImpl.createBoundedExecutor(1, 1, 10);
		OrderMarginListenerImpl.orderProfitThreadPool = smallPool;

		OrderMarginListenerImpl listener = new OrderMarginListenerImpl();
		listener.configureThresholdsForTest(1, 3, 60_000L);

		// Hold worker thread so queue builds up
		CountDownLatch started = new CountDownLatch(1);
		CountDownLatch release = new CountDownLatch(1);
		smallPool.execute(() -> {
			started.countDown();
			try {
				release.await(5, TimeUnit.SECONDS);
			} catch (InterruptedException ignored) {
				Thread.currentThread().interrupt();
			}
		});
		assertTrue(started.await(5, TimeUnit.SECONDS));

		// Queue 2 items -> reaches warn threshold (1), below critical (3)
		smallPool.execute(() -> {});
		smallPool.execute(() -> {});

		long baseTime = 1_700_000_000_000L;
		listener.checkQueueBacklog(smallPool, baseTime, "EURUSD", "1");
		listener.checkQueueBacklog(smallPool, baseTime + 5_000L, "EURUSD", "1"); // rate-limited
		assertEquals(1L, listener.getPoolMetricsSnapshot().getWarnAlerts());

		listener.checkQueueBacklog(smallPool, baseTime + 65_000L, "EURUSD", "1"); // outside rate-limit window
		assertEquals(2L, listener.getPoolMetricsSnapshot().getWarnAlerts());

		// Queue 2 more -> reaches critical threshold (3)
		smallPool.execute(() -> {});
		smallPool.execute(() -> {});
		listener.checkQueueBacklog(smallPool, baseTime + 66_000L, "EURUSD", "1");
		listener.checkQueueBacklog(smallPool, baseTime + 70_000L, "EURUSD", "1"); // rate-limited
		assertEquals(1L, listener.getPoolMetricsSnapshot().getCriticalAlerts());

		release.countDown();
		smallPool.shutdown();
		assertTrue(smallPool.awaitTermination(5, TimeUnit.SECONDS));

		// Submitting to a shut-down pool should increment rejected count without throwing
		assertDoesNotThrow(() -> smallPool.execute(() -> {}));
		assertEquals(1L, listener.getPoolMetricsSnapshot().getRejectedOrThrottledTasks());
	}

	@Test
	@SuppressWarnings("unchecked")
	void limitPoolAppliesBackpressureTracksFailuresAndExposesMicrometerMetrics() throws Exception {
		ThreadPoolExecutor smallPool = OrderLimitListenerImpl.createBoundedExecutor(1, 1, 1);
		OrderLimitListenerImpl.orderLimitThreadPool = smallPool;

		IRedisService redisService = mock(IRedisService.class);
		BladeRedis bladeRedis = mock(BladeRedis.class);
		ZSetOperations<String, Object> zSetOps = mock(ZSetOperations.class);
		when(bladeRedis.getZSetOps()).thenReturn(zSetOps);

		CountDownLatch workerOccupied = new CountDownLatch(1);
		CountDownLatch releaseWorker = new CountDownLatch(1);
		AtomicInteger calls = new AtomicInteger(0);

		// Occupy single worker thread deterministically so queue capacity (1) fills cleanly
		smallPool.execute(() -> {
			workerOccupied.countDown();
			try {
				releaseWorker.await(5, TimeUnit.SECONDS);
			} catch (InterruptedException ignored) {
				Thread.currentThread().interrupt();
			}
		});
		assertTrue(workerOccupied.await(5, TimeUnit.SECONDS));

		when(zSetOps.reverseRangeByScoreWithScores(anyString(), anyDouble(), anyDouble())).thenAnswer(inv -> {
			int callNum = calls.incrementAndGet();
			if (callNum == 2) {
				throw new RuntimeException("Simulated Redis timeout");
			}
			return Collections.emptySet();
		});

		String key = RedisKey.ORDER_LIMIT + ":XAUUSD:1:BUY";
		// 2 keys: 1 fills queue (capacity=1), 2nd triggers caller-runs backpressure deterministically
		when(redisService.getKeys("trade:order")).thenReturn(java.util.Arrays.asList(key, key));

		OrderLimitListenerImpl limitListener = new OrderLimitListenerImpl();
		inject(limitListener, "redisService", redisService);
		inject(limitListener, "bladeRedis", bladeRedis);
		limitListener.configureThresholdsForTest(1, 2, 10_000L);

		SimpleMeterRegistry registry = new SimpleMeterRegistry();
		limitListener.bindMetrics(registry);

		JSONObject priceJson = JSON.parseObject("{\"id\":\"1\",\"sell\":[{\"price\":2500.00,\"amount\":10}],\"buy\":[{\"price\":2499.50,\"amount\":10}]}");

		assertDoesNotThrow(() -> limitListener.orderLimitThread(priceJson, "XAUUSD", "1"));

		releaseWorker.countDown();
		smallPool.shutdown();
		assertTrue(smallPool.awaitTermination(5, TimeUnit.SECONDS));

		OrderMarginListenerImpl.PoolMetricsSnapshot snap = limitListener.getPoolMetricsSnapshot();
		assertEquals(OrderLimitListenerImpl.POOL_NAME, snap.getPoolName());
		assertEquals(2L, snap.getSubmittedTasks());
		assertEquals(1L, snap.getRejectedOrThrottledTasks(), "Expected exactly 1 backpressure caller-run task");
		assertEquals(1L, snap.getFailedTasks(), "Expected 1 caught task failure");
		assertEquals(2, calls.get(), "Both tasks should execute without silent drop");
		assertEquals(2.0, registry.get("vts.listener.pool.submitted").tag("pool", "order-limit").gauge().value());
		assertEquals(1.0, registry.get("vts.listener.pool.rejected").tag("pool", "order-limit").gauge().value());
		assertEquals(1.0, registry.get("vts.listener.pool.failed").tag("pool", "order-limit").gauge().value());
	}

	private static void inject(Object target, String name, Object value) throws Exception {
		Field field = target.getClass().getDeclaredField(name);
		field.setAccessible(true);
		field.set(target, value);
	}
}
