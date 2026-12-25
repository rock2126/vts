package org.trade.market.primexm.cron;

import io.micrometer.core.instrument.Gauge;
import io.micrometer.core.instrument.MeterRegistry;
import lombok.extern.slf4j.Slf4j;
import org.springblade.core.tool.utils.DateUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.trade.market.primexm.conf.PrimexmConnectInfo;
import org.trade.market.primexm.conf.PrimexmConnectStart;
import org.trade.market.service.IQuoteSourceMarketService;

import java.util.Collections;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

/**
 * 同步行情定时监听
 */
@Slf4j
@Component
public class PrimexmReconnectCron {

	public static final String ADAPTER_NAME = "primexm";
	public static final long DEFAULT_TIMEOUT_MS = 180_000L;
	public static final int DEFAULT_UNHEALTHY_RECONNECT_THRESHOLD = 3;
	public static final int DEFAULT_UNHEALTHY_STALE_MULTIPLIER = 2;
	public static final long DEFAULT_ALERT_INTERVAL_MS = 60_000L;

	@Autowired
	@Qualifier("PrimexmMarketServiceImpl")
	private IQuoteSourceMarketService quoteSourceMarketService;

	@Autowired(required = false)
	private MeterRegistry meterRegistry;

	@Value("${vts.quote.primexm.unhealthy-reconnect-threshold:" + DEFAULT_UNHEALTHY_RECONNECT_THRESHOLD + "}")
	private int unhealthyReconnectThreshold = DEFAULT_UNHEALTHY_RECONNECT_THRESHOLD;

	@Value("${vts.quote.primexm.unhealthy-stale-multiplier:" + DEFAULT_UNHEALTHY_STALE_MULTIPLIER + "}")
	private int unhealthyStaleMultiplier = DEFAULT_UNHEALTHY_STALE_MULTIPLIER;

	@Value("${vts.quote.primexm.alert-interval-ms:" + DEFAULT_ALERT_INTERVAL_MS + "}")
	private long alertIntervalMs = DEFAULT_ALERT_INTERVAL_MS;

	public static ConcurrentHashMap<String, Long> syncTimeMap = new ConcurrentHashMap<>();
	public static ConcurrentHashMap<String, AtomicInteger> reconnectCountMap = new ConcurrentHashMap<>();

	private static final ConcurrentHashMap<String, Long> lastRealQuoteTimeMap = new ConcurrentHashMap<>();
	private static final ConcurrentHashMap<String, Long> lastReconnectResetTimeMap = new ConcurrentHashMap<>();
	private static final ConcurrentHashMap<String, AtomicInteger> consecutiveReconnectCountMap = new ConcurrentHashMap<>();
	private static final ConcurrentHashMap<String, Long> lastReconnectTimeMap = new ConcurrentHashMap<>();
	private static final ConcurrentHashMap<String, Long> unhealthySinceMap = new ConcurrentHashMap<>();
	private static final ConcurrentHashMap<String, AtomicLong> alertCountMap = new ConcurrentHashMap<>();
	private static final ConcurrentHashMap<String, AtomicLong> lastAlertTimeMap = new ConcurrentHashMap<>();
	private static final ConcurrentHashMap<String, AtomicInteger> reconnectFailureCountMap = new ConcurrentHashMap<>();
	private final Set<String> registeredMetricSources = ConcurrentHashMap.newKeySet();

	/**
	 * 同步行情定时监听
	 */
	@Scheduled(cron = "0/20 * * * * ? ")	// 从0秒开始，每隔20秒运行一次
	public void connectMonitor() {
		connectMonitor(System.currentTimeMillis());
	}

