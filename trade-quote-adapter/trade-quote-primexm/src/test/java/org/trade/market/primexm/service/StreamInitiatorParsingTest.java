package org.trade.market.primexm.service;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.MockedStatic;
import org.springblade.common.dto.DepthDataDTO;
import org.springblade.common.dto.SymbolDepthDTO;
import org.springblade.core.tool.utils.SpringUtil;
import org.springframework.test.util.ReflectionTestUtils;
import org.trade.market.conf.StaticCacheInfo;
import org.trade.market.primexm.cron.PrimexmReconnectCron;
import org.trade.market.primexm.market.MarketBookInfo;
import org.trade.market.primexm.market.StreamInitiator;
import org.trade.market.service.ILpResultListener;
import org.trade.market.service.IMarketService;
import org.trade.market.vo.HedgeOrderVO;
import quickfix.Group;
import quickfix.Message;
import quickfix.SessionID;
import quickfix.field.*;
import quickfix.fix44.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class StreamInitiatorParsingTest {

	private StreamInitiator initiator;
	private IMarketService marketService;
	private SessionID sessionId;

	@BeforeEach
	void setUp() {
		clearCaches();
		initiator = new StreamInitiator("primexm1", "fixUser", "fixPass", "SENDER", "TARGET");
		marketService = mock(IMarketService.class);
		ReflectionTestUtils.setField(initiator, "marketService", marketService);
		sessionId = new SessionID("FIX.4.4", "SENDER", "TARGET");
	}

	@AfterEach
	void tearDown() {
		clearCaches();
	}

	private void clearCaches() {
		MarketBookInfo.symbolMap.clear();
		MarketBookInfo.marketMap.clear();
		MarketBookInfo.marketMapOld.clear();
		MarketBookInfo.holcMap.clear();
		StaticCacheInfo.quoteSourceEnabledMap.clear();
		StaticCacheInfo.quoteSourceSymbolsMap.clear();
		PrimexmReconnectCron.syncTimeMap.clear();
	}

	@Test
	void snapshotFullRefreshInitializesBookFiltersZeroPricesSortsAndPublishesWhenEnabled() {
		StaticCacheInfo.quoteSourceEnabledMap.put("primexm1", Boolean.TRUE);

		LocalDateTime sendingTime = LocalDateTime.of(2026, 12, 25, 10, 30, 0);
		MarketDataSnapshotFullRefresh snapshot = new MarketDataSnapshotFullRefresh();
		snapshot.set(new Symbol("EURUSD"));
		snapshot.getHeader().setUtcTimeStamp(SendingTime.FIELD, sendingTime);
		snapshot.set(new MDReqID("req-10"));

		snapshot.addGroup(mdEntry(0, 0, "1.0810", "100000"));
		snapshot.addGroup(mdEntry(0, 1, "1.0825", "200000"));
		snapshot.addGroup(mdEntry(0, 2, "0", "0"));
		snapshot.addGroup(mdEntry(1, 0, "1.0840", "150000"));
		snapshot.addGroup(mdEntry(1, 1, "1.0830", "250000"));

		initiator.onMessage(snapshot, sessionId);

		assertEquals("EURUSD", MarketBookInfo.symbolMap.get("req-10"));
		assertTrue(MarketBookInfo.marketMap.containsKey("req-10-0"));
		assertTrue(MarketBookInfo.marketMap.containsKey("req-10-1"));
		assertNotNull(MarketBookInfo.marketMapOld.get("req-10-0"));
		assertNotNull(MarketBookInfo.marketMapOld.get("req-10-1"));

		ArgumentCaptor<SymbolDepthDTO> depthCaptor = ArgumentCaptor.forClass(SymbolDepthDTO.class);
		verify(marketService).sendPriceBook(depthCaptor.capture());

		SymbolDepthDTO dto = depthCaptor.getValue();
		assertEquals("primexm1-EURUSD", dto.getQuoteSourceCode());
		assertEquals(sendingTime.toInstant(ZoneOffset.UTC).toEpochMilli(), dto.getTs());
		// Bids sorted descending, zero-price filtered out
		assertEquals(2, dto.getBids().size());
		assertEquals(0, new BigDecimal("1.0825").compareTo(dto.getBids().get(0).getPrice()));
		assertEquals(0, new BigDecimal("1.0810").compareTo(dto.getBids().get(1).getPrice()));
		// Asks sorted ascending
		assertEquals(2, dto.getAsks().size());
		assertEquals(0, new BigDecimal("1.0830").compareTo(dto.getAsks().get(0).getPrice()));
		assertEquals(0, new BigDecimal("1.0840").compareTo(dto.getAsks().get(1).getPrice()));
	}

	@Test
	void snapshotFullRefreshSkipsPublishWhenQuoteSourceDisabled() {
		StaticCacheInfo.quoteSourceEnabledMap.put("primexm1", Boolean.FALSE);

		MarketDataSnapshotFullRefresh snapshot = new MarketDataSnapshotFullRefresh();
		snapshot.set(new Symbol("XAUUSD"));
		snapshot.getHeader().setUtcTimeStamp(SendingTime.FIELD, LocalDateTime.of(2026, 12, 25, 10, 30, 0));
		snapshot.set(new MDReqID("req-11"));
		snapshot.addGroup(mdEntry(0, 0, "2600.10", "50"));
		snapshot.addGroup(mdEntry(1, 0, "2600.50", "50"));

		initiator.onMessage(snapshot, sessionId);

		assertEquals("XAUUSD", MarketBookInfo.symbolMap.get("req-11"));
		verifyNoInteractions(marketService);
	}

	@Test
	void massQuoteAppliesIncrementalUpdatesRemovalsAndPublishesSortedDepth() {
		StaticCacheInfo.quoteSourceEnabledMap.put("primexm1", Boolean.TRUE);
		MarketBookInfo.symbolMap.put("req-20", "EURUSD");
		MarketBookInfo.initMarketBook(
			"req-20",
			List.of(depth("1.0810", "100"), depth("1.0820", "200")),
			List.of(depth("1.0830", "100"), depth("1.0840", "200"))
		);

		LocalDateTime sendingTime = LocalDateTime.of(2026, 12, 25, 10, 31, 0);
		MassQuote massQuote = new MassQuote();
		massQuote.getHeader().setUtcTimeStamp(SendingTime.FIELD, sendingTime);

		MassQuote.NoQuoteSets quoteSet = new MassQuote.NoQuoteSets();
		quoteSet.set(new QuoteSetID("req-20"));

		// Update bid entry 0 to highest price, remove ask entry 0 (size = -1)
		MassQuote.NoQuoteSets.NoQuoteEntries entry0 = new MassQuote.NoQuoteSets.NoQuoteEntries();
		entry0.set(new QuoteEntryID("0"));
		entry0.setDecimal(134, new BigDecimal("300"));
		entry0.setDecimal(188, new BigDecimal("1.0825"));
		entry0.setDecimal(135, new BigDecimal("-1"));
		quoteSet.addGroup(entry0);

		// Update ask entry 1 price
		MassQuote.NoQuoteSets.NoQuoteEntries entry1 = new MassQuote.NoQuoteSets.NoQuoteEntries();
		entry1.set(new QuoteEntryID("1"));
		entry1.setDecimal(135, new BigDecimal("400"));
		entry1.setDecimal(190, new BigDecimal("1.0835"));
		quoteSet.addGroup(entry1);

		massQuote.addGroup(quoteSet);

		initiator.onMessage(massQuote, sessionId);

		assertTrue(PrimexmReconnectCron.syncTimeMap.containsKey("primexm1"));
		ArgumentCaptor<SymbolDepthDTO> depthCaptor = ArgumentCaptor.forClass(SymbolDepthDTO.class);
		verify(marketService).sendPriceBook(depthCaptor.capture());

		SymbolDepthDTO dto = depthCaptor.getValue();
		assertEquals("primexm1-EURUSD", dto.getQuoteSourceCode());
		assertEquals(2, dto.getBids().size());
		assertEquals(0, new BigDecimal("1.0825").compareTo(dto.getBids().get(0).getPrice()));
		assertEquals(0, new BigDecimal("1.0820").compareTo(dto.getBids().get(1).getPrice()));
		// Ask entry 0 was removed (-1 => price 0 => filtered out), leaving only entry 1
		assertEquals(1, dto.getAsks().size());
		assertEquals(0, new BigDecimal("1.0835").compareTo(dto.getAsks().get(0).getPrice()));
	}

	@Test
	void massQuoteIgnoresUninitializedQuoteSetId() {
		StaticCacheInfo.quoteSourceEnabledMap.put("primexm1", Boolean.TRUE);
		MarketBookInfo.initMarketBook("req-other", List.of(depth("1.0", "1")), List.of(depth("1.1", "1")));

		MassQuote massQuote = new MassQuote();
		massQuote.getHeader().setUtcTimeStamp(SendingTime.FIELD, LocalDateTime.of(2026, 12, 25, 10, 32, 0));
		MassQuote.NoQuoteSets quoteSet = new MassQuote.NoQuoteSets();
		quoteSet.set(new QuoteSetID("unknown-req"));
		massQuote.addGroup(quoteSet);

		assertDoesNotThrow(() -> initiator.onMessage(massQuote, sessionId));
		verifyNoInteractions(marketService);
	}

	@Test
	void securityListCachesSymbolsOnSuccessAndIgnoresErrorResult() {
		SecurityList ok = new SecurityList();
		ok.set(new SecurityRequestResult(0));
		SecurityList.NoRelatedSym sym1 = new SecurityList.NoRelatedSym();
		sym1.set(new Symbol("EURUSD"));
		SecurityList.NoRelatedSym sym2 = new SecurityList.NoRelatedSym();
		sym2.set(new Symbol("XAUUSD"));
		ok.addGroup(sym1);
		ok.addGroup(sym2);

		initiator.onMessage(ok, sessionId);
		assertEquals(List.of("EURUSD", "XAUUSD"), StaticCacheInfo.quoteSourceSymbolsMap.get("primexm1"));

		// Non-zero result should not overwrite cached symbols
		SecurityList error = new SecurityList();
		error.set(new SecurityRequestResult(2));
		initiator.onMessage(error, sessionId);
		assertEquals(List.of("EURUSD", "XAUUSD"), StaticCacheInfo.quoteSourceSymbolsMap.get("primexm1"));
	}

	@Test
	void executionReportNotifiesListenerAndCleansUpActiveMapsOnTerminalFill() {
		ILpResultListener listener = mock(ILpResultListener.class);
		HedgeOrderVO vo = new HedgeOrderVO();
		vo.setOrderId(9001L);
		initiator.clOrdToOrderId.put("primexm1-100", 9001L);
		initiator.clOrdToVO.put("primexm1-100", vo);

		ExecutionReport report = new ExecutionReport();
		report.set(new ClOrdID("primexm1-100"));
		report.set(new OrderID("LP-888"));
		report.set(new ExecType(ExecType.TRADE));
		report.set(new OrdStatus(OrdStatus.FILLED));
		report.set(new LastPx(1.0845));

		try (MockedStatic<SpringUtil> spring = mockStatic(SpringUtil.class)) {
			spring.when(() -> SpringUtil.getBean(ILpResultListener.class)).thenReturn(listener);

			initiator.onMessage(report, sessionId);

			verify(listener).onExecutionReport(
				eq(9001L),
				eq("LP-888"),
				eq("primexm1-100"),
				eq(BigDecimal.valueOf(1.0845)),
				eq(2),
				isNull(),
				anyString(),
				eq("primexm1")
			);
			assertFalse(initiator.clOrdToOrderId.containsKey("primexm1-100"));
			assertFalse(initiator.clOrdToVO.containsKey("primexm1-100"));
		}
	}

	@Test
	void orderCancelRejectNotifiesListenerWithStatusFive() {
		ILpResultListener listener = mock(ILpResultListener.class);
		initiator.clOrdToOrderId.put("primexm1-200", 9002L);

		OrderCancelReject reject = new OrderCancelReject();
		reject.set(new ClOrdID("primexm1-X201"));
		reject.set(new OrigClOrdID("primexm1-200"));
		reject.set(new Text("too late to cancel"));

		try (MockedStatic<SpringUtil> spring = mockStatic(SpringUtil.class)) {
			spring.when(() -> SpringUtil.getBean(ILpResultListener.class)).thenReturn(listener);

			initiator.onMessage(reject, sessionId);

			verify(listener).onExecutionReport(
				eq(9002L),
				isNull(),
				eq("primexm1-200"),
				isNull(),
				eq(5),
				eq("too late to cancel"),
				anyString(),
				eq("primexm1")
			);
		}
	}

	@Test
	void toAdminPopulatesCredentialsOnlyForLogonMessages() throws Exception {
		Message logon = new Logon();
		initiator.toAdmin(logon, sessionId);

		assertEquals("fixUser", logon.getString(Username.FIELD));
		assertEquals("fixPass", logon.getString(Password.FIELD));
		assertTrue(logon.getBoolean(ResetSeqNumFlag.FIELD));

		Message heartbeat = new Heartbeat();
		initiator.toAdmin(heartbeat, sessionId);
		assertFalse(heartbeat.isSetField(Username.FIELD));
		assertFalse(heartbeat.isSetField(Password.FIELD));
	}

	private Group mdEntry(int entryType, int quoteEntryId, String price, String size) {
		MarketDataSnapshotFullRefresh.NoMDEntries group = new MarketDataSnapshotFullRefresh.NoMDEntries();
		group.setInt(MDEntryType.FIELD, entryType);
		group.setInt(QuoteEntryID.FIELD, quoteEntryId);
		group.setDecimal(MDEntryPx.FIELD, new BigDecimal(price));
		group.setDecimal(MDEntrySize.FIELD, new BigDecimal(size));
		return group;
	}

	private DepthDataDTO depth(String price, String amount) {
		DepthDataDTO dto = new DepthDataDTO();
		dto.setPrice(new BigDecimal(price));
		dto.setAmount(new BigDecimal(amount));
		return dto;
	}
}
