package org.trade.websocket.mq;

import com.alibaba.fastjson.JSONObject;
import org.springblade.common.dto.SymbolDepthDTO;
import org.springblade.common.dto.SymbolPriceDTO;
import org.springblade.core.plugin.mqtt.service.IMqttConsumerService;
import org.springblade.core.plugin.mqtt.vo.TopicHeader;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.trade.websocket.constant.TopicServiceConst;
import org.trade.websocket.service.IMarketService;

@Configuration(proxyBeanMethods = false)
public class MarketQuoteConsumer {
    private static final long MAX_AGE_MS = 5000;
    private final IMarketService market;

    public MarketQuoteConsumer(IMarketService market) {
        this.market = market;
    }

    @Bean(TopicServiceConst.TOPIC_SYMBOL)
    public IMqttConsumerService priceConsumer() {
        return (id, topic, header, body) -> {
            if (!isFresh(header) || !(body instanceof JSONObject json)) return false;
            SymbolPriceDTO price = json.toJavaObject(SymbolPriceDTO.class);
            if (price.getPriceData() == null || price.getQuoteSourceCode() == null) return false;
            market.sendPriceWs(price);
            return true;
        };
    }

    @Bean(TopicServiceConst.TOPIC_DEPTH)
    public IMqttConsumerService depthConsumer() {
        return (id, topic, header, body) -> {
            if (!isFresh(header) || !(body instanceof JSONObject json)) return false;
            SymbolDepthDTO depth = json.toJavaObject(SymbolDepthDTO.class);
            if (depth.getQuoteSourceCode() == null || depth.getAsks() == null || depth.getBids() == null) return false;
            market.sendDepthWs(depth);
            return true;
        };
    }

    private static boolean isFresh(TopicHeader header) {
        // Market publishers use the publication time in milliseconds as the flow ID.
        try {
            return Long.parseLong(header.getFlowId()) >= System.currentTimeMillis() - MAX_AGE_MS;
        } catch (NumberFormatException invalidTimestamp) {
            return false;
        }
    }
}
