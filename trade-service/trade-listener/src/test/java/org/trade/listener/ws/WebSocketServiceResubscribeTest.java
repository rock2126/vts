package org.trade.listener.ws;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springblade.common.constant.RedisKey;
import org.springblade.core.redis.cache.BladeRedis;
import org.springframework.data.redis.core.HashOperations;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.trade.listener.job.SubscribeMarketCron;

import java.lang.reflect.Field;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class WebSocketServiceResubscribeTest {

	@AfterEach
	void tearDown() {
		SubscribeMarketCron.symbolOldSet.clear();
		WebSocketService.topicLastQuoteTimeMap.clear();
	}

	@Test
	@SuppressWarnings("unchecked")
	void resubscribesStaleTopicOnlyWhenRedisHasActiveMarketQuoteAndRespectsCooldown() throws Exception {
		BladeRedis bladeRedis = mock(BladeRedis.class);
		HashOperations<String, Object, Object> hashOps = mock(HashOperations.class);
		when(bladeRedis.getHashOps()).thenReturn(hashOps);

		WebSocketSession session = mock(WebSocketSession.class);
		when(session.isOpen()).thenReturn(true);

		WebSocketService service = new WebSocketService();
		inject(service, "bladeRedis", bladeRedis);
		inject(service, "session", session);

		long now = 1_700_000_000_000L;
		String activeTopic = "/000000/symbol/XAUUSD/1";
		String inactiveTopic = "/000000/symbol/CLOSED/1";
		SubscribeMarketCron.symbolOldSet.add(activeTopic);
		SubscribeMarketCron.symbolOldSet.add(inactiveTopic);
		WebSocketService.topicLastQuoteTimeMap.put(activeTopic, now - 120_000L);
		WebSocketService.topicLastQuoteTimeMap.put(inactiveTopic, now - 120_000L);

		when(hashOps.get(RedisKey.MARKET_SPREAD_PRICE, "XAUUSD-1"))
			.thenReturn("{\"ts\":" + (now - 2_000L) + ",\"priceData\":{\"buy\":2500}}");
		when(hashOps.get(RedisKey.MARKET_SPREAD_PRICE, "CLOSED-1"))
			.thenReturn(null);

		service.resubscribeStaleTopicsIfMarketActive(now);
		verify(session, times(1)).sendMessage(any(TextMessage.class));

		// Within cooldown window, should not re-send immediately
		service.resubscribeStaleTopicsIfMarketActive(now + 10_000L);
		verify(session, times(1)).sendMessage(any(TextMessage.class));
	}

	@Test
	@SuppressWarnings("unchecked")
	void doesNotResubscribeWhenMarketQuoteInRedisIsStaleOrClosed() throws Exception {
		BladeRedis bladeRedis = mock(BladeRedis.class);
		HashOperations<String, Object, Object> hashOps = mock(HashOperations.class);
		when(bladeRedis.getHashOps()).thenReturn(hashOps);

		WebSocketSession session = mock(WebSocketSession.class);
		when(session.isOpen()).thenReturn(true);

		WebSocketService service = new WebSocketService();
		inject(service, "bladeRedis", bladeRedis);
		inject(service, "session", session);

		long now = 1_700_000_000_000L;
		String closedTopic = "/000000/depth/EURUSD/2";
		SubscribeMarketCron.symbolOldSet.add(closedTopic);
		WebSocketService.topicLastQuoteTimeMap.put(closedTopic, now - 120_000L);

		when(hashOps.get(RedisKey.MARKET_SPREAD_DEPTH, "EURUSD-2"))
			.thenReturn("{\"ts\":" + (now - 600_000L) + "}");

		service.resubscribeStaleTopicsIfMarketActive(now);
		verify(session, never()).sendMessage(any(TextMessage.class));
	}

	private static void inject(Object target, String name, Object value) throws Exception {
		Field field = target.getClass().getDeclaredField(name);
		field.setAccessible(true);
		field.set(target, value);
	}
}
