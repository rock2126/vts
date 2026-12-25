package org.trade.listener.conf;

import com.alibaba.fastjson.JSONObject;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springblade.common.constant.RedisKey;
import org.trade.core.entity.BagOrderEntity;
import org.trade.core.enums.MarginType;

import java.math.BigDecimal;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

class StaticCacheTest {

	@AfterEach
	void tearDown() {
		StaticCache.bagOrderMap.clear();
		StaticCache.accountCrossProfitMap.clear();
		StaticCache.accountIsolatedProfitMap.clear();
		StaticCache.accountCrossHighMap.clear();
		StaticCache.accountIsolatedHighMap.clear();
	}

	@Test
	void removeBagOrderIsolatedWhenProfitMapMissingDoesNotThrowNpe() {
		String redisKey = RedisKey.BAG_ORDER_ORDERS + ":XAUUSD:1";
		assertDoesNotThrow(() ->
			StaticCache.removeBagOrder(redisKey, "9001", MarginType.ISOLATED_MARGIN, 42L));
		assertDoesNotThrow(() ->
			StaticCache.removeBagOrder(redisKey, "not-a-number", MarginType.ISOLATED_MARGIN, 42L));
		assertDoesNotThrow(() ->
			StaticCache.removeBagOrder(null, null, MarginType.CROSS_MARGIN, null));
		assertNull(StaticCache.getBagOrder(redisKey, "9001"));
		assertNull(StaticCache.getBagOrderIsolatedProfit(RedisKey.BAG_ORDER_ISOLATED + ":42", "XAUUSD:1:9001"));
	}

	@Test
	void updateAndRemoveBagOrderMaintainProfitMapsSafelyUnderConcurrency() throws Exception {
		String redisKey = RedisKey.BAG_ORDER_ORDERS + ":EURUSD:2";
		BagOrderEntity entity = new BagOrderEntity();
		entity.setId(1001L);
		entity.setSymbol("EURUSD");
		entity.setAccountGroupId(2L);
		entity.setTradeAccountId(88L);
		entity.setMarginType(MarginType.ISOLATED_MARGIN);
		String payload = JSONObject.toJSONString(entity);

		StaticCache.updateBagOrder(redisKey, "1001", payload);
		assertNotNull(StaticCache.getBagOrder(redisKey, "1001"));
		assertEquals(BigDecimal.ZERO,
			StaticCache.getBagOrderIsolatedProfit(RedisKey.BAG_ORDER_ISOLATED + ":88", "EURUSD:2:1001"));

		ExecutorService pool = Executors.newFixedThreadPool(4);
		CountDownLatch start = new CountDownLatch(1);
		List<Future<?>> futures = new ArrayList<>();
		for (int t = 0; t < 4; t++) {
			final int worker = t;
			futures.add(pool.submit(() -> {
				try {
					start.await();
				} catch (InterruptedException e) {
					Thread.currentThread().interrupt();
				}
				for (int i = 0; i < 200; i++) {
					if (worker % 2 == 0) {
						StaticCache.updateBagOrder(redisKey, "1001", payload);
					} else {
						StaticCache.getBagOrder(redisKey, "1001");
						StaticCache.getBagOrderIsolatedProfit(RedisKey.BAG_ORDER_ISOLATED + ":88", "EURUSD:2:1001");
						StaticCache.removeBagOrder(redisKey, "1001", MarginType.ISOLATED_MARGIN, 88L);
					}
				}
			}));
		}
		start.countDown();
		for (Future<?> f : futures) {
			f.get();
		}
		pool.shutdownNow();
	}
}
