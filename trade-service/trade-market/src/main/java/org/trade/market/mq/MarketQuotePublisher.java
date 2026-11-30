package org.trade.market.mq;

import com.alibaba.fastjson.JSON;
import org.springblade.common.constant.MarketQuoteMq;
import org.springblade.common.dto.SymbolDepthDTO;
import org.springblade.common.dto.SymbolPriceDTO;
import org.springframework.amqp.core.*;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.nio.charset.StandardCharsets;
import java.util.Date;

@Configuration(proxyBeanMethods = false)
public class MarketQuotePublisher {
    private final RabbitTemplate rabbit;
    private final String exchange;

    public MarketQuotePublisher(RabbitTemplate rabbit, @Value(MarketQuoteMq.EXCHANGE) String exchange) {
        this.rabbit = rabbit;
        this.exchange = exchange;
    }

    @Bean
    public FanoutExchange marketQuoteExchange() {
        return new FanoutExchange(exchange, true, false);
    }

    public void price(SymbolPriceDTO price) { send(MarketQuoteMq.PRICE, price); }
    public void depth(SymbolDepthDTO depth) { send(MarketQuoteMq.DEPTH, depth); }

    private void send(String type, Object body) {
        Message message = MessageBuilder.withBody(JSON.toJSONBytes(body))
            .setContentType(MessageProperties.CONTENT_TYPE_JSON)
            .setContentEncoding(StandardCharsets.UTF_8.name())
            .setType(type)
            .setTimestamp(new Date())
            .setExpiration(Integer.toString(MarketQuoteMq.TTL_MS))
            .setDeliveryMode(MessageDeliveryMode.NON_PERSISTENT)
            .build();
        rabbit.send(exchange, "", message);
    }
}
