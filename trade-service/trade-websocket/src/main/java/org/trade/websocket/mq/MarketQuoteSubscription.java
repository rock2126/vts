package org.trade.websocket.mq;

import org.springblade.core.plugin.mqtt.config.MqttConfiguration;
import org.springblade.core.plugin.mqtt.constant.MqttConstant;
import org.springblade.core.plugin.mqtt.props.MqttProperties;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.integration.mqtt.core.MqttPahoClientFactory;
import org.springframework.integration.mqtt.inbound.MqttPahoMessageDrivenChannelAdapter;
import org.springframework.messaging.MessageChannel;
import org.trade.websocket.constant.TopicServiceConst;

@Configuration(proxyBeanMethods = false)
@ConditionalOnProperty(value = "blade.plugin.mqtt.enabled", havingValue = "true")
public class MarketQuoteSubscription {
    @Bean
    public MqttPahoMessageDrivenChannelAdapter marketQuoteInbound(MqttConfiguration mqtt, MqttProperties properties,
            MqttPahoClientFactory factory, @Qualifier(MqttConstant.INPUT_CHANNEL) MessageChannel input) {
        String prefix = properties.getEnvPrefix() + MqttConstant.TOPIC_SEPARATOR;
        // A distinct session lets the broker expire/drop only quotes under backpressure.
        var adapter = new MqttPahoMessageDrivenChannelAdapter("vts-market-ws-" + mqtt.getClientId(), factory,
            prefix + TopicServiceConst.TOPIC_SYMBOL, prefix + TopicServiceConst.TOPIC_DEPTH);
        adapter.setQos(1, 1);
        adapter.setCompletionTimeout(properties.getInboundCompletionTimeout());
        adapter.setOutputChannel(input);
        return adapter;
    }
}
