package org.trade.market.mt5.cron;

import io.micrometer.core.instrument.Gauge;
import io.micrometer.core.instrument.MeterRegistry;
import lombok.extern.slf4j.Slf4j;
import org.springblade.core.tool.utils.DateUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.trade.market.mt5.conf.Mt5ConnectInfo;
import org.trade.market.mt5.conf.Mt5ConnectStart;
import org.trade.market.mt5.mt5.MT5API;
import org.trade.market.service.IQuoteSourceMarketService;

import java.util.Collections;
import java.util.Date;
import java.util.Enumeration;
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
public class Mt5ReconnectCron {

	public static final String ADAPTER_NAME = "mt5";
	public static final long DEFAULT_TIMEOUT_MS = 180_000L;
	public static final int DEFAULT_UNHEALTHY_RECONNECT_THRESHOLD = 3;
	public static final int DEFAULT_UNHEALTHY_STALE_MULTIPLIER = 2;
	public static final long DEFAULT_ALERT_INTERVAL_MS = 60_000L;

	@Autowired
	@Qualifier("Mt5MarketServiceImpl")
	private IQuoteSourceMarketService quoteSourceMarketService;

	@Autowired(required = false)
	private MeterRegistry meterRegistry;

	@Value("${vts.quote.mt5.unhealthy-reconnect-threshold:" + DEFAULT_UNHEALTHY_RECONNECT_THRESHOLD + "}")
	private int unhealthyReconnectThreshold = DEFAULT_UNHEALTHY_RECONNECT_THRESHOLD;

	@Value("${vts.quote.mt5.unhealthy-stale-multiplier:" + DEFAULT_UNHEALTHY_STALE_MULTIPLIER + "}")
	private int unhealthyStaleMultiplier = DEFAULT_UNHEALTHY_STALE_MULTIPLIER;

	@Value("${vts.quote.mt5.alert-interval-ms:" + DEFAULT_ALERT_INTERVAL_MS + "}")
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
	private static final ConcurrentHashMap<String, Boolean> lastPingOkMap = new ConcurrentHashMap<>();
	private static final ConcurrentHashMap<String, AtomicInteger> consecutivePingFailureCountMap = new ConcurrentHashMap<>();
	private final Set<String> registeredMetricSources = ConcurrentHashMap.newKeySet();
	private final Set<String> connectionFallbackLoggedSources = ConcurrentHashMap.newKeySet();

	/**
	 * 同步行情定时监听
	 */
	@Scheduled(cron = "0/20 * * * * ? ")	// 从0秒开始，每隔20秒运行一次
	public void connectMonitor() {
		connectMonitor(System.currentTimeMillis());
	}

