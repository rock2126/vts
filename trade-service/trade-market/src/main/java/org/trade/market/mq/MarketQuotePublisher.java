package org.trade.market.mq;

import org.springblade.common.dto.SymbolDepthDTO;
import org.springblade.common.dto.SymbolPriceDTO;
import org.springblade.core.plugin.mqtt.service.IMqttProducerService;
import org.springblade.core.plugin.mqtt.util.MqttUtil;
import org.springblade.core.plugin.mqtt.vo.TopicHeader;
import org.springblade.core.plugin.mqtt.vo.TopicPackageData;
import org.springframework.stereotype.Component;
import org.trade.websocket.constant.AppConst;
import org.trade.websocket.constant.TopicServiceConst;

@Component
public class MarketQuotePublisher {
    private static final String MARKET_TENANT = "000000";
    private final IMqttProducerService mqtt;

    public MarketQuotePublisher(IMqttProducerService mqtt) {
        this.mqtt = mqtt;
    }

    public void price(SymbolPriceDTO price) {
        send(TopicServiceConst.TOPIC_SYMBOL, AppConst.MESSAGE_ID_SYMBOL, price);
    }

    public void depth(SymbolDepthDTO depth) {
        send(TopicServiceConst.TOPIC_DEPTH, AppConst.MESSAGE_ID_DEPTH, depth);
    }

    private void send(String topic, String messageId, Object body) {
        String destination = MqttUtil.getRealTopic(topic, "");
        TopicHeader header = new TopicHeader(Long.toString(System.currentTimeMillis()), MARKET_TENANT, null, messageId);
        // Quotes are transient. Each connected WebSocket instance receives its own copy.
        if (!mqtt.sendToMqtt(MARKET_TENANT, destination, 0, new TopicPackageData(header, body))) {
            throw new IllegalStateException("Market MQTT publisher unavailable for " + topic);
        }
    }
}
