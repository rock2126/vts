package org.trade.websocket.topicservice;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import io.netty.channel.DefaultChannelId;
import io.netty.channel.embedded.EmbeddedChannel;
import io.netty.handler.codec.http.websocketx.TextWebSocketFrame;
import org.junit.jupiter.api.Test;
import org.springblade.core.plugin.mqtt.vo.TopicHeader;
import org.trade.websocket.server.session.Session;
import org.trade.websocket.server.session.SessionManager;
import org.trade.websocket.server.session.SubscribeManager;

import org.trade.websocket.server.utils.SocketUtil;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class TradeDeliveryTest {
    @Test void deliversIdenticalPublicFramesToActiveSubscribersAndRefreshesHeartbeat() {
        EmbeddedChannel first = new EmbeddedChannel(DefaultChannelId.newInstance());
        EmbeddedChannel second = new EmbeddedChannel(DefaultChannelId.newInstance());
        Session a = Session.buildSession(first, "synthetic"), b = Session.buildSession(second, "synthetic");
        String topic = "/000000/trade/synthetic";
        SessionManager manager = SessionManager.getInstance();
        SubscribeManager subscriptions = SubscribeManager.getInstance();
        for (Session session : List.of(a, b)) {
            manager.put(session.getId(), session);
            subscriptions.put(topic, session);
            session.setLastCommunicateTimeStamp(0);
        }
        // Session may disappear between subscription lookup and fan-out.
        manager.removeBySessionId(b.getId());
        TopicHeader header = new TopicHeader();
        header.setFlowId(String.valueOf(System.currentTimeMillis()));
        header.setTenantId("000000"); header.setMsgId("trade"); header.setUserId("synthetic");
        JSONObject payload = JSON.parseObject("{\"accountId\":\"synthetic\",\"type\":\"MARKET_ORDER\",\"bagOrderList\":[]}");
        try {
            assertTrue(new TradeService().handle(UUID.randomUUID(), "synthetic", header, payload));
            TextWebSocketFrame frame = first.readOutbound();
            assertNotNull(frame);
            JSONObject result = JSON.parseObject(frame.text());
            assertEquals(header.getFlowId(), result.getJSONObject("header").getString("flowId"));
            assertEquals(payload, result.getJSONObject("body"));
            frame.release();
            assertTrue(a.getLastCommunicateTimeStamp() > 0);
            assertNull(second.readOutbound());
            manager.put(b.getId(), b);
            new TradeService().handle(UUID.randomUUID(), "synthetic", header, payload);
            TextWebSocketFrame one = first.readOutbound(), two = second.readOutbound();
            assertEquals(one.text(), two.text());
            one.release(); two.release();
        } finally {
            for (Session session : List.of(a, b)) {
                subscriptions.removeAllTopicBySession(session.getId());
                manager.removeBySessionId(session.getId());
            }
            first.finishAndReleaseAll(); second.finishAndReleaseAll();
        }
    }

    @Test void routesOnlyWithinTenantAndSkipsConnectionsClosedDuringFanout() {
        var first = new EmbeddedChannel(DefaultChannelId.newInstance());
        var second = new EmbeddedChannel(DefaultChannelId.newInstance());
        var manager = SessionManager.getInstance();
        var a = Session.buildSession(first, "same-user");
        var b = Session.buildSession(second, "same-user");
        a.setTenantId("a");
        b.setTenantId("b");
        a.setAuthenticated(true);
        b.setAuthenticated(true);
        manager.put(a.getId(), a);
        manager.put(b.getId(), b);
        try {
            assertTrue(SocketUtil.sendMessageToUser("a", "same-user", "private"));
            TextWebSocketFrame privateFrame = first.readOutbound();
            assertNotNull(privateFrame);
            privateFrame.release();
            assertNull(second.readOutbound());
            var subscriptions = new SubscribeManager();
            subscriptions.put("topic,topic", a);
            subscriptions.put("topic", b);
            var recipients = subscriptions.findAllSessionIdByTopic("topic");
            subscriptions.removeAllTopicBySession(a.getId());
            manager.removeBySessionId(a.getId());
            assertEquals(List.of(a.getId(), b.getId()), recipients);
            assertEquals(List.of(b.getId()), subscriptions.findAllSessionIdByTopic("topic"));
            SocketUtil.sendMessageBySessionId(recipients, "public");
            TextWebSocketFrame frame = second.readOutbound();
            assertNotNull(frame);
            frame.release();
        } finally {
            manager.removeBySessionId(a.getId());
            manager.removeBySessionId(b.getId());
            first.finishAndReleaseAll();
            second.finishAndReleaseAll();
        }
    }
}
