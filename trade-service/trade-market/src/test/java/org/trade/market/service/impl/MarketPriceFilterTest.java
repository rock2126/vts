package org.trade.market.service.impl;

import org.junit.jupiter.api.Test;
import org.trade.market.conf.StaticCacheInfo;
import org.trade.market.enums.PriceDiscardReasonEnum;

import java.lang.reflect.Method;
import java.math.BigDecimal;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class MarketPriceFilterTest {
    private final MarketServiceImpl service = new MarketServiceImpl();
    private PriceDiscardReasonEnum filter(String symbol, String bid, String config) throws Exception {
        Method method = MarketServiceImpl.class.getDeclaredMethod("priceFilter", String.class, String.class, long.class,
            BigDecimal.class, BigDecimal.class, String.class, BigDecimal.class);
        method.setAccessible(true);
        BigDecimal price = new BigDecimal(bid);
        return (PriceDiscardReasonEnum) method.invoke(service, symbol, "synthetic-source", 1L,
            price.add(new BigDecimal("0.2")), price, config, new BigDecimal("0.001"));
    }

    private PriceDiscardReasonEnum quote(String symbol, String source, long ts, String bid, String config) throws Exception {
        Method method = MarketServiceImpl.class.getDeclaredMethod("priceFilter", String.class, String.class, long.class,
            BigDecimal.class, BigDecimal.class, String.class, BigDecimal.class);
        method.setAccessible(true);
        BigDecimal price = new BigDecimal(bid);
        return (PriceDiscardReasonEnum) method.invoke(service, symbol, source, ts,
            price.add(new BigDecimal("0.2")), price, config, new BigDecimal("0.001"));
    }

    @Test void confirmedRecoveryBypassesOrdinaryFilterAndUpdatesTheAcceptedBaseline() throws Exception {
        String symbol = "synthetic-" + UUID.randomUUID();
        String config = "{\"discard\":1000,\"ordinary\":200,\"filterNum\":3,\"discardRecovery\":{\"enabled\":true,\"maxSpreadPoints\":500}}";
        try {
            assertEquals(PriceDiscardReasonEnum.NORMAL, quote(symbol,"source-a",0,"100",config));
            for(int i=0;i<4;i++) assertEquals(PriceDiscardReasonEnum.DISCARD,quote(symbol,"source-a",1000+i*500,"102",config));
            assertEquals(PriceDiscardReasonEnum.NORMAL,quote(symbol,"source-a",3000,"102.1",config));
            assertEquals(new BigDecimal("102.1"),StaticCacheInfo.filterLastSymbolBidMap.get(symbol));
            assertEquals(PriceDiscardReasonEnum.NORMAL,quote(symbol,"source-a",3500,"102.12",config));
        } finally {StaticCacheInfo.filterLastSymbolBidMap.remove(symbol);StaticCacheInfo.filterSymbolBidNumMap.remove(symbol);}
    }

    @Test void ordinaryQuotesInterruptRecoveryAndOptOutKeepsStrictDiscardBehavior() throws Exception {
        String symbol = "synthetic-" + UUID.randomUUID();
        String enabled = "{\"discard\":1000,\"discardRecovery\":{\"enabled\":true,\"maxSpreadPoints\":500}}";
        try {
            assertEquals(PriceDiscardReasonEnum.NORMAL,quote(symbol,"source-a",0,"100",enabled));
            for(int i=0;i<4;i++) assertEquals(PriceDiscardReasonEnum.DISCARD,quote(symbol,"source-a",1000+i*500,"102",enabled));
            assertEquals(PriceDiscardReasonEnum.NORMAL,quote(symbol,"source-a",2800,"100",enabled));
            assertEquals(PriceDiscardReasonEnum.DISCARD,quote(symbol,"source-a",3000,"102",enabled));
            for(int i=0;i<10;i++) assertEquals(PriceDiscardReasonEnum.DISCARD,quote(symbol,"source-a",3500+i*500,"102","{\"discard\":1000}"));
        } finally {StaticCacheInfo.filterLastSymbolBidMap.remove(symbol);StaticCacheInfo.filterSymbolBidNumMap.remove(symbol);}
    }

    @Test void malformedRecoverySettingsCannotBypassDiscard() throws Exception {
        String symbol = "synthetic-" + UUID.randomUUID();
        try {
            quote(symbol,"source-a",0,"100","{\"discard\":1000}");
            assertEquals(PriceDiscardReasonEnum.DISCARD,quote(symbol,"source-a",1000,"102",
                "{\"discard\":1000,\"discardRecovery\":{\"enabled\":true,\"maxSpreadPoints\":\"bad\"}}"));
            assertEquals(new BigDecimal("100"),StaticCacheInfo.filterLastSymbolBidMap.get(symbol));
        } finally {StaticCacheInfo.filterLastSymbolBidMap.remove(symbol);StaticCacheInfo.filterSymbolBidNumMap.remove(symbol);}
    }

    @Test void zeroDiscardAllowsSuccessiveQuotesInsteadOfFreezingFirstSnapshot() throws Exception {
        String symbol = "synthetic-" + UUID.randomUUID();
        try {
            String config = "{\"ordinary\":0,\"filter\":\"5\",\"discard\":0,\"min\":\"0\",\"max\":\"0\"}";
            assertEquals(PriceDiscardReasonEnum.NORMAL, filter(symbol, "100", config));
            assertEquals(PriceDiscardReasonEnum.NORMAL, filter(symbol, "101", config));
            assertEquals(PriceDiscardReasonEnum.NORMAL, filter(symbol, "99", config));
            assertEquals(new BigDecimal("99"), StaticCacheInfo.filterLastSymbolBidMap.get(symbol));
        } finally {
            StaticCacheInfo.filterLastSymbolBidMap.remove(symbol);
            StaticCacheInfo.filterSymbolBidNumMap.remove(symbol);
        }
    }

    @Test void positiveDiscardStillRejectsLargeMovesAndRetainsAcceptedBaseline() throws Exception {
        String symbol = "synthetic-" + UUID.randomUUID();
        try {
            String config = "{\"discard\":10}";
            assertEquals(PriceDiscardReasonEnum.NORMAL, filter(symbol, "100", config));
            assertEquals(PriceDiscardReasonEnum.NORMAL, filter(symbol, "100.01", config));
            assertEquals(PriceDiscardReasonEnum.DISCARD, filter(symbol, "100.1", config));
            assertEquals(new BigDecimal("100.01"), StaticCacheInfo.filterLastSymbolBidMap.get(symbol));
            assertEquals(PriceDiscardReasonEnum.NORMAL, filter(symbol, "100.011", config));
        } finally {
            StaticCacheInfo.filterLastSymbolBidMap.remove(symbol);
            StaticCacheInfo.filterSymbolBidNumMap.remove(symbol);
        }
    }
}
