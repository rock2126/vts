package org.trade.market.service.impl;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springblade.common.dto.*;
import org.springblade.core.redis.cache.BladeRedis;
import org.trade.market.conf.StaticCacheInfo;
import org.trade.market.enums.PriceDiscardReasonEnum;
import org.trade.market.job.BatchSavePriceCron;
import org.trade.market.mq.MarketQuotePublisher;
import org.trade.market.util.QuoteDiscardRecovery;

import java.lang.reflect.Method;
import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class MarketRecoveredQuotePublishTest {
    @Test void stablePreviouslyDiscardedPriceIsCachedAndPublishedImmediatelyAfterRecovery() throws Exception {
        String symbol = "S" + UUID.randomUUID().toString().replace("-", "");
        String source = "synthetic-mt5", key = source + "-" + symbol;
        String config = "{\"discard\":1000,\"discardRecovery\":{\"enabled\":true,\"maxSpreadPoints\":500}}";
        MarketServiceImpl service = new MarketServiceImpl();
        BladeRedis redis = mock(BladeRedis.class, RETURNS_DEEP_STUBS);
        MarketQuotePublisher publisher = mock(MarketQuotePublisher.class);
        field(service, "bladeRedis").set(service, redis);
        field(service, "marketQuotePublisher").set(service, publisher);
        StaticCacheInfo.quoteSourcePriorityMap.put(source, 1);
        StaticCacheInfo.subscribeSymbolMap.put(key, List.of(symbol));
        StaticCacheInfo.priceTimeOnOffMap.put(symbol, true);
        StaticCacheInfo.tradeSymbolConfMap.put(symbol,
            "{\"symbolDecimal\":0.001,\"accountGroupIds\":[1],\"quotationConf\":" + config + "}");
        StaticCacheInfo.tradeAccountGroupConfMap.put(symbol + "-1",
            "{\"spreadConf\":{\"type\":\"float\",\"float\":{\"buy\":0,\"sell\":0}}}");
        try {
            service.sendPriceBook(book(key, symbol, "100"));
            String previous = StaticCacheInfo.latestQuoteSourcePriceMap.get(key);
            assertNotNull(previous);
            service.sendPriceBook(book(key, symbol, "102"));
            assertEquals(previous, StaticCacheInfo.latestQuoteSourcePriceMap.get(key));

            // 使用明确的接收时间准备4条连续报价，第5条走完整缓存和消息发布链路。
            ((QuoteDiscardRecovery) field(service, "discardRecovery").get(service)).reset(symbol);
            Method filter = MarketServiceImpl.class.getDeclaredMethod("priceFilter", String.class, String.class,
                long.class, BigDecimal.class, BigDecimal.class, String.class, BigDecimal.class);
            filter.setAccessible(true);
            long start = System.currentTimeMillis() - 2500;
            for (int i = 0; i < 4; i++) assertEquals(PriceDiscardReasonEnum.DISCARD,
                filter.invoke(service, symbol, source, start + i * 500,
                    new BigDecimal("102.2"), new BigDecimal("102"), config, new BigDecimal("0.001")));
            service.sendPriceBook(book(key, symbol, "102"));

            ArgumentCaptor<SymbolPriceDTO> price = ArgumentCaptor.forClass(SymbolPriceDTO.class);
            verify(publisher, times(2)).price(price.capture());
            assertEquals(new BigDecimal("102"), price.getValue().getPriceData().getBuy());
            assertNotEquals(previous, StaticCacheInfo.latestQuoteSourcePriceMap.get(key));
            assertEquals(new BigDecimal("102"), StaticCacheInfo.filterLastSymbolBidMap.get(symbol));
        } finally {
            StaticCacheInfo.quoteSourcePriorityMap.remove(source);
            StaticCacheInfo.subscribeSymbolMap.remove(key);
            StaticCacheInfo.priceTimeOnOffMap.remove(symbol);
            StaticCacheInfo.tradeSymbolConfMap.remove(symbol);
            StaticCacheInfo.tradeAccountGroupConfMap.remove(symbol + "-1");
            StaticCacheInfo.latestQuoteSourcePriceMap.remove(key);
            StaticCacheInfo.lastSymbolTimeMap.remove(symbol);
            StaticCacheInfo.lastSymbolSaveMap.remove(symbol);
            StaticCacheInfo.symbolQuoteSourcePriorityMap.remove(symbol);
            StaticCacheInfo.filterLastSymbolBidMap.remove(symbol);
            StaticCacheInfo.filterSymbolBidNumMap.remove(symbol);
            BatchSavePriceCron.savePriceMap.keySet().removeIf(k -> k.startsWith(symbol + "-"));
        }
    }

    private java.lang.reflect.Field field(Object target, String name) throws Exception {
        var field = target.getClass().getDeclaredField(name);
        field.setAccessible(true);
        return field;
    }

    private SymbolDepthDTO book(String source, String symbol, String bid) {
        BigDecimal price = new BigDecimal(bid);
        return new SymbolDepthDTO(1L, source, symbol, null,
            List.of(new DepthDataDTO(price.add(new BigDecimal("0.2")), BigDecimal.ONE)),
            List.of(new DepthDataDTO(price, BigDecimal.ONE)));
    }
}
