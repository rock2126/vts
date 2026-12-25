package org.trade.market.primexm.service;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;
import org.trade.market.conf.StaticCacheInfo;
import org.trade.market.primexm.conf.PrimexmConnectInfo;
import org.trade.market.primexm.conf.PrimexmConnectStart;
import org.trade.market.primexm.cron.PrimexmReconnectCron;
import org.trade.market.primexm.market.Stream;
import org.trade.market.primexm.market.StreamInitiator;
import org.trade.market.primexm.service.impl.PrimexmMarketServiceImpl;
import org.trade.market.service.IMarketService;
import org.trade.market.vo.HedgeCancelVO;
import org.trade.market.vo.HedgeOrderVO;
import quickfix.Initiator;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class PrimexmMarketServiceImplTest {

	private PrimexmMarketServiceImpl service;
	private IMarketService marketService;
	private Stream stream;
	private StreamInitiator initiator;
	private Initiator fixSession;

	@BeforeEach
	void setUp() {
		StaticCacheInfo.subscribeSymbolMap.clear();
		PrimexmConnectStart.marketMap.clear();
		PrimexmConnectStart.infoMap.clear();
		PrimexmReconnectCron.syncTimeMap.clear();

		marketService = mock(IMarketService.class);
		service = new PrimexmMarketServiceImpl();
		ReflectionTestUtils.setField(service, "marketService", marketService);

		stream = mock(Stream.class);
		initiator = mock(StreamInitiator.class);
		fixSession = mock(Initiator.class);
		stream.initiator = initiator;
		stream.session = fixSession;
	}

	@AfterEach
	void tearDown() {
		StaticCacheInfo.subscribeSymbolMap.clear();
		PrimexmConnectStart.marketMap.clear();
		PrimexmConnectStart.infoMap.clear();
		PrimexmReconnectCron.syncTimeMap.clear();
	}

	@Test
	void subAllSymbolMatchesExactQuoteSourcePrefixAndPreservesHyphenatedSymbols() {
		PrimexmConnectStart.marketMap.put("prime", stream);
		StaticCacheInfo.subscribeSymbolMap.put("prime-EURUSD", List.of("EURUSD"));
		StaticCacheInfo.subscribeSymbolMap.put("prime-BTC-USD", List.of("BTC-USD"));
		StaticCacheInfo.subscribeSymbolMap.put("prime2-GBPUSD", List.of("GBPUSD"));
		StaticCacheInfo.subscribeSymbolMap.put("other-XAUUSD", List.of("XAUUSD"));

		service.subAllSymbol("prime");

		verify(initiator).subscribe("EURUSD");
		verify(initiator).subscribe("BTC-USD");
		verify(initiator, never()).subscribe("GBPUSD");
		verify(initiator, never()).subscribe("XAUUSD");
		verifyNoMoreInteractions(initiator);
	}

	@Test
	void subAllSymbolIsolatesPerSymbolExceptionSoRemainingSymbolsStillSubscribe() {
		PrimexmConnectStart.marketMap.put("prime", stream);
		StaticCacheInfo.subscribeSymbolMap.put("prime-BADSYM", List.of("BADSYM"));
		StaticCacheInfo.subscribeSymbolMap.put("prime-EURUSD", List.of("EURUSD"));
		StaticCacheInfo.subscribeSymbolMap.put("prime-XAUUSD", List.of("XAUUSD"));
		doThrow(new RuntimeException("invalid symbol")).when(initiator).subscribe("BADSYM");

		assertDoesNotThrow(() -> service.subAllSymbol("prime"));

		verify(initiator).subscribe("BADSYM");
		verify(initiator).subscribe("EURUSD");
		verify(initiator).subscribe("XAUUSD");
	}

	@Test
	void unsubAllSymbolMatchesPrefixAndIsolatesErrors() {
		PrimexmConnectStart.marketMap.put("prime", stream);
		StaticCacheInfo.subscribeSymbolMap.put("prime-EURUSD", List.of("EURUSD"));
		StaticCacheInfo.subscribeSymbolMap.put("prime-FAIL", List.of("FAIL"));
		StaticCacheInfo.subscribeSymbolMap.put("prime2-USDJPY", List.of("USDJPY"));
		doThrow(new RuntimeException("unsubscribe failed")).when(initiator).unsubscribe("FAIL");

		assertDoesNotThrow(() -> service.unsubAllSymbol("prime"));

		verify(initiator).unsubscribe("EURUSD");
		verify(initiator).unsubscribe("FAIL");
		verify(initiator, never()).unsubscribe("USDJPY");
	}

	@Test
	void singleSymbolSubscribeAndUnsubscribeIsolateExceptionsAndMissingStreams() {
		assertDoesNotThrow(() -> service.subSymbol("missing", "EURUSD"));
		assertDoesNotThrow(() -> service.unsubSymbol("missing", "EURUSD"));
		assertFalse(service.isConnect("missing"));

		PrimexmConnectStart.marketMap.put("prime", stream);
		doThrow(new RuntimeException("network blip")).when(initiator).subscribe("EURUSD");
		doThrow(new RuntimeException("network blip")).when(initiator).unsubscribe("EURUSD");

		assertDoesNotThrow(() -> service.subSymbol("prime", "EURUSD"));
		assertDoesNotThrow(() -> service.unsubSymbol("prime", "EURUSD"));
	}

	@Test
	void placeOrderAndCancelOrderRequireActiveLoggedOnSession() {
		HedgeOrderVO order = new HedgeOrderVO();
		order.setQuoteSourceCode("prime");
		order.setOrderId(1001L);
		order.setSymbol("EURUSD");
		order.setBuySell("BUY");
		order.setQty(new BigDecimal("1.00"));
		order.setPrice(new BigDecimal("1.0850"));

		HedgeCancelVO cancel = new HedgeCancelVO();
		cancel.setQuoteSourceCode("prime");
		cancel.setOrderId(1001L);
		cancel.setClOrdId("prime-1");

		// Not registered in marketMap
		assertNull(service.placeOrder(order));
		assertFalse(service.cancelOrder(cancel));

		// Registered, but session not logged on
		PrimexmConnectStart.marketMap.put("prime", stream);
		when(fixSession.isLoggedOn()).thenReturn(false);
		assertNull(service.placeOrder(order));
		assertFalse(service.cancelOrder(cancel));
		verifyNoInteractions(initiator);

		// Session logged on
		when(fixSession.isLoggedOn()).thenReturn(true);
		when(initiator.sendOrder(order)).thenReturn("prime-1");
		when(initiator.cancelOrder(1001L, "prime-1")).thenReturn(true);

		assertEquals("prime-1", service.placeOrder(order));
		assertTrue(service.cancelOrder(cancel));
	}

	@Test
	void closeConnectDisconnectsAndCleansAllMaps() {
		PrimexmConnectStart.marketMap.put("prime", stream);
		PrimexmConnectStart.infoMap.put("prime", new PrimexmConnectInfo());
		PrimexmReconnectCron.syncTimeMap.put("prime", 123456L);

		service.closeConnect("prime");

		verify(stream).disconnect();
		assertFalse(PrimexmConnectStart.marketMap.containsKey("prime"));
		assertFalse(PrimexmConnectStart.infoMap.containsKey("prime"));
		assertFalse(PrimexmReconnectCron.syncTimeMap.containsKey("prime"));
	}

	@Test
	void reConnectRecordsConnectTimeAndResubscribesOnlyWhenReconnectSucceeds() {
		PrimexmConnectInfo info = new PrimexmConnectInfo();
		info.setId(77L);
		PrimexmConnectStart.infoMap.put("prime", info);
		PrimexmConnectStart.marketMap.put("prime", stream);
		StaticCacheInfo.subscribeSymbolMap.put("prime-EURUSD", List.of("EURUSD"));

		when(stream.connect()).thenReturn(false).thenReturn(true);

		service.reConnect("prime");
		verify(marketService, times(1)).saveLastConnectTime(77L);
		verify(stream, times(1)).disconnect();
		verify(initiator, never()).subscribe(anyString());

		service.reConnect("prime");
		verify(marketService, times(2)).saveLastConnectTime(77L);
		verify(initiator, times(1)).subscribe("EURUSD");
	}
}
