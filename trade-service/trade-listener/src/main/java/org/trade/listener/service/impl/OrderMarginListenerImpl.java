package org.trade.listener.service.impl;

import com.alibaba.fastjson.JSON;
import io.micrometer.core.instrument.Gauge;
import io.micrometer.core.instrument.MeterRegistry;
import lombok.extern.slf4j.Slf4j;
import org.springblade.common.constant.RedisKey;
import org.springblade.core.redis.cache.BladeRedis;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.trade.core.entity.BagOrderEntity;
import org.trade.core.entity.SymbolConfEntity;
import org.trade.listener.conf.StaticCache;
import org.trade.listener.service.IOrderMarginListener;
import org.trade.listener.service.IOrderService;

import java.math.BigDecimal;
import java.util.Collection;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.RejectedExecutionHandler;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

/**
 * 订单保证金监听 服务实现类
 */
@Slf4j
@Service
public class OrderMarginListenerImpl implements IOrderMarginListener {

	public static final String POOL_NAME = "order-margin";
	public static final int DEFAULT_QUEUE_CAPACITY = 50_000;
	public static final int DEFAULT_WARN_QUEUE_THRESHOLD = 5_000;
	public static final int DEFAULT_CRITICAL_QUEUE_THRESHOLD = 25_000;
	public static final long DEFAULT_ALERT_INTERVAL_MS = 10_000L;

	private static final AtomicInteger THREAD_SEQ = new AtomicInteger(1);
	private static final AtomicLong SUBMITTED_COUNT = new AtomicLong(0L);
	private static final AtomicLong REJECTED_OR_THROTTLED_COUNT = new AtomicLong(0L);
	private static final AtomicLong FAILED_COUNT = new AtomicLong(0L);
	private static final AtomicLong WARN_ALERT_COUNT = new AtomicLong(0L);
	private static final AtomicLong CRITICAL_ALERT_COUNT = new AtomicLong(0L);
	private static final AtomicLong LAST_WARN_ALERT_MS = new AtomicLong(0L);
	private static final AtomicLong LAST_CRITICAL_ALERT_MS = new AtomicLong(0L);
	private static final AtomicLong LAST_REJECT_ALERT_MS = new AtomicLong(0L);

	private static volatile long rejectAlertIntervalMs = DEFAULT_ALERT_INTERVAL_MS;

	public static ThreadPoolExecutor orderProfitThreadPool = createBoundedExecutor(
		4, 8, DEFAULT_QUEUE_CAPACITY);

	@Autowired
	private BladeRedis bladeRedis;
	@Autowired
	private IOrderService orderService;

	@Value("${vts.listener.margin-pool.warn-threshold:" + DEFAULT_WARN_QUEUE_THRESHOLD + "}")
	private int warnQueueThreshold = DEFAULT_WARN_QUEUE_THRESHOLD;

	@Value("${vts.listener.margin-pool.critical-threshold:" + DEFAULT_CRITICAL_QUEUE_THRESHOLD + "}")
	private int criticalQueueThreshold = DEFAULT_CRITICAL_QUEUE_THRESHOLD;

	@Value("${vts.listener.margin-pool.alert-interval-ms:" + DEFAULT_ALERT_INTERVAL_MS + "}")
	private long alertIntervalMs = DEFAULT_ALERT_INTERVAL_MS;

