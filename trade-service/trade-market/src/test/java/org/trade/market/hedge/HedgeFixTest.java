package org.trade.market.hedge;

import org.junit.jupiter.api.Test;
import org.springblade.core.tool.utils.SpringUtil;
import org.trade.market.onezero.market.StreamInitiator;
import org.trade.market.service.ILpResultListener;
import org.trade.market.vo.HedgeOrderVO;
import quickfix.Message;
import quickfix.Session;
import quickfix.SessionID;
import quickfix.field.*;
import quickfix.fix44.ExecutionReport;
import quickfix.fix44.NewOrderSingle;
import quickfix.fix44.OrderCancelRequest;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class HedgeFixTest {
    @Test void pricedOneZeroOrderUsesIocAndBaseUnits() throws Exception {
        var fix = new SessionID("FIX.4.4", "TEST", "LP");
        var adapter = new StreamInitiator("oz-test", "", "", "TEST", "LP");
        var vo = new HedgeOrderVO();
        vo.setOrderId(11L);
        vo.setSymbol("EURUSD");
        vo.setBuySell("BUY");
        vo.setQty(new BigDecimal("0.01"));
        vo.setContractSize(100000);
        vo.setPrice(new BigDecimal("1.12345"));
        var sent = new AtomicReference<NewOrderSingle>();
        try (var session = mockStatic(Session.class)) {
            adapter.onLogon(fix);
            session.when(() -> Session.sendToTarget(any(Message.class), eq(fix))).thenAnswer(i -> {
                sent.set(i.getArgument(0));
                return true;
            });
            assertNotNull(adapter.sendOrder(vo));
            assertEquals("1000", sent.get().getString(OrderQty.FIELD));
            assertEquals(OrdType.LIMIT, sent.get().getChar(OrdType.FIELD));
            assertEquals(TimeInForce.IMMEDIATE_OR_CANCEL, sent.get().getChar(TimeInForce.FIELD));
            session.when(() -> Session.sendToTarget(any(Message.class), eq(fix))).thenReturn(false);
            vo.setOrderId(12L);
            assertNull(adapter.sendOrder(vo));
            assertFalse(adapter.cancelOrder(12L, null));
        }
    }

    @Test void oneZeroOrderIdOnlyCancelRejectsAmbiguousLegs() throws Exception {
        var fix = new SessionID("FIX.4.4", "TEST", "LP");
        var adapter = new StreamInitiator("oz-test", "", "", "TEST", "LP");
        var sent = new ArrayList<Message>();
        adapter.onLogon(fix);
        try (var session = mockStatic(Session.class)) {
            session.when(() -> Session.sendToTarget(any(Message.class), eq(fix))).thenAnswer(i -> {
                sent.add(i.getArgument(0));
                return true;
            });

            assertNotNull(adapter.sendOrder(order(44L, 101L)));
            assertNotNull(adapter.sendOrder(order(44L, 102L)));
            assertFalse(adapter.cancelOrder(44L, null));
            assertEquals(2, sent.size());

            assertTrue(adapter.cancelOrder(44L, "VH101"));
            assertEquals("VH101", sent.get(2).getString(OrigClOrdID.FIELD));
            assertInstanceOf(OrderCancelRequest.class, sent.get(2));
        }
    }

    @Test void primeXmOrderIdOnlyCancelRejectsAmbiguousLegs() throws Exception {
        var fix = new SessionID("FIX.4.4", "TEST", "LP");
        var adapter = new org.trade.market.primexm.market.StreamInitiator("pxm-test", "", "", "TEST", "LP");
        var sent = new ArrayList<Message>();
        adapter.onLogon(fix);
        try (var session = mockStatic(Session.class)) {
            session.when(() -> Session.sendToTarget(any(Message.class), eq(fix))).thenAnswer(i -> {
                sent.add(i.getArgument(0));
                return true;
            });

            assertNotNull(adapter.sendOrder(order(44L, 101L)));
            assertNotNull(adapter.sendOrder(order(44L, 102L)));
            assertFalse(adapter.cancelOrder(44L, null));
            assertEquals(2, sent.size());

            assertTrue(adapter.cancelOrder(44L, "VH102"));
            assertEquals("VH102", sent.get(2).getString(OrigClOrdID.FIELD));
            assertInstanceOf(OrderCancelRequest.class, sent.get(2));
        }
    }

    @Test void orderIdOnlyCancelKeepsSingleLegFallbackForBothAdapters() throws Exception {
        var fix = new SessionID("FIX.4.4", "TEST", "LP");
        var oneZero = new StreamInitiator("oz-test", "", "", "TEST", "LP");
        var primeXm = new org.trade.market.primexm.market.StreamInitiator("pxm-test", "", "", "TEST", "LP");
        oneZero.onLogon(fix);
        primeXm.onLogon(fix);
        try (var session = mockStatic(Session.class)) {
            session.when(() -> Session.sendToTarget(any(Message.class), eq(fix))).thenReturn(true);

            assertNotNull(oneZero.sendOrder(order(51L, 201L)));
            assertTrue(oneZero.cancelOrder(51L, null));
            assertNotNull(primeXm.sendOrder(order(52L, 202L)));
            assertTrue(primeXm.cancelOrder(52L, null));
        }
    }

    @Test void oneZeroFailedLegCleanupPreservesOtherActiveLeg() throws Exception {
        var fix = new SessionID("FIX.4.4", "TEST", "LP");
        var adapter = new StreamInitiator("oz-test", "", "", "TEST", "LP");
        adapter.onLogon(fix);
        try (var session = mockStatic(Session.class)) {
            session.when(() -> Session.sendToTarget(any(Message.class), eq(fix))).thenReturn(true, false, true);

            assertNotNull(adapter.sendOrder(order(61L, 301L)));
            assertNull(adapter.sendOrder(order(61L, 302L)));
            assertTrue(adapter.cancelOrder(61L, null));
        }
    }

    @Test void primeXmFailedLegCleanupPreservesOtherActiveLeg() throws Exception {
        var fix = new SessionID("FIX.4.4", "TEST", "LP");
        var adapter = new org.trade.market.primexm.market.StreamInitiator("pxm-test", "", "", "TEST", "LP");
        adapter.onLogon(fix);
        try (var session = mockStatic(Session.class)) {
            session.when(() -> Session.sendToTarget(any(Message.class), eq(fix))).thenReturn(true, false, true);

            assertNotNull(adapter.sendOrder(order(61L, 301L)));
            assertNull(adapter.sendOrder(order(61L, 302L)));
            assertTrue(adapter.cancelOrder(61L, null));
        }
    }

    @Test void partialTradeKeepsOriginalCorrelationWithoutResubmitting() throws Exception {
        var fix = new SessionID("FIX.4.4", "TEST", "LP");
        var oz = new StreamInitiator("oz-test", "", "", "TEST", "LP");
        var pxm = new org.trade.market.primexm.market.StreamInitiator("pxm-test", "", "", "TEST", "LP");
        oz.clOrdToOrderId.put("client-1", 11L);
        pxm.clOrdToOrderId.put("client-1", 11L);
        var msg = new ExecutionReport();
        msg.set(new ClOrdID("client-1"));
        msg.set(new ExecType(ExecType.TRADE));
        msg.set(new OrdStatus(OrdStatus.PARTIALLY_FILLED));
        msg.set(new CumQty(5));
        var listener = mock(ILpResultListener.class);
        try (var beans = mockStatic(SpringUtil.class); var session = mockStatic(Session.class)) {
            beans.when(() -> SpringUtil.getBean(ILpResultListener.class)).thenReturn(listener);
            oz.onMessage(msg, fix);
            pxm.onMessage(msg, fix);
            assertEquals(11L, oz.clOrdToOrderId.get("client-1"));
            assertEquals(11L, pxm.clOrdToOrderId.get("client-1"));
            verify(listener, times(2)).onExecutionReport(eq(11L), isNull(), eq("client-1"), isNull(), eq(4), isNull(), anyString(), anyString());
            msg.set(new OrigClOrdID("client-1"));
            msg.set(new ClOrdID("cancel-1"));
            msg.set(new ExecType(ExecType.CANCELED));
            msg.set(new OrdStatus(OrdStatus.CANCELED));
            oz.onMessage(msg, fix);
            pxm.onMessage(msg, fix);
            assertFalse(oz.clOrdToOrderId.containsKey("client-1"));
            assertFalse(pxm.clOrdToOrderId.containsKey("client-1"));
            verify(listener, times(2)).onExecutionReport(eq(11L), isNull(), eq("client-1"), isNull(), eq(8), isNull(), anyString(), anyString());
            session.verifyNoInteractions();
        }
    }

    private HedgeOrderVO order(long orderId, long legId) {
        var vo = new HedgeOrderVO();
        vo.setOrderId(orderId);
        vo.setLegId(legId);
        vo.setSymbol("EURUSD");
        vo.setBuySell("BUY");
        vo.setQty(new BigDecimal("0.01"));
        vo.setContractSize(100000);
        vo.setPrice(new BigDecimal("1.12345"));
        return vo;
    }
}
