package org.trade.market.mq;

import com.alibaba.fastjson.JSON;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springblade.common.dto.*;
import org.springblade.core.plugin.mqtt.service.IMqttProducerService;
import org.springblade.core.plugin.mqtt.util.MqttUtil;
import org.springblade.core.plugin.mqtt.vo.TopicPackageData;
import org.trade.websocket.constant.TopicServiceConst;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class MarketQuotePublisherTest {
    @Test
    void publishesBothKindsOnTheirEnvironmentTopicsWithoutLosingPrecision() {
        IMqttProducerService mqtt = mock(IMqttProducerService.class);
        when(mqtt.sendToMqtt(eq("000000"), anyString(), eq(0), any())).thenReturn(true);
        var publisher = new MarketQuotePublisher(mqtt);
        var bid = new BigDecimal("1.123456789123456789");
        var price = new SymbolPriceDTO("source-EURUSD", "EURUSD", 9007199254740993L,
            new PriceDataDTO(123L, bid.add(BigDecimal.ONE), BigDecimal.ZERO, bid, BigDecimal.ZERO));
        var depth = new SymbolDepthDTO(123L, "source-EURUSD", "EURUSD", 1L,
            List.of(new DepthDataDTO(bid, BigDecimal.ONE)), List.of());
        String symbolTopic = "test@@message_topic_symbol";
        String depthTopic = "test@@message_topic_depth";
        try (var topics = mockStatic(MqttUtil.class)) {
            topics.when(() -> MqttUtil.getRealTopic(TopicServiceConst.TOPIC_SYMBOL, "")).thenReturn(symbolTopic);
            topics.when(() -> MqttUtil.getRealTopic(TopicServiceConst.TOPIC_DEPTH, "")).thenReturn(depthTopic);
            publisher.price(price);
            publisher.depth(depth);
        }
        var capture = ArgumentCaptor.forClass(TopicPackageData.class);
        verify(mqtt).sendToMqtt(eq("000000"), eq(symbolTopic), eq(0), capture.capture());
        var packet = JSON.parseObject(JSON.toJSONString(capture.getValue()));
        var decoded = packet.getObject("body", SymbolPriceDTO.class);
        assertEquals(price.getAccountGroupId(), decoded.getAccountGroupId());
        assertEquals(bid, decoded.getPriceData().getBuy());
        assertTrue(packet.getJSONObject("header").getLongValue("flowId") > 0);
        verify(mqtt).sendToMqtt(eq("000000"), eq(depthTopic), eq(0), capture.capture());
        assertEquals(depth.getAsks(), JSON.parseObject(JSON.toJSONString(capture.getValue()))
            .getObject("body", SymbolDepthDTO.class).getAsks());
    }
}
