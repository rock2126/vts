package org.trade.websocket.mq;

import org.springblade.common.constant.MarketQuoteMq;
import org.springframework.amqp.core.*;
import org.springframework.amqp.rabbit.config.SimpleRabbitListenerContainerFactory;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.Map;

@Configuration(proxyBeanMethods = false)
public class MarketQuoteRabbitConfiguration {
    @Bean
    public FanoutExchange marketQuoteExchange(@Value(MarketQuoteMq.EXCHANGE) String exchange) {
        return new FanoutExchange(exchange, true, false);
    }

    @Bean
    public AnonymousQueue marketQuoteQueue() {
        // A separate queue per WS process is required: clients are local to each instance.
        return new AnonymousQueue(new Base64UrlNamingStrategy("market-quotes."), Map.of(
            "x-message-ttl", MarketQuoteMq.TTL_MS,
            "x-max-length", MarketQuoteMq.MAX_QUEUE_LENGTH,
            "x-overflow", "drop-head"));
    }

    @Bean
    public Binding marketQuoteBinding(AnonymousQueue marketQuoteQueue, FanoutExchange marketQuoteExchange) {
        return BindingBuilder.bind(marketQuoteQueue).to(marketQuoteExchange);
    }

    @Bean
    public SimpleRabbitListenerContainerFactory marketQuoteListenerFactory(ConnectionFactory connectionFactory) {
        SimpleRabbitListenerContainerFactory factory = new SimpleRabbitListenerContainerFactory();
        factory.setConnectionFactory(connectionFactory);
        factory.setConcurrentConsumers(1);
        factory.setMaxConcurrentConsumers(1);
        factory.setPrefetchCount(100);
        factory.setDefaultRequeueRejected(false);
        return factory;
    }
}