	void connectMonitor(long nowMs) {
		Set<Map.Entry<String, PrimexmConnectInfo>> entrySet = PrimexmConnectStart.infoMap.entrySet();
		for (Map.Entry<String, PrimexmConnectInfo> entry : entrySet) {
			String quoteSource = entry.getKey();
			PrimexmConnectInfo primexmConnectInfo = entry.getValue();
			if (quoteSource == null || primexmConnectInfo == null) {
				continue;
			}
			registerMetricsIfNeeded(quoteSource);

			Long syncTime = syncTimeMap.get(quoteSource);
			if (syncTime == null) {
				syncTime = nowMs;
				syncTimeMap.put(quoteSource, syncTime);
				lastRealQuoteTimeMap.putIfAbsent(quoteSource, syncTime);
			} else {
				updateFreshQuoteTracking(quoteSource, syncTime);
			}

			log.info("{} 行情同步时间：{}", quoteSource, DateUtil.format(new Date(syncTime), "yyyy-MM-dd HH:mm:ss"));
			long timeoutMs = resolveTimeoutMs(primexmConnectInfo);
			long dValue = Math.max(0L, nowMs - syncTime);
			long effectiveLastQuoteMs = lastRealQuoteTimeMap.getOrDefault(quoteSource, syncTime);
			long continuousStaleMs = Math.max(0L, nowMs - effectiveLastQuoteMs);

			// 超过超时时间没有行情，重新链接
			if (dValue > timeoutMs) {
				int reconnectCount = reconnectCountMap.computeIfAbsent(quoteSource, k -> new AtomicInteger(0)).incrementAndGet();
				int consecutiveReconnects = consecutiveReconnectCountMap.computeIfAbsent(quoteSource, k -> new AtomicInteger(0)).incrementAndGet();
				lastReconnectTimeMap.put(quoteSource, nowMs);
				lastReconnectResetTimeMap.put(quoteSource, nowMs);
				syncTimeMap.put(quoteSource, nowMs);

				log.warn("---------------------------------------------- {} 超过{}分钟没有行情，第{}次断开重新链接 (连续第{}次, 持续断流{}ms)! ----------------------------------------------",
					quoteSource, timeoutMs / 1000 / 60, reconnectCount, consecutiveReconnects, continuousStaleMs);

				evaluateAndAlertHealth(quoteSource, nowMs, continuousStaleMs, timeoutMs, reconnectCount, consecutiveReconnects);

				try {
					quoteSourceMarketService.reConnect(primexmConnectInfo.getQuoteSourceCode());
				} catch (Exception e) {
					int failures = reconnectFailureCountMap.computeIfAbsent(quoteSource, k -> new AtomicInteger(0)).incrementAndGet();
					log.error("ALERT[adapter={}, quoteSource={}] reconnect invocation failed (failures={}, totalReconnects={}, staleMs={}): {}",
						ADAPTER_NAME, quoteSource, failures, reconnectCount, continuousStaleMs, e.getMessage(), e);
				}
			} else {
				int totalReconnects = getCounter(reconnectCountMap, quoteSource);
				int consecutiveReconnects = getCounter(consecutiveReconnectCountMap, quoteSource);
				evaluateAndAlertHealth(quoteSource, nowMs, continuousStaleMs, timeoutMs, totalReconnects, consecutiveReconnects);
			}
		}
	}

	/**
	 * Returns an observable health snapshot for all configured PrimeXM quote sources.
	 */
	public Map<String, QuoteHealthSnapshot> getHealthSnapshot() {
		return getHealthSnapshot(System.currentTimeMillis());
	}

	Map<String, QuoteHealthSnapshot> getHealthSnapshot(long nowMs) {
		Map<String, QuoteHealthSnapshot> snapshots = new LinkedHashMap<>();
		for (Map.Entry<String, PrimexmConnectInfo> entry : PrimexmConnectStart.infoMap.entrySet()) {
			String quoteSource = entry.getKey();
			PrimexmConnectInfo info = entry.getValue();
			if (quoteSource == null || info == null) {
				continue;
			}
			snapshots.put(quoteSource, buildSnapshot(quoteSource, info, nowMs));
		}
		return Collections.unmodifiableMap(snapshots);
	}

	private QuoteHealthSnapshot buildSnapshot(String quoteSource, PrimexmConnectInfo info, long nowMs) {
		long timeoutMs = resolveTimeoutMs(info);
		Long syncTime = syncTimeMap.get(quoteSource);
		long lastQuoteMs = lastRealQuoteTimeMap.getOrDefault(quoteSource, syncTime != null ? syncTime : 0L);
		long staleDurationMs = lastQuoteMs > 0 ? Math.max(0L, nowMs - lastQuoteMs) : 0L;
		int totalReconnects = getCounter(reconnectCountMap, quoteSource);
		int consecutiveReconnects = getCounter(consecutiveReconnectCountMap, quoteSource);
		long lastReconnectMs = lastReconnectTimeMap.getOrDefault(quoteSource, 0L);
		long unhealthySinceMs = unhealthySinceMap.getOrDefault(quoteSource, 0L);
		long alerts = alertCountMap.containsKey(quoteSource) ? alertCountMap.get(quoteSource).get() : 0L;
		int reconnectFailures = getCounter(reconnectFailureCountMap, quoteSource);
		HealthStatus status = computeStatus(staleDurationMs, timeoutMs, consecutiveReconnects);
		return new QuoteHealthSnapshot(
			quoteSource,
			status,
			lastQuoteMs,
			staleDurationMs,
			timeoutMs,
			totalReconnects,
			consecutiveReconnects,
			lastReconnectMs,
			unhealthySinceMs,
			alerts,
			reconnectFailures
		);
	}