	void connectMonitor(long nowMs) {
		Set<Map.Entry<String, Mt5ConnectInfo>> entrySet = Mt5ConnectStart.infoMap.entrySet();
		for (Map.Entry<String, Mt5ConnectInfo> entry : entrySet) {
			String quoteSource = entry.getKey();
			Mt5ConnectInfo mt5ConnectInfo = entry.getValue();
			if (quoteSource == null || mt5ConnectInfo == null) {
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
			long timeoutMs = resolveTimeoutMs(mt5ConnectInfo);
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
					quoteSourceMarketService.reConnect(mt5ConnectInfo.getQuoteSourceCode());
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

		// 心跳连接
		Enumeration<String> mt5Keys = Mt5ConnectStart.marketMap.keys();
		while (mt5Keys.hasMoreElements()) {
			String key = mt5Keys.nextElement();
			MT5API mt5API = Mt5ConnectStart.marketMap.get(key);
			if (mt5API == null) {
				continue;
			}
			try {
				boolean ok;
				if (mt5API.isTradePingSupported()) {
					ok = mt5API.PingPong();
				} else {
					if (connectionFallbackLoggedSources.add(key)) {
						log.info("SKIP[adapter={}, quoteSource={}] skipping trade-based PingPong probe (account cannot sign trade requests); using Connected() instead",
							ADAPTER_NAME, key);
					}
					ok = mt5API.Connected();
				}
				lastPingOkMap.put(key, ok);
				if (ok) {
					consecutivePingFailureCountMap.computeIfAbsent(key, k -> new AtomicInteger(0)).set(0);
				} else {
					int pingFails = consecutivePingFailureCountMap.computeIfAbsent(key, k -> new AtomicInteger(0)).incrementAndGet();
					if (pingFails >= Math.max(1, unhealthyReconnectThreshold)) {
						unhealthySinceMap.putIfAbsent(key, nowMs);
						log.error("ALERT[adapter={}, quoteSource={}] MT5 PingPong UNHEALTHY (consecutivePingFailures={})",
							ADAPTER_NAME, key, pingFails);
					} else {
						log.warn("ALERT[adapter={}, quoteSource={}] MT5 PingPong returned false (consecutivePingFailures={})",
							ADAPTER_NAME, key, pingFails);
					}
				}
			} catch (Exception e) {
				lastPingOkMap.put(key, false);
				int pingFails = consecutivePingFailureCountMap.computeIfAbsent(key, k -> new AtomicInteger(0)).incrementAndGet();
				if (pingFails >= Math.max(1, unhealthyReconnectThreshold)) {
					unhealthySinceMap.putIfAbsent(key, nowMs);
				}
				log.error("ALERT[adapter={}, quoteSource={}] MT5 PingPong threw exception (consecutivePingFailures={}): {}",
					ADAPTER_NAME, key, pingFails, e.getMessage());
			}
		}
	}

	/**
	 * Returns an observable health snapshot for all configured MT5 quote sources.
	 */
	public Map<String, QuoteHealthSnapshot> getHealthSnapshot() {
		return getHealthSnapshot(System.currentTimeMillis());
	}

	Map<String, QuoteHealthSnapshot> getHealthSnapshot(long nowMs) {
		Map<String, QuoteHealthSnapshot> snapshots = new LinkedHashMap<>();
		for (Map.Entry<String, Mt5ConnectInfo> entry : Mt5ConnectStart.infoMap.entrySet()) {
			String quoteSource = entry.getKey();
			Mt5ConnectInfo info = entry.getValue();
			if (quoteSource == null || info == null) {
				continue;
			}
			snapshots.put(quoteSource, buildSnapshot(quoteSource, info, nowMs));
		}
		return Collections.unmodifiableMap(snapshots);
	}

	private QuoteHealthSnapshot buildSnapshot(String quoteSource, Mt5ConnectInfo info, long nowMs) {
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
		boolean lastPingOk = lastPingOkMap.getOrDefault(quoteSource, true);
		int consecutivePingFailures = getCounter(consecutivePingFailureCountMap, quoteSource);
		HealthStatus status = computeStatus(staleDurationMs, timeoutMs, consecutiveReconnects, consecutivePingFailures);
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
			reconnectFailures,
			lastPingOk,
			consecutivePingFailures
		);
	}

	private void updateFreshQuoteTracking(String quoteSource, long syncTime) {
		Long lastReset = lastReconnectResetTimeMap.get(quoteSource);
		if (lastReset == null || syncTime > lastReset) {
			lastRealQuoteTimeMap.put(quoteSource, syncTime);
			AtomicInteger consecutive = consecutiveReconnectCountMap.get(quoteSource);
			int prevConsecutive = consecutive != null ? consecutive.getAndSet(0) : 0;
			int consecutivePingFailures = getCounter(consecutivePingFailureCountMap, quoteSource);
			// Do not falsely clear unhealthySinceMap / log HEALTHY recovery while ping/connection checks remain failing.
			if (consecutivePingFailures >= Math.max(1, unhealthyReconnectThreshold)) {
				return;
			}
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
		int consecutivePingFailures = getCounter(consecutivePingFailureCountMap, quoteSource);
		boolean lastPingOk = lastPingOkMap.getOrDefault(quoteSource, true);
		HealthStatus status = computeStatus(continuousStaleMs, timeoutMs, consecutiveReconnects, consecutivePingFailures);
		if (status == HealthStatus.UNHEALTHY) {
			unhealthySinceMap.putIfAbsent(quoteSource, nowMs);
			if (tryAcquireAlertWindow(quoteSource, nowMs)) {
				long alerts = alertCountMap.computeIfAbsent(quoteSource, k -> new AtomicLong(0L)).incrementAndGet();
				log.error("ALERT[adapter={}, quoteSource={}] quote feed UNHEALTHY: staleDurationMs={}, timeoutMs={}, consecutiveReconnects={}, totalReconnects={}, lastPingOk={}, consecutivePingFailures={}, unhealthySinceMs={}, alertCount={}",
					ADAPTER_NAME, quoteSource, continuousStaleMs, timeoutMs, consecutiveReconnects, totalReconnects,
					lastPingOk, consecutivePingFailures, unhealthySinceMap.get(quoteSource), alerts);
			}
		} else if (status == HealthStatus.DEGRADED) {
			if (tryAcquireAlertWindow(quoteSource, nowMs)) {
				long alerts = alertCountMap.computeIfAbsent(quoteSource, k -> new AtomicLong(0L)).incrementAndGet();
				log.warn("ALERT[adapter={}, quoteSource={}] quote feed DEGRADED: staleDurationMs={}, timeoutMs={}, consecutiveReconnects={}, totalReconnects={}, lastPingOk={}, consecutivePingFailures={}, alertCount={}",
					ADAPTER_NAME, quoteSource, continuousStaleMs, timeoutMs, consecutiveReconnects, totalReconnects,
					lastPingOk, consecutivePingFailures, alerts);
			}
		}
	}

	private HealthStatus computeStatus(long staleDurationMs, long timeoutMs, int consecutiveReconnects, int consecutivePingFailures) {
		long unhealthyStaleMs = timeoutMs * Math.max(1, unhealthyStaleMultiplier);
		int threshold = Math.max(1, unhealthyReconnectThreshold);
		if (consecutiveReconnects >= threshold || staleDurationMs >= unhealthyStaleMs || consecutivePingFailures >= threshold) {
			return HealthStatus.UNHEALTHY;
		}
		if (consecutiveReconnects > 0 || staleDurationMs >= (timeoutMs / 2) || consecutivePingFailures > 0) {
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

	private static long resolveTimeoutMs(Mt5ConnectInfo info) {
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
		lastPingOkMap.clear();
		consecutivePingFailureCountMap.clear();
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
		private final boolean lastPingOk;
		private final int consecutivePingFailures;

		public QuoteHealthSnapshot(String quoteSource, HealthStatus status, long lastQuoteTimeMs,
								   long staleDurationMs, long timeoutMs, int totalReconnectCount,
								   int consecutiveReconnectCount, long lastReconnectTimeMs,
								   long unhealthySinceMs, long alertCount, int reconnectFailureCount,
								   boolean lastPingOk, int consecutivePingFailures) {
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
			this.lastPingOk = lastPingOk;
			this.consecutivePingFailures = consecutivePingFailures;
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

		public boolean isLastPingOk() {
			return lastPingOk;
		}

		public int getConsecutivePingFailures() {
			return consecutivePingFailures;
		}
	}
}
