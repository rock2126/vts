package org.trade.listener.service.impl;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import io.micrometer.core.instrument.Gauge;
import io.micrometer.core.instrument.MeterRegistry;
import lombok.extern.slf4j.Slf4j;
import org.springblade.common.constant.RabbitMqConstant;
import org.springblade.common.constant.RedisKey;
import org.springblade.core.redis.cache.BladeRedis;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.ZSetOperations;
import org.springframework.stereotype.Service;
import org.trade.core.enums.TradeDirection;
import org.trade.listener.service.IOrderLimitListener;
import org.trade.listener.service.IRedisService;

import java.math.BigDecimal;
import java.util.Iterator;
import java.util.List;
import java.util.Set;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.RejectedExecutionHandler;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

/**
 * 订单限价监听 服务实现类
 */
@Slf4j
@Service
public class OrderLimitListenerImpl implements IOrderLimitListener {

	public static final String POOL_NAME = "order-limit";
	public static final int DEFAULT_QUEUE_CAPACITY = 10_000;
	public static final int DEFAULT_WARN_QUEUE_THRESHOLD = 1_000;
	public static final int DEFAULT_CRITICAL_QUEUE_THRESHOLD = 5_000;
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

	public static ThreadPoolExecutor orderLimitThreadPool = createBoundedExecutor(
		5, 10, DEFAULT_QUEUE_CAPACITY);

	@Autowired
	private BladeRedis bladeRedis;
	@Autowired
	private IRedisService redisService;
	@Autowired
	private RabbitTemplate rabbitTemplate;

	@Value("${vts.listener.limit-pool.warn-threshold:" + DEFAULT_WARN_QUEUE_THRESHOLD + "}")
	private int warnQueueThreshold = DEFAULT_WARN_QUEUE_THRESHOLD;

	@Value("${vts.listener.limit-pool.critical-threshold:" + DEFAULT_CRITICAL_QUEUE_THRESHOLD + "}")
	private int criticalQueueThreshold = DEFAULT_CRITICAL_QUEUE_THRESHOLD;

	@Value("${vts.listener.limit-pool.alert-interval-ms:" + DEFAULT_ALERT_INTERVAL_MS + "}")
	private long alertIntervalMs = DEFAULT_ALERT_INTERVAL_MS;

	@Autowired(required = false)
	public void bindMetrics(MeterRegistry meterRegistry) {
		if (meterRegistry == null) {
			return;
		}
		Gauge.builder("vts.listener.pool.queue.depth", this, s -> orderLimitThreadPool.getQueue().size())
			.tag("pool", POOL_NAME)
			.description("Current queued task count in order limit thread pool")
			.register(meterRegistry);
		Gauge.builder("vts.listener.pool.active.threads", this, s -> orderLimitThreadPool.getActiveCount())
			.tag("pool", POOL_NAME)
			.description("Active worker threads in order limit thread pool")
			.register(meterRegistry);
		Gauge.builder("vts.listener.pool.size", this, s -> orderLimitThreadPool.getPoolSize())
			.tag("pool", POOL_NAME)
			.description("Current pool size of order limit thread pool")
			.register(meterRegistry);
		Gauge.builder("vts.listener.pool.submitted", SUBMITTED_COUNT, AtomicLong::doubleValue)
			.tag("pool", POOL_NAME)
			.description("Total submitted tasks to order limit thread pool")
			.register(meterRegistry);
		Gauge.builder("vts.listener.pool.rejected", REJECTED_OR_THROTTLED_COUNT, AtomicLong::doubleValue)
			.tag("pool", POOL_NAME)
			.description("Total rejected or caller-throttled tasks in order limit thread pool")
			.register(meterRegistry);
		Gauge.builder("vts.listener.pool.failed", FAILED_COUNT, AtomicLong::doubleValue)
			.tag("pool", POOL_NAME)
			.description("Total failed tasks in order limit thread pool")
			.register(meterRegistry);
		Gauge.builder("vts.listener.pool.alerts", this,
				s -> (double) (WARN_ALERT_COUNT.get() + CRITICAL_ALERT_COUNT.get()))
			.tag("pool", POOL_NAME)
			.description("Total backlog threshold alerts emitted by order limit thread pool")
			.register(meterRegistry);
	}