	private void updateFreshQuoteTracking(String quoteSource, long syncTime) {
		Long lastReset = lastReconnectResetTimeMap.get(quoteSource);
		if (lastReset == null || syncTime > lastReset) {
			lastRealQuoteTimeMap.put(quoteSource, syncTime);
			AtomicInteger consecutive = consecutiveReconnectCountMap.get(quoteSource);
			int prevConsecutive = consecutive != null ? consecutive.getAndSet(0) : 0;
			Long prevUnhealthySince = unhealthySinceMap.remove(quoteSource);
			if (prevUnhealthySince != null || prevConsecutive > 0) {
				log.info("RECOVERY[adapter={}, quoteSource={}] fresh quote received; status restored to HEALTHY (previousConsecutiveReconnects={}, unhealthyDurationMs={})",
					ADAPTER_NAME, quoteSource, prevConsecutive,
					prevUnhealthySince != null ? Math.max(0L, syncTime - prevUnhealthySince) : 0L);
			}
		} else {
			lastRealQuoteTimeMap.putIfAbsent(quoteSource, syncTime);
		}
	}

	private void evaluateAndAlertHealth(String quoteSource, long nowMs, long continuousStaleMs, long timeoutMs,
										int totalReconnects, int consecutiveReconnects) {
		HealthStatus status = computeStatus(continuousStaleMs, timeoutMs, consecutiveReconnects);
		if (status == HealthStatus.UNHEALTHY) {
			unhealthySinceMap.putIfAbsent(quoteSource, nowMs);
			if (tryAcquireAlertWindow(quoteSource, nowMs)) {
				long alerts = alertCountMap.computeIfAbsent(quoteSource, k -> new AtomicLong(0L)).incrementAndGet();
				log.error("ALERT[adapter={}, quoteSource={}] quote feed UNHEALTHY: staleDurationMs={}, timeoutMs={}, consecutiveReconnects={}, totalReconnects={}, unhealthySinceMs={}, alertCount={}",
					ADAPTER_NAME, quoteSource, continuousStaleMs, timeoutMs, consecutiveReconnects, totalReconnects,
					unhealthySinceMap.get(quoteSource), alerts);
			}
		} else if (status == HealthStatus.DEGRADED) {
			if (tryAcquireAlertWindow(quoteSource, nowMs)) {
				long alerts = alertCountMap.computeIfAbsent(quoteSource, k -> new AtomicLong(0L)).incrementAndGet();
				log.warn("ALERT[adapter={}, quoteSource={}] quote feed DEGRADED: staleDurationMs={}, timeoutMs={}, consecutiveReconnects={}, totalReconnects={}, alertCount={}",
					ADAPTER_NAME, quoteSource, continuousStaleMs, timeoutMs, consecutiveReconnects, totalReconnects, alerts);
			}
		}
	}

	private HealthStatus computeStatus(long staleDurationMs, long timeoutMs, int consecutiveReconnects) {
		long unhealthyStaleMs = timeoutMs * Math.max(1, unhealthyStaleMultiplier);
		int threshold = Math.max(1, unhealthyReconnectThreshold);
		if (consecutiveReconnects >= threshold || staleDurationMs >= unhealthyStaleMs) {
			return HealthStatus.UNHEALTHY;
		}
		if (consecutiveReconnects > 0 || staleDurationMs >= (timeoutMs / 2)) {
			return HealthStatus.DEGRADED;
		}
		return HealthStatus.HEALTHY;
	}

