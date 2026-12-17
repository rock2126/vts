package org.trade.websocket.websocketservice;

import io.netty.channel.embedded.EmbeddedChannel;
import io.netty.util.AttributeKey;
import org.junit.jupiter.api.Test;
import org.springblade.common.constant.RedisKey;
import org.springblade.core.redis.cache.BladeRedis;
import org.springblade.core.tool.api.R;
import org.springframework.data.redis.core.HashOperations;
import org.trade.core.feign.IAccountClient;
import org.trade.websocket.bo.SocketData;
import org.trade.websocket.bo.SocketHeader;
import org.trade.websocket.dto.SubscribeBody;
import org.trade.websocket.server.session.SessionManager;
import org.trade.websocket.server.session.SubscribeManager;
import org.trade.websocket.server.utils.SocketUtil;

import java.util.List;

import static org.mockito.Mockito.*;
import org.trade.websocket.server.session.Session;

import static org.junit.jupiter.api.Assertions.*;

class SubscribeServiceTest {
    @Test void guestTopicsAndPersonalNotificationsAreScopedToTheSession() {
        var session = new Session();
        session.setTenantId("tenant");
        session.setUserId("user");
        assertTrue(SubscribeService.allowsTopic(session, "/tenant/symbol/EURUSD/group"));
        assertTrue(SubscribeService.allowsTopic(session, "/tenant/depth/EURUSD/group"));
        assertTrue(SubscribeService.allowsTopic(session, "/tenant/public/1"));
        assertFalse(SubscribeService.allowsTopic(session, "/other/depth/EURUSD/group"));
        assertFalse(SubscribeService.allowsTopic(session, "/tenant/trade/account"));
        assertFalse(SubscribeService.allowsTopic(session, "/tenant/msg/user"));
        session.setAuthenticated(true);
        assertTrue(SubscribeService.allowsTopic(session, "/tenant/msg/user"));
        session.setRoleNames("client");
        assertFalse(SubscribeService.allowsTopic(session, "/tenant/monitor"));
        session.setRoleNames("ordinary,admin");
        assertTrue(SubscribeService.allowsTopic(session, "/tenant/monitor"));
        assertFalse(SubscribeService.allowsTopic(session, "/other/monitor"));
        assertFalse(SubscribeService.allowsTopic(session, "/tenant/msg/other"));
    }

    @Test void accountSubscriptionsRequireAPositiveDecisionAndCanAlwaysBeCancelled() {
        var accounts = mock(IAccountClient.class);
        var service = new SubscribeService(null, accounts);
        var channel = new EmbeddedChannel();
        var session = Session.buildSession(channel, "user");
        session.setAuthenticated(true);
        session.setTenantId("tenant");
        SessionManager.getInstance().put(session.getId(), session);
        channel.attr(AttributeKey.<String>valueOf(SocketUtil.class, "accountAuth")).set("fixture");
        var subscriptions = SubscribeManager.getInstance();
        var body = new SubscribeBody();
        body.setTopic("/tenant/trade/12");
        var data = new SocketData(new SocketHeader("flow", "subscribe", "tenant", "user"), body);
        data.setChannel(channel);
        when(accounts.canViewAccount(12L, "fixture")).thenReturn(R.data(false))
            .thenThrow(new IllegalStateException()).thenReturn(R.data(true));
        try {
            service.handle("1", data);
            assertNull(subscriptions.findAllSessionIdByTopic(body.getTopic()));
            service.handle("1", data);
            assertNull(subscriptions.findAllSessionIdByTopic(body.getTopic()));
            service.handle("1", data);
            assertEquals(List.of(session.getId()), subscriptions.findAllSessionIdByTopic(body.getTopic()));
            body.setCancel(true);
            service.handle("1", data);
            assertNull(subscriptions.findAllSessionIdByTopic(body.getTopic()));
            verify(accounts, times(3)).canViewAccount(12L, "fixture");
        } finally {
            subscriptions.removeAllTopicBySession(session.getId());
            SessionManager.getInstance().removeBySessionId(session.getId());
            channel.finishAndReleaseAll();
        }
    }

    @Test
    @SuppressWarnings("unchecked")
    void marketSubscriptionsAllowConfiguredGroupSymbolsAndQuoteSourcesWithoutLazySymbolCache() {
        var redis = mock(BladeRedis.class);
        HashOperations<String, Object, Object> hashOps = mock(HashOperations.class);
        when(redis.getHashOps()).thenReturn(hashOps);
        when(hashOps.get(RedisKey.TRADE_GROUP_SYMBOL_CONF, "BTC-1")).thenReturn("{\"symbol\":\"BTC\"}");
        when(hashOps.get(RedisKey.MARKET_QUOTE_SOURCE_SUBSCRIBE, "mt51-BTCUSD")).thenReturn("1");

        var service = new SubscribeService(redis, mock(IAccountClient.class));
        var channel = new EmbeddedChannel();
        var session = Session.buildSession(channel, "user");
        session.setTenantId("000000");
        SessionManager.getInstance().put(session.getId(), session);
        var subscriptions = SubscribeManager.getInstance();
        try {
            var groupBody = new SubscribeBody();
            groupBody.setTopic("/000000/symbol/BTC/1,/000000/depth/BTC/1");
            var groupData = new SocketData(new SocketHeader("1", "subscribe", "000000", "user"), groupBody);
            groupData.setChannel(channel);
            service.handle("1", groupData);
            assertEquals(List.of(session.getId()), subscriptions.findAllSessionIdByTopic("/000000/symbol/BTC/1"));
            assertEquals(List.of(session.getId()), subscriptions.findAllSessionIdByTopic("/000000/depth/BTC/1"));

            var sourceBody = new SubscribeBody();
            sourceBody.setTopic("/000000/symbol/mt51/BTCUSD");
            var sourceData = new SocketData(new SocketHeader("2", "subscribe", "000000", "user"), sourceBody);
            sourceData.setChannel(channel);
            service.handle("1", sourceData);
            assertEquals(List.of(session.getId()), subscriptions.findAllSessionIdByTopic("/000000/symbol/mt51/BTCUSD"));

            var invalidBody = new SubscribeBody();
            invalidBody.setTopic("/000000/symbol/UNKNOWN/999");
            var invalidData = new SocketData(new SocketHeader("3", "subscribe", "000000", "user"), invalidBody);
            invalidData.setChannel(channel);
            service.handle("1", invalidData);
            assertNull(subscriptions.findAllSessionIdByTopic("/000000/symbol/UNKNOWN/999"));
        } finally {
            subscriptions.removeAllTopicBySession(session.getId());
            SessionManager.getInstance().removeBySessionId(session.getId());
            channel.finishAndReleaseAll();
        }
    }
}