	/**
	 * 订单限价处理线程
	 * @param priceInfo
	 * @param symbol
	 * @param accountGroupId
	 */
	@Override
	public void orderLimitThread(JSONObject priceInfo, String symbol, String accountGroupId) {
		List<String> orderKeys = redisService.getKeys("trade:order");
		if (orderKeys == null || orderKeys.isEmpty()) {
			return;
		}
		for (String orderKey : orderKeys) {
			if (orderKey == null) {
				continue;
			}
			// orderKey.indexOf 第二个参数是开始查找的下标
			int splitIndex = orderKey.indexOf(":", 12);
			if (splitIndex < 0) {
				continue;
			}
			String orderTypeKey = orderKey.substring(0, splitIndex);
			String orderInfoKey = orderKey.substring(splitIndex + 1);
			String[] orderInfoKeyArray = orderInfoKey.split(":");

			if (orderInfoKeyArray.length == 3 && orderInfoKeyArray[0].equals(symbol) && orderInfoKeyArray[1].equals(accountGroupId)) {
				// 线程处理逻辑
				JSONObject finalPriceJson = priceInfo;
				submitLimitTask(() -> {
					if (RedisKey.ORDER_LIMIT.equals(orderTypeKey) || RedisKey.ORDER_TAKE_PROFIT.equals(orderTypeKey)
						|| RedisKey.ORDER_LIMIT_STOP_LOSS_TRIGGER.equals(orderTypeKey)) {
						if (orderInfoKeyArray[2].equalsIgnoreCase(TradeDirection.BUY.name())) {
							limitOrderBuy(finalPriceJson, TradeDirection.BUY, orderKey);			// 限价单【买】|| 止盈单【买】 || 停损限价单【买】（已触发）
						} else if (orderInfoKeyArray[2].equalsIgnoreCase(TradeDirection.SELL.name())) {
							limitOrderSell(finalPriceJson, TradeDirection.SELL, orderKey);			// 限价单【卖】 || 止盈单【卖】 || 停损限价单【卖】（已触发）
						}
					} else if (RedisKey.ORDER_LIMIT_STOP_LOSS.equals(orderTypeKey) || RedisKey.ORDER_MARKET_STOP_LOSS.equals(orderTypeKey)) {
						if (orderInfoKeyArray[2].equalsIgnoreCase(TradeDirection.BUY.name())) {
							stopLossLimitOrderBuy(finalPriceJson, TradeDirection.BUY, orderKey);		// 停损限价单【买】（未触发） || 停损市价单【买】
						} else if (orderInfoKeyArray[2].equalsIgnoreCase(TradeDirection.SELL.name())) {
							stopLossLimitOrderSell(finalPriceJson, TradeDirection.SELL, orderKey);	// 停损限价单【卖】（未触发） || 停损市价单【卖】
						}
					} else if (RedisKey.ORDER_STOP_LOSS.equals(orderTypeKey)) {
						if (orderInfoKeyArray[2].equalsIgnoreCase(TradeDirection.BUY.name())) {
							limitOrderSell(finalPriceJson, TradeDirection.BUY, orderKey);	// 止损单【买】
						} else if (orderInfoKeyArray[2].equalsIgnoreCase(TradeDirection.SELL.name())) {
							limitOrderBuy(finalPriceJson, TradeDirection.SELL, orderKey);		// 止损单【卖】
						}
					}
				}, symbol, accountGroupId, orderKey);
			}
		}
	}