	@Autowired(required = false)
	public void bindMetrics(MeterRegistry meterRegistry) {
		if (meterRegistry == null) {
			return;
		}
		Gauge.builder("vts.listener.pool.queue.depth", this, s -> orderProfitThreadPool.getQueue().size())
			.tag("pool", POOL_NAME)
			.description("Current queued task count in order margin thread pool")
			.register(meterRegistry);
		Gauge.builder("vts.listener.pool.active.threads", this, s -> orderProfitThreadPool.getActiveCount())
			.tag("pool", POOL_NAME)
			.description("Active worker threads in order margin thread pool")
			.register(meterRegistry);
		Gauge.builder("vts.listener.pool.size", this, s -> orderProfitThreadPool.getPoolSize())
			.tag("pool", POOL_NAME)
			.description("Current pool size of order margin thread pool")
			.register(meterRegistry);
		Gauge.builder("vts.listener.pool.submitted", SUBMITTED_COUNT, AtomicLong::doubleValue)
			.tag("pool", POOL_NAME)
			.description("Total submitted tasks to order margin thread pool")
			.register(meterRegistry);
		Gauge.builder("vts.listener.pool.rejected", REJECTED_OR_THROTTLED_COUNT, AtomicLong::doubleValue)
			.tag("pool", POOL_NAME)
			.description("Total rejected or caller-throttled tasks in order margin thread pool")
			.register(meterRegistry);
		Gauge.builder("vts.listener.pool.failed", FAILED_COUNT, AtomicLong::doubleValue)
			.tag("pool", POOL_NAME)
			.description("Total failed tasks in order margin thread pool")
			.register(meterRegistry);
		Gauge.builder("vts.listener.pool.alerts", this,
				s -> (double) (WARN_ALERT_COUNT.get() + CRITICAL_ALERT_COUNT.get()))
			.tag("pool", POOL_NAME)
			.description("Total backlog threshold alerts emitted by order margin thread pool")
			.register(meterRegistry);
	}

	/**
	 * 订单计算盈亏处理线程
	 * @param buyPrice
	 * @param sellPrice
	 * @param symbol
	 * @param accountGroupId
	 * @return
	 */
	@Override
	public Integer orderProfitThread(BigDecimal buyPrice, BigDecimal sellPrice, String symbol, String accountGroupId) {
		if (StaticCache.bagOrderMap == null || StaticCache.bagOrderMap.get(RedisKey.BAG_ORDER_ORDERS + ":" + symbol + ":" + accountGroupId) == null) return 0;
		Collection<Object> bagOrderList = StaticCache.bagOrderMap.get(RedisKey.BAG_ORDER_ORDERS + ":" + symbol + ":" + accountGroupId).values();
		if (bagOrderList == null) return 0;

		for (Object bagOrderObj : bagOrderList) {
			BagOrderEntity bagOrder = (BagOrderEntity) bagOrderObj;
			if (bagOrder == null) {
				continue;
			}
			SymbolConfEntity symbolConf = JSON.parseObject(bagOrder.getConf(), SymbolConfEntity.class);
			if (symbolConf == null) {
				log.warn("Skip margin P&L calculation due to missing SymbolConf for bagOrderId={}, symbol={}", bagOrder.getId(), symbol);
				continue;
			}
			// 线程处理逻辑
			submitMarginTask(() -> {
				orderService.profitOrLoss(bagOrder.getId(), bagOrder.getTradeAccountId(), bagOrder.getAccountGroupId(), bagOrder.getSymbol(), bagOrder.getBuySell(), bagOrder.getMarginType(), bagOrder.getStartPrice(),
					bagOrder.getOrderVolume(), bagOrder.getHandlingFees().subtract(bagOrder.getPaidHandlingFees() == null ? BigDecimal.ZERO : bagOrder.getPaidHandlingFees()), bagOrder.getInterestFees(), symbolConf.getContractSize(), symbolConf.getProfitCurrency(), sellPrice, buyPrice);
			}, symbol, accountGroupId);
		}

		return bagOrderList.size();
	}

	private void submitMarginTask(Runnable task, String symbol, String accountGroupId) {
		ThreadPoolExecutor executor = orderProfitThreadPool;
		SUBMITTED_COUNT.incrementAndGet();
		checkQueueBacklog(executor, System.currentTimeMillis(), symbol, accountGroupId);
		executor.execute(() -> {
			try {
				task.run();
			} catch (Exception e) {
				FAILED_COUNT.incrementAndGet();
				log.error("Order margin P&L task execution failed pool={}, symbol={}, accountGroupId={}",
					POOL_NAME, symbol, accountGroupId, e);
			}
		});
	}

