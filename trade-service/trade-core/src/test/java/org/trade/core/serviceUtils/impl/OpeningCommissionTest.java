package org.trade.core.serviceUtils.impl;

import com.alibaba.fastjson.JSON;
import org.junit.jupiter.api.Test;
import org.trade.core.dto.BagOrderCreateDTO;
import org.trade.core.entity.*;
import org.trade.core.enums.*;
import java.math.BigDecimal;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class OpeningCommissionTest {
    static final String FEE = "{\"type\":\"trade_hand\",\"chargeTiming\":\"OPEN\",\"trade_hand\":[{\"from\":0,\"to\":999999,\"compute_mode\":\"currency\",\"market_fee\":30,\"limit_fee\":30,\"min_value\":0,\"max_value\":999999999}]}";
    static String conf() {
        SymbolConfEntity conf = new SymbolConfEntity();
        conf.setTransactionFeeConf(FEE); conf.setProfitCurrency("USD"); conf.setContractSize(100000);
        return JSON.toJSONString(conf);
    }
    static BigDecimal n(String s) { return new BigDecimal(s); }
    static void equal(String expected, BigDecimal actual) { assertEquals(0, n(expected).compareTo(actual)); }

    private org.mockito.MockedStatic<org.springblade.common.utils.I18nUtil> i18n;
    @org.junit.jupiter.api.BeforeEach void setupI18n() {
        i18n = org.mockito.Mockito.mockStatic(org.springblade.common.utils.I18nUtil.class, invocation -> "test");
    }
    @org.junit.jupiter.api.AfterEach void closeI18n() { i18n.close(); }
    @Test void rawAccountRateAndExplicitFreePolicyUseExistingCloseSettlement() {
        TradeServiceImpl service = new TradeServiceImpl();
        // Build through the fee JSON to avoid relying on escaped JSON representation.
        SymbolConfEntity rawConf = JSON.parseObject(conf(), SymbolConfEntity.class);
        rawConf.setTransactionFeeConf(FEE.replace("OPEN", "CLOSE").replace(":30", ":3.50"));
        equal("-0.035", service.handlingFees(JSON.toJSONString(rawConf), OrderType.MARKET_ORDER, n("0.01"), n("1000")));
        assertFalse(TradeServiceImpl.chargeOnOpen(JSON.toJSONString(rawConf)));
        rawConf.setTransactionFeeConf(FEE.replace("OPEN", "CLOSE").replace(":30", ":0"));
        equal("0", service.handlingFees(JSON.toJSONString(rawConf), OrderType.MARKET_ORDER, n("0.01"), n("1000")));
    }
    @Test void chargesThirtyUsdPerLotWithoutMinimumRoundingUp() {
        TradeServiceImpl service = new TradeServiceImpl();
        equal("-0.30", service.handlingFees(conf(), OrderType.MARKET_ORDER, n("0.01"), n("1000")));
        equal("-0.60", service.handlingFees(conf(), OrderType.MARKET_ORDER, n("0.02"), n("2000")));
        equal("-30", service.handlingFees(conf(), OrderType.LIMIT_BUY_ORDER, n("1"), n("100000")));
    }
    @Test void openingRecordIsDebitedImmediatelyWhileLegacyRemainsDeferred() {
        TradeRecordsEntity record = new TradeRecordsEntity();
        record.setInOut(TradeType.IN); record.setHandlingFees(n("-0.3")); record.setRemark(conf());
        equal("-0.3", TradeServiceImpl.settlementHandlingFees(record));
        record.setRemark(conf().replace("OPEN", "CLOSE")); record.setHandlingFees(n("-0.3"));
        equal("0", TradeServiceImpl.settlementHandlingFees(record));
    }
    @Test void nettingAdditionAndPartialThenFullCloseNeverChargeOpeningFeeAgain() {
        TradeServiceImpl service = new TradeServiceImpl();
        BagOrderEntity bag = new BagOrderEntity();
        bag.setOrderVolume(n("0.01")); bag.setStartPrice(n("1.4")); bag.setTradeAmount(n("1400"));
        bag.setHandlingFees(n("-0.3")); bag.setPaidHandlingFees(n("-0.3")); bag.setInterestFees(n("0"));
        bag.setBuySell(TradeDirection.BUY); bag.setStatus(BagOrderStatus.BAG);
        BagOrderCreateDTO dto = new BagOrderCreateDTO(); dto.setMarginType(MarginType.CROSS_MARGIN); dto.setConf(conf());
        TradeRecordsEntity add = record(TradeType.IN, "0.01", "-0.3");
        service.updateBagOrder(bag, List.of(add), dto);
        equal("-0.6",bag.getPaidHandlingFees()); equal("0.02",bag.getOrderVolume());
        TradeRecordsEntity partial = record(TradeType.OUT,"0.01","0");
        service.updateBagOrder(bag,List.of(partial),dto);
        equal("0",partial.getHandlingFees()); equal("-0.3",bag.getHandlingFees()); equal("-0.3",bag.getPaidHandlingFees());
        TradeRecordsEntity close = record(TradeType.OUT,"0.01","0");
        service.updateBagOrder(bag,List.of(close),dto);
        equal("0",close.getHandlingFees()); equal("0",bag.getPaidHandlingFees());
        assertEquals(BagOrderStatus.FINISH,bag.getStatus());
    }
    @Test void deferredCommissionAccruesOnOpenAndSettlesProportionallyAtClose() {
        TradeServiceImpl service = new TradeServiceImpl();
        String deferredConf = conf().replace("OPEN", "CLOSE");
        TradeRecordsEntity opening = record(TradeType.IN, "0.02", "-0.6"); opening.setRemark(deferredConf);
        BagOrderCreateDTO dto = new BagOrderCreateDTO(); dto.setMarginType(MarginType.CROSS_MARGIN); dto.setConf(deferredConf);
        BagOrderEntity bag = new BagOrderEntity(); bag.setOrderVolume(BigDecimal.ZERO); bag.setStartPrice(n("1.4"));
        bag.setTradeAmount(BigDecimal.ZERO); bag.setHandlingFees(BigDecimal.ZERO); bag.setInterestFees(BigDecimal.ZERO); bag.setStatus(BagOrderStatus.BAG);
        service.updateBagOrder(bag, List.of(opening), dto);
        equal("-0.6", bag.getHandlingFees()); assertNull(bag.getPaidHandlingFees());
        equal("0", TradeServiceImpl.settlementHandlingFees(opening));
        TradeRecordsEntity first = record(TradeType.OUT,"0.01","0");
        service.updateBagOrder(bag,List.of(first),dto);
        equal("-0.3",first.getHandlingFees()); equal("-0.3",bag.getHandlingFees());
        TradeRecordsEntity last = record(TradeType.OUT,"0.01","0");
        service.updateBagOrder(bag,List.of(last),dto);
        equal("-0.3",last.getHandlingFees()); assertEquals(BagOrderStatus.FINISH,bag.getStatus());
    }
    @Test void mixedLegacyAndPaidFeesOnlyDebitUnpaidPortion() {
        BagOrderEntity bag = new BagOrderEntity(); bag.setOrderVolume(n("0.03")); bag.setPaidHandlingFees(n("-0.3"));
        equal("-0.1",TradeServiceImpl.releasePaidFees(bag,n("0.01")));
        bag.setOrderVolume(n("0.02"));
        equal("-0.2",TradeServiceImpl.releasePaidFees(bag,n("0.02")));
        equal("0",bag.getPaidHandlingFees());
    }
    @Test void openingFeeActuallyDebitsBalanceAndCreatesMoneyRecord() throws Exception {
        TradeServiceImpl service = new TradeServiceImpl();
        org.trade.core.serviceUtils.IMarginService margin = org.mockito.Mockito.mock(org.trade.core.serviceUtils.IMarginService.class);
        org.mockito.Mockito.when(margin.accountCrossMargin(org.mockito.ArgumentMatchers.anyLong(), org.mockito.ArgumentMatchers.anyList(), org.mockito.ArgumentMatchers.isNull())).thenReturn(BigDecimal.ZERO);
        var field=TradeServiceImpl.class.getDeclaredField("marginService"); field.setAccessible(true); field.set(service,margin);
        org.trade.core.serviceUtils.ITradeService persistence=org.mockito.Mockito.mock(org.trade.core.serviceUtils.ITradeService.class);
        try (var spring=org.mockito.Mockito.mockStatic(org.springblade.core.tool.utils.SpringUtil.class)) {
            spring.when(()->org.springblade.core.tool.utils.SpringUtil.getBean(org.trade.core.serviceUtils.ITradeService.class)).thenReturn(persistence);
            AccountEntity account=new AccountEntity(); account.setId(1L); account.setClientId(2L); account.setMoney(n("100")); account.setMargin(BigDecimal.ZERO); account.setIsolatedMargin(BigDecimal.ZERO);
            AccountGroupEntity group=new AccountGroupEntity();
            BagOrderEntity bag=new BagOrderEntity(); bag.setId(1L); bag.setTradeAccountId(1L); bag.setStatus(BagOrderStatus.BAG); bag.setMarginType(MarginType.CROSS_MARGIN); bag.setOrderVolume(n("0.01")); bag.setStartPrice(n("1.4")); bag.setConf(conf());
            OrdersEntity order=new OrdersEntity(); order.setId(3L); order.setOrderVolume(n("0.01"));
            TradeRecordsEntity opening=record(TradeType.IN,"0.01","-0.3");
            service.saveTradeData(order,bag,List.of(opening),null,account,group);
            equal("99.7",account.getMoney()); equal("-0.3",opening.getHandlingFees());
            org.mockito.ArgumentCaptor<List> money=org.mockito.ArgumentCaptor.forClass(List.class);
            org.mockito.Mockito.verify(persistence).saveTradeDataTr(org.mockito.ArgumentMatchers.same(order),org.mockito.ArgumentMatchers.same(bag),org.mockito.ArgumentMatchers.anyList(),org.mockito.ArgumentMatchers.same(account),money.capture());
            assertEquals(1,money.getValue().size());
            equal("-0.3",((MoneyRecordsEntity)money.getValue().get(0)).getMoney());
        }
    }
    static TradeRecordsEntity record(TradeType type,String volume,String fee) {
        TradeRecordsEntity r = new TradeRecordsEntity(); r.setInOut(type); r.setTradingVolume(n(volume));
        r.setHandlingFees(n(fee)); r.setInterestFees(n("0")); r.setStartPrice(n("1.4")); r.setTradePrice(n("1.4"));
        r.setTradeAmount(n("1400")); r.setBuySell(type==TradeType.IN ? TradeDirection.BUY : TradeDirection.SELL);
        r.setRemark(conf()); return r;
    }
}