	private boolean tryAcquireAlertWindow(String quoteSource, long nowMs) {
		AtomicLong lastAlertRef = lastAlertTimeMap.computeIfAbsent(quoteSource, k -> new AtomicLong(0L));
		long effectiveInterval = Math.max(0L, alertIntervalMs);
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

	private void registerMetricsIfNeeded(String quoteSource) {
		if (meterRegistry == null || !registeredMetricSources.add(quoteSource)) {
			return;
		}
		Gauge.builder("vts.quote.adapter.stale.ms", this, cron -> {
			QuoteHealthSnapshot snap = cron.getHealthSnapshot().get(quoteSource);
			return snap != null ? (double) snap.getStaleDurationMs() : 0.0;
		}).tag("adapter", ADAPTER_NAME).tag("quoteSource", quoteSource).register(meterRegistry);

		Gauge.builder("vts.quote.adapter.reconnect.count", this,
				cron -> (double) getCounter(reconnectCountMap, quoteSource))
			.tag("adapter", ADAPTER_NAME).tag("quoteSource", quoteSource).register(meterRegistry);

		Gauge.builder("vts.quote.adapter.unhealthy", this, cron -> {
			QuoteHealthSnapshot snap = cron.getHealthSnapshot().get(quoteSource);
			return (snap != null && snap.getStatus() == HealthStatus.UNHEALTHY) ? 1.0 : 0.0;
		}).tag("adapter", ADAPTER_NAME).tag("quoteSource", quoteSource).register(meterRegistry);
	}

	private static long resolveTimeoutMs(PrimexmConnectInfo info) {
		Long timeout = info.getTimeout();
		return (timeout != null && timeout > 0L) ? timeout : DEFAULT_TIMEOUT_MS;
	}

	private static int getCounter(ConcurrentHashMap<String, AtomicInteger> map, String key) {
		AtomicInteger counter = map.get(key);
		return counter != null ? counter.get() : 0;
	}

	void configureForTest(int unhealthyReconnectThreshold, int unhealthyStaleMultiplier, long alertIntervalMs) {
		this.unhealthyReconnectThreshold = unhealthyReconnectThreshold;
		this.unhealthyStaleMultiplier = unhealthyStaleMultiplier;
		this.alertIntervalMs = alertIntervalMs;
	}

	public static void resetHealthState() {
		syncTimeMap.clear();
		reconnectCountMap.clear();
		lastRealQuoteTimeMap.clear();
		lastReconnectResetTimeMap.clear();
		consecutiveReconnectCountMap.clear();
		lastReconnectTimeMap.clear();
		unhealthySinceMap.clear();
		alertCountMap.clear();
		lastAlertTimeMap.clear();
		reconnectFailureCountMap.clear();
	}

	public enum HealthStatus {
		HEALTHY,
		DEGRADED,
		UNHEALTHY
	}

	public static final class QuoteHealthSnapshot {
		private final String quoteSource;
		private final HealthStatus status;
		private final long lastQuoteTimeMs;
		private final long staleDurationMs;
		private final long timeoutMs;
		private final int totalReconnectCount;
		private final int consecutiveReconnectCount;
		private final long lastReconnectTimeMs;
		private final long unhealthySinceMs;
		private final long alertCount;
		private final int reconnectFailureCount;

		public QuoteHealthSnapshot(String quoteSource, HealthStatus status, long lastQuoteTimeMs,
								   long staleDurationMs, long timeoutMs, int totalReconnectCount,
								   int consecutiveReconnectCount, long lastReconnectTimeMs,
								   long unhealthySinceMs, long alertCount, int reconnectFailureCount) {
			this.quoteSource = quoteSource;
			this.status = status;
			this.lastQuoteTimeMs = lastQuoteTimeMs;
			this.staleDurationMs = staleDurationMs;
			this.timeoutMs = timeoutMs;
			this.totalReconnectCount = totalReconnectCount;
			this.consecutiveReconnectCount = consecutiveReconnectCount;
			this.lastReconnectTimeMs = lastReconnectTimeMs;
			this.unhealthySinceMs = unhealthySinceMs;
			this.alertCount = alertCount;
			this.reconnectFailureCount = reconnectFailureCount;
		}

		public String getQuoteSource() {
			return quoteSource;
		}

		public HealthStatus getStatus() {
			return status;
		}

		public long getLastQuoteTimeMs() {
			return lastQuoteTimeMs;
		}

		public long getStaleDurationMs() {
			return staleDurationMs;
		}

		public long getTimeoutMs() {
			return timeoutMs;
		}

		public int getTotalReconnectCount() {
			return totalReconnectCount;
		}

		public int getConsecutiveReconnectCount() {
			return consecutiveReconnectCount;
		}

		public long getLastReconnectTimeMs() {
			return lastReconnectTimeMs;
		}

		public long getUnhealthySinceMs() {
			return unhealthySinceMs;
		}

		public long getAlertCount() {
			return alertCount;
		}

		public int getReconnectFailureCount() {
			return reconnectFailureCount;
		}
	}
}