	void checkQueueBacklog(ThreadPoolExecutor executor, long nowMs, String symbol, String accountGroupId) {
		int queueDepth = executor.getQueue().size();
		int remainingCapacity = executor.getQueue().remainingCapacity();
		int capacity = queueDepth + remainingCapacity;
		if (criticalQueueThreshold > 0 && queueDepth >= criticalQueueThreshold) {
			if (tryAcquireAlertWindow(LAST_CRITICAL_ALERT_MS, nowMs, alertIntervalMs)) {
				long criticalAlerts = CRITICAL_ALERT_COUNT.incrementAndGet();
				log.error("ALERT[pool={}] critical backlog detected: queueDepth={}/{}, activeThreads={}, poolSize={}, rejected={}, criticalAlerts={}, symbol={}, accountGroupId={}",
					POOL_NAME, queueDepth, capacity, executor.getActiveCount(), executor.getPoolSize(),
					REJECTED_OR_THROTTLED_COUNT.get(), criticalAlerts, symbol, accountGroupId);
			}
		} else if (warnQueueThreshold > 0 && queueDepth >= warnQueueThreshold) {
			if (tryAcquireAlertWindow(LAST_WARN_ALERT_MS, nowMs, alertIntervalMs)) {
				long warnAlerts = WARN_ALERT_COUNT.incrementAndGet();
				log.warn("ALERT[pool={}] elevated backlog detected: queueDepth={}/{}, activeThreads={}, poolSize={}, rejected={}, warnAlerts={}, symbol={}, accountGroupId={}",
					POOL_NAME, queueDepth, capacity, executor.getActiveCount(), executor.getPoolSize(),
					REJECTED_OR_THROTTLED_COUNT.get(), warnAlerts, symbol, accountGroupId);
			}
		}
	}

	/**
	 * Returns an immutable point-in-time observability snapshot of the margin thread pool.
	 */
	public PoolMetricsSnapshot getPoolMetricsSnapshot() {
		ThreadPoolExecutor executor = orderProfitThreadPool;
		int queueDepth = executor.getQueue().size();
		int queueCapacity = queueDepth + executor.getQueue().remainingCapacity();
		return new PoolMetricsSnapshot(
			POOL_NAME,
			queueDepth,
			queueCapacity,
			executor.getActiveCount(),
			executor.getPoolSize(),
			executor.getLargestPoolSize(),
			executor.getCompletedTaskCount(),
			SUBMITTED_COUNT.get(),
			REJECTED_OR_THROTTLED_COUNT.get(),
			FAILED_COUNT.get(),
			WARN_ALERT_COUNT.get(),
			CRITICAL_ALERT_COUNT.get()
		);
	}

	static ThreadPoolExecutor createBoundedExecutor(int corePoolSize, int maximumPoolSize, int queueCapacity) {
		ThreadFactory threadFactory = r -> {
			Thread t = new Thread(r, POOL_NAME + "-pool-" + THREAD_SEQ.getAndIncrement());
			t.setDaemon(true);
			return t;
		};
		RejectedExecutionHandler backpressureHandler = (r, executor) -> {
			long rejected = REJECTED_OR_THROTTLED_COUNT.incrementAndGet();
			long nowMs = System.currentTimeMillis();
			if (tryAcquireAlertWindow(LAST_REJECT_ALERT_MS, nowMs, rejectAlertIntervalMs)) {
				log.error("ALERT[pool={}] queue saturated (backpressure engaged): queueDepth={}, activeThreads={}, poolSize={}, rejectedTotal={}, shutdown={}",
					POOL_NAME, executor.getQueue().size(), executor.getActiveCount(), executor.getPoolSize(),
					rejected, executor.isShutdown());
			}
			// Safe degradation: apply caller-runs backpressure instead of throwing or silently dropping liquidation checks.
			if (!executor.isShutdown()) {
				r.run();
			}
		};
		return new ThreadPoolExecutor(
			corePoolSize,
			maximumPoolSize,
			100,
			TimeUnit.SECONDS,
			new LinkedBlockingQueue<>(queueCapacity),
			threadFactory,
			backpressureHandler
		);
	}

