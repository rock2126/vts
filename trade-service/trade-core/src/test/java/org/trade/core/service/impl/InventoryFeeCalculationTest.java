package org.trade.core.service.impl;

import org.junit.jupiter.api.Test;
import org.trade.core.entity.*;
import org.trade.core.enums.TradeDirection;
import org.trade.core.serviceUtils.impl.ExchangeSettlementServiceImpl;
import java.math.BigDecimal;
import java.time.LocalDate;
import static org.junit.jupiter.api.Assertions.*;

class InventoryFeeCalculationTest {
    private org.mockito.MockedStatic<org.springblade.common.utils.I18nUtil> i18n;
    @org.junit.jupiter.api.BeforeEach void setupI18n() {
        i18n = org.mockito.Mockito.mockStatic(org.springblade.common.utils.I18nUtil.class, invocation -> "test");
    }
    @org.junit.jupiter.api.AfterEach void closeI18n() { i18n.close(); }
    @Test void percentOpenPriceUsesHoldingVolumeRateAndWeekdayMultiplier() {
        BagOrderServiceImpl service=new BagOrderServiceImpl();
        BagOrderEntity bag=new BagOrderEntity(); bag.setOrderVolume(new BigDecimal("0.01")); bag.setStartPrice(new BigDecimal("1.4")); bag.setBuySell(TradeDirection.BUY);
        SymbolConfEntity conf=new SymbolConfEntity(); conf.setContractSize(100000);
        conf.setHoldingCostConf("{\"type\":\"percentageOpenPrice\",\"buyBag\":-1.3,\"sellBag\":-1.8,\"days\":365,\"multiplier\":{\"WEDNESDAY\":3}}");
        BigDecimal nativeFee=service.calculateInventoryFees(bag,conf,LocalDate.of(2026,12,2));
        assertEquals(0,new BigDecimal("-0.14958903").compareTo(nativeFee));
    }
    @Test void signedInventoryFeesConvertBothQuoteDirectionsToUsd() {
        ExchangeSettlementServiceImpl exchange=new ExchangeSettlementServiceImpl();
        assertEquals(0,new BigDecimal("-1").compareTo(exchange.exchangeSettlementUsd("CAD",new BigDecimal("-1.4"),"USD","USDCAD,1.4")));
        assertEquals(0,new BigDecimal("1.3").compareTo(exchange.exchangeSettlementUsd("GBP",BigDecimal.ONE,"USD","GBPUSD,1.3")));
    }
}
