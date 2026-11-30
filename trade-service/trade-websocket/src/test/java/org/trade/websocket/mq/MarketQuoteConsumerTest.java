package org.trade.websocket.mq;

import com.alibaba.fastjson.JSON;
import org.junit.jupiter.api.Test;
import org.springblade.common.constant.MarketQuoteMq;
import org.springblade.common.dto.*;
import org.springframework.amqp.AmqpRejectAndDontRequeueException;
import org.springframework.amqp.core.*;
import org.trade.websocket.service.IMarketService;
import org.trade.websocket.topicservice.SymbolService;
import org.trade.websocket.topicservice.DepthService;

import java.math.BigDecimal;
import java.util.Date;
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

    private Message message(String type, Object value, long age) {
        return MessageBuilder.withBody(JSON.toJSONBytes(value)).setType(type)
            .setTimestamp(new Date(System.currentTimeMillis() - age)).build();
    }
    private SymbolPriceDTO price() {
        return new SymbolPriceDTO("synthetic-EURUSD", "EURUSD", 1L,
            new PriceDataDTO(123L, new BigDecimal("1.200"), BigDecimal.ZERO,
                new BigDecimal("1.100"), BigDecimal.ZERO));
    }

    @Test
    void forwardsQuoteAndPreservesPublicWebSocketFormat() {
        consumer.receive(message(MarketQuoteMq.PRICE, price(), 0));
        assertNotNull(receiver.price);
        assertNull(receiver.depth);
        assertEquals("123,1.1,0,1.2,0,0,EURUSD,1", SymbolService.zipTopicBody(receiver.price));
    }

    @Test
    void forwardsDepthAndPreservesPublicWebSocketFormat() {
        SymbolDepthDTO depth = new SymbolDepthDTO(123L, "synthetic-EURUSD", "EURUSD", 1L,
            List.of(new DepthDataDTO(new BigDecimal("1.2"), BigDecimal.ONE)),
            List.of(new DepthDataDTO(new BigDecimal("1.1"), BigDecimal.TEN)));
        consumer.receive(message(MarketQuoteMq.DEPTH, depth, 0));
        assertNotNull(receiver.depth);
        assertNull(receiver.price);
        assertEquals("1.2_1,1.1_10,0,EURUSD,1,123", DepthService.zipTopicBody(receiver.depth));
    }

    @Test
    void discardsStaleQuotesInsteadOfReplayingThemAfterRecovery() {
        consumer.receive(message(MarketQuoteMq.PRICE, price(), 6000));
        assertNull(receiver.price);
    }

    @Test
    void rejectsUnknownTypesWithoutRequeue() {
        assertThrows(AmqpRejectAndDontRequeueException.class,
            () -> consumer.receive(message("unknown", price(), 0)));
    }

    @Test
    void rejectsMissingRequiredFieldsWithoutRequeue() {
        assertThrows(AmqpRejectAndDontRequeueException.class,
            () -> consumer.receive(message(MarketQuoteMq.PRICE, new SymbolPriceDTO(), 0)));
        assertNull(receiver.price);
    }

    @Test
    void instancesHaveIndependentEphemeralBroadcastQueues() {
        MarketQuoteRabbitConfiguration configuration = new MarketQuoteRabbitConfiguration();
        AnonymousQueue first = configuration.marketQuoteQueue(), second = configuration.marketQuoteQueue();
        assertNotEquals(first.getName(), second.getName());
        assertTrue(first.isExclusive());
        assertTrue(first.isAutoDelete());
        assertFalse(first.isDurable());
        FanoutExchange exchange = configuration.marketQuoteExchange("test.market.quotes");
        assertEquals("fanout", exchange.getType());
        assertEquals(first.getName(), configuration.marketQuoteBinding(first, exchange).getDestination());
    }
}