	void configureThresholdsForTest(int warnThreshold, int criticalThreshold, long intervalMs) {
		this.warnQueueThreshold = warnThreshold;
		this.criticalQueueThreshold = criticalThreshold;
		this.alertIntervalMs = intervalMs;
		rejectAlertIntervalMs = intervalMs;
	}

	static void resetMetricsForTest() {
		SUBMITTED_COUNT.set(0L);
		REJECTED_OR_THROTTLED_COUNT.set(0L);
		FAILED_COUNT.set(0L);
		WARN_ALERT_COUNT.set(0L);
		CRITICAL_ALERT_COUNT.set(0L);
		LAST_WARN_ALERT_MS.set(0L);
		LAST_CRITICAL_ALERT_MS.set(0L);
		LAST_REJECT_ALERT_MS.set(0L);
		rejectAlertIntervalMs = DEFAULT_ALERT_INTERVAL_MS;
	}

	private static boolean tryAcquireAlertWindow(AtomicLong lastAlertRef, long nowMs, long intervalMs) {
		long effectiveInterval = Math.max(0L, intervalMs);
		while (true) {
			long prev = lastAlertRef.get();
			if (prev > 0 && (nowMs - prev) < effectiveInterval) {
				return false;
			}
			if (lastAlertRef.compareAndSet(prev, nowMs)) {
				return true;
			}
		}
	}

	public static final class PoolMetricsSnapshot {
		private final String poolName;
		private final int queueDepth;
		private final int queueCapacity;
		private final int activeThreads;
		private final int poolSize;
		private final int largestPoolSize;
		private final long completedTasks;
		private final long submittedTasks;
		private final long rejectedOrThrottledTasks;
		private final long failedTasks;
		private final long warnAlerts;
		private final long criticalAlerts;

		public PoolMetricsSnapshot(String poolName, int queueDepth, int queueCapacity, int activeThreads,
								   int poolSize, int largestPoolSize, long completedTasks, long submittedTasks,
								   long rejectedOrThrottledTasks, long failedTasks, long warnAlerts, long criticalAlerts) {
			this.poolName = poolName;
			this.queueDepth = queueDepth;
			this.queueCapacity = queueCapacity;
			this.activeThreads = activeThreads;
			this.poolSize = poolSize;
			this.largestPoolSize = largestPoolSize;
			this.completedTasks = completedTasks;
			this.submittedTasks = submittedTasks;
			this.rejectedOrThrottledTasks = rejectedOrThrottledTasks;
			this.failedTasks = failedTasks;
			this.warnAlerts = warnAlerts;
			this.criticalAlerts = criticalAlerts;
		}

		public String getPoolName() {
			return poolName;
		}

		public int getQueueDepth() {
			return queueDepth;
		}

		public int getQueueCapacity() {
			return queueCapacity;
		}

		public int getActiveThreads() {
			return activeThreads;
		}

		public int getPoolSize() {
			return poolSize;
		}

		public int getLargestPoolSize() {
			return largestPoolSize;
		}

		public long getCompletedTasks() {
			return completedTasks;
		}

		public long getSubmittedTasks() {
			return submittedTasks;
		}

		public long getRejectedOrThrottledTasks() {
			return rejectedOrThrottledTasks;
		}

		public long getFailedTasks() {
			return failedTasks;
		}

		public long getWarnAlerts() {
			return warnAlerts;
		}

		public long getCriticalAlerts() {
			return criticalAlerts;
		}
	}
}
