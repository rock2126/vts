package org.trade.websocket.mq;

import com.alibaba.fastjson.JSON;
import org.junit.jupiter.api.Test;
import org.springblade.core.plugin.mqtt.vo.TopicHeader;
import org.springblade.common.dto.*;
import org.trade.websocket.service.IMarketService;
import org.trade.websocket.topicservice.SymbolService;
import org.trade.websocket.topicservice.DepthService;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class MarketQuoteConsumerTest {
    static class Receiver implements IMarketService {
        SymbolPriceDTO price; SymbolDepthDTO depth;
        public void sendPriceWs(SymbolPriceDTO price) { this.price = price; }
        public void sendDepthWs(SymbolDepthDTO depth) { this.depth = depth; }
    }
    private final Receiver receiver = new Receiver();
    private final MarketQuoteConsumer consumer = new MarketQuoteConsumer(receiver);

    private TopicHeader header(long age) {
        return new TopicHeader(Long.toString(System.currentTimeMillis() - age), "000000", null, null);
    }

    private SymbolPriceDTO price() {
        return new SymbolPriceDTO("synthetic-EURUSD", "EURUSD", 1L,
            new PriceDataDTO(123L, new BigDecimal("1.200"), BigDecimal.ZERO,
                new BigDecimal("1.100"), BigDecimal.ZERO));
    }

    @Test
    void forwardsQuoteAndPreservesPublicWebSocketFormat() {
        assertTrue(consumer.priceConsumer().handle(null, "dev@@message_topic_symbol", header(0), JSON.toJSON(price())));
        assertNotNull(receiver.price);
        assertNull(receiver.depth);
        assertEquals("123,1.1,0,1.2,0,0,EURUSD,1", SymbolService.zipTopicBody(receiver.price));
    }

    @Test
    void forwardsDepthAndPreservesPublicWebSocketFormat() {
        SymbolDepthDTO depth = new SymbolDepthDTO(123L, "synthetic-EURUSD", "EURUSD", 1L,
            List.of(new DepthDataDTO(new BigDecimal("1.2"), BigDecimal.ONE)),
            List.of(new DepthDataDTO(new BigDecimal("1.1"), BigDecimal.TEN)));
        assertTrue(consumer.depthConsumer().handle(null, "dev@@message_topic_depth", header(0), JSON.toJSON(depth)));
        assertNotNull(receiver.depth);
        assertNull(receiver.price);
        assertEquals("1.2_1,1.1_10,0,EURUSD,1,123", DepthService.zipTopicBody(receiver.depth));
    }

    @Test
    void discardsStaleQuotesInsteadOfReplayingThemAfterRecovery() {
        assertFalse(consumer.priceConsumer().handle(null, "dev@@message_topic_symbol", header(6000), JSON.toJSON(price())));
        assertNull(receiver.price);
    }

    @Test
    void discardsMissingQuoteFields() {
        assertFalse(consumer.priceConsumer().handle(null, "dev@@message_topic_symbol", header(0),
            JSON.toJSON(new SymbolPriceDTO())));
        assertNull(receiver.price);
    }
}
