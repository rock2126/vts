package org.trade.market.mt5.cron;

import io.micrometer.core.instrument.simple.SimpleMeterRegistry;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.trade.market.mt5.conf.Mt5ConnectInfo;
import org.trade.market.mt5.conf.Mt5ConnectStart;
import org.trade.market.mt5.mt5.AccountRec;
import org.trade.market.mt5.mt5.MT5API;
import org.trade.market.mt5.mt5.SymbolInfo;
import org.trade.market.service.IQuoteSourceMarketService;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class Mt5ReconnectCronTest {

	@BeforeEach
	void setUp() {
		Mt5ConnectStart.infoMap.clear();
		Mt5ConnectStart.marketMap.clear();
		Mt5ReconnectCron.resetHealthState();
	}

	@AfterEach
	void tearDown() {
		Mt5ConnectStart.infoMap.clear();
		Mt5ConnectStart.marketMap.clear();
		Mt5ReconnectCron.resetHealthState();
	}

	@Test
	void tracksStaleDurationReconnectEscalationToUnhealthyAndRecovery() throws Exception {
		RecordingQuoteService stubService = new RecordingQuoteService();
		SimpleMeterRegistry registry = new SimpleMeterRegistry();

		Mt5ReconnectCron cron = new Mt5ReconnectCron();
		inject(cron, "quoteSourceMarketService", stubService);
		inject(cron, "meterRegistry", registry);
		cron.configureForTest(2, 2, 60_000L);

		Mt5ConnectInfo info = new Mt5ConnectInfo();
		info.setQuoteSourceCode("MT5_LIVE");
		info.setTimeout(180_000L);
		Mt5ConnectStart.infoMap.put("MT5_LIVE", info);

		long t0 = 1_700_000_000_000L;
		Mt5ReconnectCron.syncTimeMap.put("MT5_LIVE", t0);

		// 1) Healthy within 30s
		cron.connectMonitor(t0 + 30_000L);
		Mt5ReconnectCron.QuoteHealthSnapshot snap1 = cron.getHealthSnapshot(t0 + 30_000L).get("MT5_LIVE");
		assertNotNull(snap1);
		assertEquals(Mt5ReconnectCron.HealthStatus.HEALTHY, snap1.getStatus());
		assertEquals(30_000L, snap1.getStaleDurationMs());
		assertEquals(0, snap1.getTotalReconnectCount());
		assertEquals(0L, snap1.getAlertCount());

		// 2) Degraded when stale >= timeout/2 (100s) before reconnect threshold
		cron.connectMonitor(t0 + 100_000L);
		Mt5ReconnectCron.QuoteHealthSnapshot snap2 = cron.getHealthSnapshot(t0 + 100_000L).get("MT5_LIVE");
		assertEquals(Mt5ReconnectCron.HealthStatus.DEGRADED, snap2.getStatus());
		assertEquals(100_000L, snap2.getStaleDurationMs());
		assertEquals(0, snap2.getTotalReconnectCount());
		assertEquals(1L, snap2.getAlertCount());

		// 3) First timeout (> 180s): triggers reconnect #1 (still DEGRADED because consecutive=1 < 2, stale=190s < 360s)
		cron.connectMonitor(t0 + 190_000L);
		assertEquals(1, stubService.reconnectedSources.size());
		assertEquals("MT5_LIVE", stubService.reconnectedSources.get(0));
		Mt5ReconnectCron.QuoteHealthSnapshot snap3 = cron.getHealthSnapshot(t0 + 190_000L).get("MT5_LIVE");
		assertEquals(Mt5ReconnectCron.HealthStatus.DEGRADED, snap3.getStatus());
		assertEquals(1, snap3.getTotalReconnectCount());
		assertEquals(1, snap3.getConsecutiveReconnectCount());
		assertEquals(190_000L, snap3.getStaleDurationMs());
		assertEquals(2L, snap3.getAlertCount());

		// 4) No fresh quote arrives; another > 180s passes -> reconnect #2 -> UNHEALTHY (consecutive=2, stale=380s)
		cron.connectMonitor(t0 + 380_000L);
		assertEquals(2, stubService.reconnectedSources.size());
		Mt5ReconnectCron.QuoteHealthSnapshot snap4 = cron.getHealthSnapshot(t0 + 380_000L).get("MT5_LIVE");
		assertEquals(Mt5ReconnectCron.HealthStatus.UNHEALTHY, snap4.getStatus());
		assertEquals(2, snap4.getTotalReconnectCount());
		assertEquals(2, snap4.getConsecutiveReconnectCount());
		assertEquals(380_000L, snap4.getStaleDurationMs());
		assertTrue(snap4.getUnhealthySinceMs() > 0L);
		assertEquals(3L, snap4.getAlertCount());

		// Rate limiting check: tick 10s later does NOT spam alertCount
		cron.connectMonitor(t0 + 390_000L);
		assertEquals(3L, cron.getHealthSnapshot(t0 + 390_000L).get("MT5_LIVE").getAlertCount());

		// Micrometer gauges reflect reconnect count & unhealthy state
		assertEquals(2.0, registry.get("vts.quote.adapter.reconnect.count")
			.tag("adapter", "mt5").tag("quoteSource", "MT5_LIVE").gauge().value());

		// 5) Fresh quote arrives -> status recovers to HEALTHY, consecutive resets, totalReconnectCount preserved
		long recoveryTime = t0 + 400_000L;
		Mt5ReconnectCron.syncTimeMap.put("MT5_LIVE", recoveryTime);
		cron.connectMonitor(recoveryTime + 5_000L);
		Mt5ReconnectCron.QuoteHealthSnapshot recovered = cron.getHealthSnapshot(recoveryTime + 5_000L).get("MT5_LIVE");
		assertEquals(Mt5ReconnectCron.HealthStatus.HEALTHY, recovered.getStatus());
		assertEquals(0, recovered.getConsecutiveReconnectCount());
		assertEquals(2, recovered.getTotalReconnectCount());
		assertEquals(0L, recovered.getUnhealthySinceMs());
		assertEquals(5_000L, recovered.getStaleDurationMs());
	}

	@Test
	void reconnectExceptionIsIsolatedAndCountedWithoutAbortingOtherSources() throws Exception {
		RecordingQuoteService stubService = new RecordingQuoteService();
		stubService.failSource = "MT5_FAIL";

		Mt5ReconnectCron cron = new Mt5ReconnectCron();
		inject(cron, "quoteSourceMarketService", stubService);

		Mt5ConnectInfo failInfo = new Mt5ConnectInfo();
		failInfo.setQuoteSourceCode("MT5_FAIL");
		failInfo.setTimeout(60_000L);
		Mt5ConnectInfo okInfo = new Mt5ConnectInfo();
		okInfo.setQuoteSourceCode("MT5_OK");
		okInfo.setTimeout(60_000L);

		Mt5ConnectStart.infoMap.put("MT5_FAIL", failInfo);
		Mt5ConnectStart.infoMap.put("MT5_OK", okInfo);

		long t0 = 1_700_000_000_000L;
		Mt5ReconnectCron.syncTimeMap.put("MT5_FAIL", t0);
		Mt5ReconnectCron.syncTimeMap.put("MT5_OK", t0);

		cron.connectMonitor(t0 + 70_000L);

		Map<String, Mt5ReconnectCron.QuoteHealthSnapshot> snapshots = cron.getHealthSnapshot(t0 + 70_000L);
		assertEquals(1, snapshots.get("MT5_FAIL").getReconnectFailureCount());
		assertEquals(1, snapshots.get("MT5_OK").getTotalReconnectCount());
		assertTrue(stubService.reconnectedSources.contains("MT5_OK"));
	}

	@Test
	void tradePingSupportMatchesAccountCapabilities() throws Exception {
		MT5API api = new MT5API(1L, "test", "localhost", 443);
		api.Account = new AccountRec();
		api.Symbols.Infos = new SymbolInfo[]{new SymbolInfo()};
		setTradeBuild(api, 3000);

		// No ProtectKey and no PfxFile -> cannot sign trade ping
		assertFalse(api.isTradePingSupported());

		// Investor mode with PfxFile + password -> still cannot send trade ping
		api.Account.TradeFlags = 8;
		api.PfxFile = new byte[]{1};
		api.PfxFilePassword = "test-only";
		assertFalse(api.isTradePingSupported());

		// Non-investor with PfxFile but null password -> cannot sign trade ping
		api.Account.TradeFlags = 0;
		api.PfxFilePassword = null;
		assertFalse(api.isTradePingSupported());

		// Non-investor with PfxFile + password -> supported
		api.PfxFilePassword = "test-only";
		assertTrue(api.isTradePingSupported());

		// Legacy TradeBuild <= 1349 -> supported
		api.PfxFile = null;
		api.PfxFilePassword = null;
		setTradeBuild(api, 1300);
		assertTrue(api.isTradePingSupported());
	}

	@Test
	void pingFailurePreventsFalseHealthyOscillationOnFreshQuotes() throws Exception {
		RecordingQuoteService stubService = new RecordingQuoteService();
		Mt5ReconnectCron cron = new Mt5ReconnectCron();
		inject(cron, "quoteSourceMarketService", stubService);
		cron.configureForTest(3, 2, 60_000L);

		Mt5ConnectInfo info = new Mt5ConnectInfo();
		info.setQuoteSourceCode("MT5_PING_FAIL");
		info.setTimeout(180_000L);
		Mt5ConnectStart.infoMap.put("MT5_PING_FAIL", info);

		AtomicInteger pingCalls = new AtomicInteger();
		MT5API failingApi = new MT5API(1L, "test", "localhost", 443) {
			@Override
			public boolean isTradePingSupported() {
				return true;
			}

			@Override
			public boolean PingPong() {
				pingCalls.incrementAndGet();
				return false;
			}
		};
		Mt5ConnectStart.marketMap.put("MT5_PING_FAIL", failingApi);

		long t0 = 1_700_000_000_000L;
		Mt5ReconnectCron.syncTimeMap.put("MT5_PING_FAIL", t0);
		cron.connectMonitor(t0 + 1_000L);
		cron.connectMonitor(t0 + 21_000L);
		cron.connectMonitor(t0 + 41_000L);

		Mt5ReconnectCron.QuoteHealthSnapshot unhealthy = cron.getHealthSnapshot(t0 + 41_000L).get("MT5_PING_FAIL");
		assertEquals(3, pingCalls.get());
		assertEquals(3, unhealthy.getConsecutivePingFailures());
		assertEquals(Mt5ReconnectCron.HealthStatus.UNHEALTHY, unhealthy.getStatus());
		long unhealthySince = unhealthy.getUnhealthySinceMs();
		assertTrue(unhealthySince > 0L);

		// Fresh quote arrives while ping is still failing -> unhealthySinceMs MUST stay preserved (no false RECOVERY)
		Mt5ReconnectCron.syncTimeMap.put("MT5_PING_FAIL", t0 + 60_000L);
		cron.connectMonitor(t0 + 61_000L);
		Mt5ReconnectCron.QuoteHealthSnapshot stillUnhealthy = cron.getHealthSnapshot(t0 + 61_000L).get("MT5_PING_FAIL");
		assertEquals(Mt5ReconnectCron.HealthStatus.UNHEALTHY, stillUnhealthy.getStatus());
		assertEquals(4, stillUnhealthy.getConsecutivePingFailures());
		assertEquals(unhealthySince, stillUnhealthy.getUnhealthySinceMs());
	}

	@Test
	void degradedPingFailureAlsoKeepsUnhealthySinceOnFreshQuote() throws Exception {
		RecordingQuoteService stubService = new RecordingQuoteService();
		Mt5ReconnectCron cron = new Mt5ReconnectCron();
		inject(cron, "quoteSourceMarketService", stubService);
		cron.configureForTest(3, 2, 60_000L);

		Mt5ConnectInfo info = new Mt5ConnectInfo();
		info.setQuoteSourceCode("MT5_DEGRADED");
		info.setTimeout(180_000L);
		Mt5ConnectStart.infoMap.put("MT5_DEGRADED", info);

		MT5API degradedApi = new MT5API(1L, "test", "localhost", 443) {
			@Override
			public boolean isTradePingSupported() {
				return true;
			}

			@Override
			public boolean PingPong() {
				return false;
			}
		};
		Mt5ConnectStart.marketMap.put("MT5_DEGRADED", degradedApi);

		long t0 = 1_700_000_000_000L;
		Mt5ReconnectCron.syncTimeMap.put("MT5_DEGRADED", t0);
		// Trigger 1 ping failure -> DEGRADED (1 < threshold=3), simulate unhealthySinceMap previously set
		cron.connectMonitor(t0 + 1_000L);
		Field unhealthyField = Mt5ReconnectCron.class.getDeclaredField("unhealthySinceMap");
		unhealthyField.setAccessible(true);
		@SuppressWarnings("unchecked")
		Map<String, Long> unhealthyMap = (Map<String, Long>) unhealthyField.get(null);
		unhealthyMap.put("MT5_DEGRADED", t0);

		Mt5ReconnectCron.syncTimeMap.put("MT5_DEGRADED", t0 + 20_000L);
		cron.connectMonitor(t0 + 21_000L);
		Mt5ReconnectCron.QuoteHealthSnapshot snap = cron.getHealthSnapshot(t0 + 21_000L).get("MT5_DEGRADED");
		assertEquals(Mt5ReconnectCron.HealthStatus.DEGRADED, snap.getStatus());
		assertEquals(2, snap.getConsecutivePingFailures());
		assertEquals(t0, snap.getUnhealthySinceMs());
	}

	@Test
	void quoteOnlyAccountSkipsOrderClosePingAndStillDetectsDisconnect() throws Exception {
		RecordingQuoteService stubService = new RecordingQuoteService();
		Mt5ReconnectCron cron = new Mt5ReconnectCron();
		inject(cron, "quoteSourceMarketService", stubService);
		cron.configureForTest(3, 2, 60_000L);

		Mt5ConnectInfo info = new Mt5ConnectInfo();
		info.setQuoteSourceCode("MT5_INVESTOR");
		info.setTimeout(180_000L);
		Mt5ConnectStart.infoMap.put("MT5_INVESTOR", info);

		AtomicInteger pingCalls = new AtomicInteger();
		MT5API investorApi = new MT5API(1L, "test", "localhost", 443) {
			@Override
			public boolean PingPong() {
				pingCalls.incrementAndGet();
				throw new AssertionError("OrderClose-based PingPong must not be called for quote-only account");
			}
		};
		investorApi.Account = new AccountRec();
		investorApi.Account.TradeFlags = 8;
		setTradeBuild(investorApi, 3000);
		investorApi.Symbols.Infos = new SymbolInfo[]{new SymbolInfo()};
		Mt5ConnectStart.marketMap.put("MT5_INVESTOR", investorApi);

		long t0 = 1_700_000_000_000L;
		Mt5ReconnectCron.syncTimeMap.put("MT5_INVESTOR", t0);
		cron.connectMonitor(t0 + 1_000L);
		cron.connectMonitor(t0 + 21_000L);
		cron.connectMonitor(t0 + 41_000L);

		assertEquals(0, pingCalls.get());
		Mt5ReconnectCron.QuoteHealthSnapshot snap = cron.getHealthSnapshot(t0 + 41_000L).get("MT5_INVESTOR");
		assertFalse(snap.isLastPingOk());
		assertEquals(3, snap.getConsecutivePingFailures());
		assertEquals(Mt5ReconnectCron.HealthStatus.UNHEALTHY, snap.getStatus());
	}

	private static void setTradeBuild(MT5API api, int tradeBuild) throws Exception {
		Field connField = MT5API.class.getDeclaredField("Connection");
		connField.setAccessible(true);
		Object conn = connField.get(api);
		Field buildField = conn.getClass().getDeclaredField("TradeBuild");
		buildField.setAccessible(true);
		buildField.setShort(conn, (short) tradeBuild);
	}

	private static void inject(Object target, String fieldName, Object value) throws Exception {
		Field field = target.getClass().getDeclaredField(fieldName);
		field.setAccessible(true);
		field.set(target, value);
	}

	private static final class RecordingQuoteService implements IQuoteSourceMarketService {
		final List<String> reconnectedSources = new ArrayList<>();
		String failSource;

		@Override
		public void startConnect(String quoteSource) {
		}

		@Override
		public void reConnect(String quoteSource) {
			reconnectedSources.add(quoteSource);
			if (quoteSource != null && quoteSource.equals(failSource)) {
				throw new RuntimeException("Simulated MT5 socket failure");
			}
		}

		@Override
		public void closeConnect(String quoteSource) {
		}

		@Override
		public Boolean isConnect(String quoteSource) {
			return true;
		}

		@Override
		public void subSymbol(String quoteSource, String symbol) {
		}

		@Override
		public void unsubSymbol(String quoteSource, String symbol) {
		}

		@Override
		public void unsubAllSymbol(String quoteSource) {
		}

		@Override
		public void subAllSymbol(String quoteSource) {
		}
	}
}
