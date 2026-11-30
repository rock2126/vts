package org.trade.market.mq;

import com.alibaba.fastjson.JSON;
import org.junit.jupiter.api.Test;
import org.springblade.common.constant.MarketQuoteMq;
import org.springblade.common.dto.*;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.MessageDeliveryMode;
import org.springframework.amqp.core.MessageProperties;
import org.springframework.amqp.rabbit.core.RabbitTemplate;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class MarketQuotePublisherTest {
    static class Capture extends RabbitTemplate {
        String exchange, routingKey;
        Message message;
        @Override public void send(String exchange, String routingKey, Message message) {
            this.exchange = exchange; this.routingKey = routingKey; this.message = message;
        }
    }

    @Test
    void preservesQuotePrecisionAndAccountGroupAcrossRabbitWire() {
        Capture capture = new Capture();
        BigDecimal bid = new BigDecimal("1.123456789123456789");
        SymbolPriceDTO price = new SymbolPriceDTO("synthetic-EURUSD", "EURUSD", 9007199254740993L,
            new PriceDataDTO(123456789L, bid.add(BigDecimal.ONE), BigDecimal.ZERO, bid, BigDecimal.ZERO));

        new MarketQuotePublisher(capture, "test.market.quotes").price(price);

        SymbolPriceDTO decoded = JSON.parseObject(capture.message.getBody(), SymbolPriceDTO.class);
        assertEquals(price.getAccountGroupId(), decoded.getAccountGroupId());
        assertEquals(bid, decoded.getPriceData().getBuy());
        assertEquals(price.getPriceData().getId(), decoded.getPriceData().getId());
        assertEquals("test.market.quotes", capture.exchange);
        assertEquals("", capture.routingKey);
        assertEquals(MarketQuoteMq.PRICE, capture.message.getMessageProperties().getType());
        assertEquals(MessageProperties.CONTENT_TYPE_JSON, capture.message.getMessageProperties().getContentType());
        assertEquals(MessageDeliveryMode.NON_PERSISTENT, capture.message.getMessageProperties().getDeliveryMode());
        assertEquals("5000", capture.message.getMessageProperties().getExpiration());
        assertNotNull(capture.message.getMessageProperties().getTimestamp());
    }

    @Test
    void publishesDepthWithoutChangingThePriceBook() {
        Capture capture = new Capture();
        SymbolDepthDTO depth = new SymbolDepthDTO(123L, "synthetic-EURUSD", "EURUSD", 1L,
            List.of(new DepthDataDTO(new BigDecimal("1.2"), new BigDecimal("4.5"))),
            List.of(new DepthDataDTO(new BigDecimal("1.1"), BigDecimal.ONE)));

        new MarketQuotePublisher(capture, "test.market.quotes").depth(depth);

        assertEquals(MarketQuoteMq.DEPTH, capture.message.getMessageProperties().getType());
        SymbolDepthDTO decoded = JSON.parseObject(capture.message.getBody(), SymbolDepthDTO.class);
        assertEquals(depth.getAsks(), decoded.getAsks());
        assertEquals(depth.getBids(), decoded.getBids());
    }
}
