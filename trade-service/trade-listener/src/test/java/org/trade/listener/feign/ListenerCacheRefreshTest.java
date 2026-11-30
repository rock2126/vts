package org.trade.listener.feign;

import com.alibaba.fastjson.JSON;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springblade.core.redis.cache.BladeRedis;
import org.trade.core.entity.BagOrderEntity;
import org.trade.core.enums.MarginType;
import org.trade.listener.conf.StaticCache;
import org.trade.listener.vo.StaticUpdateBagOrderVO;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ListenerCacheRefreshTest {
    BladeRedis redis;
    StaticCacheClientImpl controller;
    String key = "synthetic:orders:EURUSD:6", hash = "1";

    @BeforeEach void setup() {
        redis = mock(BladeRedis.class, RETURNS_DEEP_STUBS);
        controller = new StaticCacheClientImpl(redis);
        StaticCache.bagOrderMap.clear();
        StaticCache.accountCrossProfitMap.clear();
        StaticCache.accountIsolatedProfitMap.clear();
    }
    BagOrderEntity position(String volume) {
        BagOrderEntity entity = new BagOrderEntity();
        entity.setId(1L); entity.setSymbol("EURUSD"); entity.setAccountGroupId(6L);
        entity.setTradeAccountId(42L); entity.setMarginType(MarginType.CROSS_MARGIN);
        entity.setOrderVolume(new BigDecimal(volume));
        return entity;
    }
    StaticUpdateBagOrderVO oldRequest() { return new StaticUpdateBagOrderVO(key, hash, JSON.toJSONString(position("0.01"))); }

    @Test void delayedOldRequestReadsLatestAuthoritativePosition() {
        when(redis.getHashOps().get(key, hash)).thenReturn(position("0.03"));
        assertTrue(controller.refreshBagOrder(oldRequest()).getData());
        assertEquals(new BigDecimal("0.03"), StaticCache.getBagOrder(key, hash).getOrderVolume());
    }

    @Test void retryAfterClosureCannotResurrectClosedPosition() {
        StaticCache.updateBagOrder(key, hash, JSON.toJSONString(position("0.01")));
        when(redis.getHashOps().get(key, hash)).thenReturn(null);
        controller.refreshBagOrder(oldRequest());
        controller.refreshBagOrder(oldRequest());
        assertNull(StaticCache.getBagOrder(key, hash));
        assertTrue(StaticCache.accountCrossProfitMap.isEmpty());
    }

    @Test void RedisFailureDoesNotAcknowledgeOrEraseTheExistingCache() {
        StaticCache.updateBagOrder(key, hash, JSON.toJSONString(position("0.01")));
        when(redis.getHashOps().get(key, hash)).thenThrow(new IllegalStateException("unavailable"));
        assertThrows(IllegalStateException.class, () -> controller.refreshBagOrder(oldRequest()));
        assertNotNull(StaticCache.getBagOrder(key, hash));
    }
}