	private void submitLimitTask(Runnable task, String symbol, String accountGroupId, String orderKey) {
		ThreadPoolExecutor executor = orderLimitThreadPool;
		SUBMITTED_COUNT.incrementAndGet();
		checkQueueBacklog(executor, System.currentTimeMillis(), symbol, accountGroupId);
		executor.execute(() -> {
			try {
				task.run();
			} catch (Exception e) {
				FAILED_COUNT.incrementAndGet();
				log.error("Order limit matching task execution failed pool={}, symbol={}, accountGroupId={}, orderKey={}",
					POOL_NAME, symbol, accountGroupId, orderKey, e);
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
	 * Returns an immutable point-in-time observability snapshot of the limit-order thread pool.
	 */
	public OrderMarginListenerImpl.PoolMetricsSnapshot getPoolMetricsSnapshot() {
		ThreadPoolExecutor executor = orderLimitThreadPool;
		int queueDepth = executor.getQueue().size();
		int queueCapacity = queueDepth + executor.getQueue().remainingCapacity();
		return new OrderMarginListenerImpl.PoolMetricsSnapshot(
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
			// Safe degradation: run on caller thread to apply backpressure rather than silently dropping limit triggers.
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

	/**
	 * 限价单【买】 & 止盈单【买】 & 止损单【卖】 & 止损限价买入单【已触发】
	 * @param priceData
	 * @param tradeDirection
	 * @param orderKey
	 */
	private void limitOrderBuy(JSONObject priceData, TradeDirection tradeDirection, String orderKey) {
		// 限价买取卖价判断成交
		JSONArray priceArray = priceData.getJSONArray(tradeDirection == TradeDirection.BUY ? "sell" : "buy");
		if (priceArray != null && priceArray.size() > 0) {
			JSONObject priceObject = priceArray.getJSONObject(0);
			BigDecimal price = priceObject.getBigDecimal("price");
			String priceId = priceData.getString("id");

			// 获取可成交的限价单【买】 价格从高到低 ，分数大于当前价格则说明可以成交
			Set<ZSetOperations.TypedTuple<Object>> limitOrderBuy = bladeRedis.getZSetOps().reverseRangeByScoreWithScores(
				orderKey, price.doubleValue(), Double.MAX_VALUE);

			Iterator<ZSetOperations.TypedTuple<Object>> iterator = limitOrderBuy.iterator();
			while (iterator.hasNext()){
				ZSetOperations.TypedTuple<Object> next = iterator.next();
				orderTrading((String) next.getValue(), orderKey, priceData);
				log.warn("可成交限价单【{}】, value: {}, score: {}, 当前价格【sell】: {}" , orderKey, next.getValue(), next.getScore(), price);
			}
		}
	}

	/**
	 * 限价单【卖】 & 止盈单【卖】 & 止损单【买】 & 止损限价卖出单【已触发】
	 * @param priceData
	 * @param tradeDirection
	 * @param orderKey
	 */
	private void limitOrderSell(JSONObject priceData, TradeDirection tradeDirection, String orderKey) {
		// 限价卖取买价判断成交
		JSONArray priceArray = priceData.getJSONArray(tradeDirection == TradeDirection.BUY ? "sell" : "buy");
		if (priceArray != null && priceArray.size() > 0) {
			JSONObject priceObject = priceArray.getJSONObject(0);
			BigDecimal price = priceObject.getBigDecimal("price");
			String priceId = priceData.getString("id");

			// 获取可成交的限价单【卖】 价格从低到高，分数小于于当前价格则说明可以成交
			Set<ZSetOperations.TypedTuple<Object>> limitOrderSell = bladeRedis.getZSetOps().rangeByScoreWithScores(
				orderKey, Double.MIN_VALUE, price.doubleValue());

			Iterator<ZSetOperations.TypedTuple<Object>> iterator = limitOrderSell.iterator();
			while (iterator.hasNext()) {
				ZSetOperations.TypedTuple<Object> next = iterator.next();
				orderTrading((String) next.getValue(), orderKey, priceData);
				log.warn("可成交限价单【{}】, value: {}, score: {}, 当前价格【buy】: {}", orderKey, next.getValue(), next.getScore(), price);
			}
		}
	}

	/**
	 * 止损限价买入单【买】 & 止损市价买出单【买】
	 * @param priceData
	 * @param tradeDirection
	 * @param orderKey
	 */
	private void stopLossLimitOrderBuy(JSONObject priceData, TradeDirection tradeDirection, String orderKey) {
		// 限价买取卖价判断成交
		JSONArray priceArray = priceData.getJSONArray(tradeDirection == TradeDirection.BUY ? "sell" : "buy");
		if (priceArray != null && priceArray.size() > 0) {
			JSONObject priceObject = priceArray.getJSONObject(0);
			BigDecimal price = priceObject.getBigDecimal("price");
			String priceId = priceData.getString("id");
			// 获取可成交的止损限价买入单 价格从低到高
			Set<ZSetOperations.TypedTuple<Object>> stopLossLimitOrderBuy = bladeRedis.getZSetOps().rangeByScoreWithScores(
				orderKey, Double.MIN_VALUE, price.doubleValue());

			Iterator<ZSetOperations.TypedTuple<Object>> iterator = stopLossLimitOrderBuy.iterator();
			while (iterator.hasNext()) {
				ZSetOperations.TypedTuple<Object> next = iterator.next();
				// 止损限价买入单 触发成为限价单【买】
				String orderInfoStr = (String) next.getValue();

				String orderTypeKey = orderKey.substring(0, orderKey.indexOf(":", 12));
				if (RedisKey.ORDER_LIMIT_STOP_LOSS.equals(orderTypeKey)) {
					// Redis原子性, 移除停损限价单（未触发），添加停损限价单（已触发）
					redisService.orderLimitTrigger(orderKey.replace(RedisKey.ORDER_LIMIT_STOP_LOSS, RedisKey.ORDER_LIMIT_STOP_LOSS_TRIGGER), orderKey
						, orderInfoStr, next.getScore());
					log.warn("已触发的止损限价买入单【{}】, value: {}, score: {}, 当前价格【sell】: {}" , orderKey, next.getValue(), next.getScore(), price);
				} else if (RedisKey.ORDER_MARKET_STOP_LOSS.equals(orderTypeKey)) {
					orderTrading(orderInfoStr, orderKey, null);
					log.warn("可成交止损限价买入单【{}】, value: {}, score: {}, 当前价格【buy】: {}", orderKey, next.getValue(), next.getScore(), price);
				}

			}
		}
	}

	/**
	 * 止损限价卖出单【卖】 & 止损市价卖出单【卖】
	 * @param priceData
	 * @param tradeDirection
	 * @param orderKey
	 */
	private void stopLossLimitOrderSell(JSONObject priceData, TradeDirection tradeDirection, String orderKey) {
		// 限价(市价)卖取买价判断成交
		JSONArray priceArray = priceData.getJSONArray(tradeDirection == TradeDirection.BUY ? "sell" : "buy");
		if (priceArray != null && priceArray.size() > 0) {
			JSONObject priceObject = priceArray.getJSONObject(0);
			BigDecimal price = priceObject.getBigDecimal("price");
			String priceId = priceData.getString("id");

			// 获取可成交的止损限价(市价)卖出单 价格从高到低
			Set<ZSetOperations.TypedTuple<Object>> stopLossLimitOrderSell = bladeRedis.getZSetOps().reverseRangeByScoreWithScores(
				orderKey, price.doubleValue(), Double.MAX_VALUE);

			Iterator<ZSetOperations.TypedTuple<Object>> iterator = stopLossLimitOrderSell.iterator();
			while (iterator.hasNext()) {
				ZSetOperations.TypedTuple<Object> next = iterator.next();
				// 止损限价(市价)卖出单 触发成为限价单【卖】
				String orderInfoStr = (String) next.getValue();

				String orderTypeKey = orderKey.substring(0, orderKey.indexOf(":", 12));
				if (RedisKey.ORDER_LIMIT_STOP_LOSS.equals(orderTypeKey)) {
					// Redis原子性, 移除停损限价单（未触发），添加停损限价单（已触发）
					redisService.orderLimitTrigger(orderKey.replace(RedisKey.ORDER_LIMIT_STOP_LOSS, RedisKey.ORDER_LIMIT_STOP_LOSS_TRIGGER), orderKey
						, orderInfoStr, next.getScore());
					log.warn("已触发的止损限价卖出单【{}】, value: {}, score: {}, 当前价格【buy】: {}", orderKey, next.getValue(), next.getScore(), price);
				} else if (RedisKey.ORDER_MARKET_STOP_LOSS.equals(orderTypeKey)) {
					orderTrading(orderInfoStr, orderKey, null);
					log.warn("可成交止损市价卖出单【{}】, value: {}, score: {}, 当前价格【buy】: {}", orderKey, next.getValue(), next.getScore(), price);
				}
			}
		}
	}

	/**
	 * 订单成交
	 * @param orderInfoStr
	 * @param limitOrderKey
	 * @param priceData
	 */
	private void orderTrading(String orderInfoStr, String limitOrderKey, JSONObject priceData) {
		JSONObject returnJson = new JSONObject();
		returnJson.put("orderId", orderInfoStr);
		String priceStr = JSON.toJSONString(returnJson);

		// 发送消息队列(成交订单)
		rabbitTemplate.convertAndSend(RabbitMqConstant.CORE_TRADE_ORDER_QUEUE, priceStr);

		// 移除，下次监测不再显示
		bladeRedis.getZSetOps().remove(limitOrderKey, orderInfoStr);
	}

}
