package org.trade.market.primexm.cron;

import io.micrometer.core.instrument.simple.SimpleMeterRegistry;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.trade.market.primexm.conf.PrimexmConnectInfo;
import org.trade.market.primexm.conf.PrimexmConnectStart;
import org.trade.market.service.IQuoteSourceMarketService;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

class PrimexmReconnectCronTest {

	@BeforeEach
	void setUp() {
		PrimexmConnectStart.infoMap.clear();
		PrimexmConnectStart.marketMap.clear();
		PrimexmReconnectCron.resetHealthState();
	}

	@AfterEach
	void tearDown() {
		PrimexmConnectStart.infoMap.clear();
		PrimexmConnectStart.marketMap.clear();
		PrimexmReconnectCron.resetHealthState();
	}

	@Test
	void tracksStaleDurationUnhealthyThresholdAlertsAndRecovery() throws Exception {
		IQuoteSourceMarketService marketService = mock(IQuoteSourceMarketService.class);
		SimpleMeterRegistry registry = new SimpleMeterRegistry();

		PrimexmReconnectCron cron = new PrimexmReconnectCron();
		inject(cron, "quoteSourceMarketService", marketService);
		inject(cron, "meterRegistry", registry);
		cron.configureForTest(3, 2, 60_000L);

		PrimexmConnectInfo info = new PrimexmConnectInfo();
		info.setQuoteSourceCode("PRIMEXM_LD4");
		info.setTimeout(180_000L);
		PrimexmConnectStart.infoMap.put("PRIMEXM_LD4", info);

		long t0 = 1_700_000_000_000L;
		PrimexmReconnectCron.syncTimeMap.put("PRIMEXM_LD4", t0);

		// 1) Healthy
		cron.connectMonitor(t0 + 20_000L);
		PrimexmReconnectCron.QuoteHealthSnapshot s1 = cron.getHealthSnapshot(t0 + 20_000L).get("PRIMEXM_LD4");
		assertNotNull(s1);
		assertEquals(PrimexmReconnectCron.HealthStatus.HEALTHY, s1.getStatus());
		assertEquals(20_000L, s1.getStaleDurationMs());
		assertEquals(0, s1.getTotalReconnectCount());

		// 2) First reconnect at 190s -> DEGRADED
		cron.connectMonitor(t0 + 190_000L);
		verify(marketService, times(1)).reConnect("PRIMEXM_LD4");
		PrimexmReconnectCron.QuoteHealthSnapshot s2 = cron.getHealthSnapshot(t0 + 190_000L).get("PRIMEXM_LD4");
		assertEquals(PrimexmReconnectCron.HealthStatus.DEGRADED, s2.getStatus());
		assertEquals(1, s2.getTotalReconnectCount());
		assertEquals(1, s2.getConsecutiveReconnectCount());
		assertEquals(190_000L, s2.getStaleDurationMs());
		assertEquals(1L, s2.getAlertCount());

		// 3) Second reconnect at 380s (>= 2x timeout = 360s) -> UNHEALTHY
		cron.connectMonitor(t0 + 380_000L);
		verify(marketService, times(2)).reConnect("PRIMEXM_LD4");
		PrimexmReconnectCron.QuoteHealthSnapshot s3 = cron.getHealthSnapshot(t0 + 380_000L).get("PRIMEXM_LD4");
		assertEquals(PrimexmReconnectCron.HealthStatus.UNHEALTHY, s3.getStatus());
		assertEquals(2, s3.getTotalReconnectCount());
		assertEquals(2, s3.getConsecutiveReconnectCount());
		assertEquals(380_000L, s3.getStaleDurationMs());
		assertTrue(s3.getUnhealthySinceMs() > 0L);
		assertEquals(2L, s3.getAlertCount());

		// Rate-limited within 60s alert interval
		cron.connectMonitor(t0 + 400_000L);
		assertEquals(2L, cron.getHealthSnapshot(t0 + 400_000L).get("PRIMEXM_LD4").getAlertCount());

		// Check Micrometer gauge
		assertEquals(2.0, registry.get("vts.quote.adapter.reconnect.count")
			.tag("adapter", "primexm").tag("quoteSource", "PRIMEXM_LD4").gauge().value());

		// 4) Recovery upon fresh quote
		long freshTs = t0 + 410_000L;
		PrimexmReconnectCron.syncTimeMap.put("PRIMEXM_LD4", freshTs);
		cron.connectMonitor(freshTs + 1_000L);
		PrimexmReconnectCron.QuoteHealthSnapshot recovered = cron.getHealthSnapshot(freshTs + 1_000L).get("PRIMEXM_LD4");
		assertEquals(PrimexmReconnectCron.HealthStatus.HEALTHY, recovered.getStatus());
		assertEquals(0, recovered.getConsecutiveReconnectCount());
		assertEquals(2, recovered.getTotalReconnectCount());
		assertEquals(0L, recovered.getUnhealthySinceMs());
	}

	@Test
	void reconnectExceptionDoesNotStopMonitoringOtherSources() throws Exception {
		IQuoteSourceMarketService marketService = mock(IQuoteSourceMarketService.class);
		doThrow(new RuntimeException("FIX logon failed")).when(marketService).reConnect("PXM_A");

		PrimexmReconnectCron cron = new PrimexmReconnectCron();
		inject(cron, "quoteSourceMarketService", marketService);

		PrimexmConnectInfo infoA = new PrimexmConnectInfo();
		infoA.setQuoteSourceCode("PXM_A");
		infoA.setTimeout(60_000L);
		PrimexmConnectInfo infoB = new PrimexmConnectInfo();
		infoB.setQuoteSourceCode("PXM_B");
		infoB.setTimeout(60_000L);

		PrimexmConnectStart.infoMap.put("PXM_A", infoA);
		PrimexmConnectStart.infoMap.put("PXM_B", infoB);

		long t0 = 1_700_000_000_000L;
		PrimexmReconnectCron.syncTimeMap.put("PXM_A", t0);
		PrimexmReconnectCron.syncTimeMap.put("PXM_B", t0);

		cron.connectMonitor(t0 + 70_000L);

		Map<String, PrimexmReconnectCron.QuoteHealthSnapshot> snapshots = cron.getHealthSnapshot(t0 + 70_000L);
		assertEquals(1, snapshots.get("PXM_A").getReconnectFailureCount());
		assertEquals(1, snapshots.get("PXM_B").getTotalReconnectCount());
		verify(marketService, times(1)).reConnect("PXM_A");
		verify(marketService, times(1)).reConnect("PXM_B");
	}

	private static void inject(Object target, String fieldName, Object value) throws Exception {
		Field field = target.getClass().getDeclaredField(fieldName);
		field.setAccessible(true);
		field.set(target, value);
	}
}
