package org.trade.market.repair;

import org.junit.jupiter.api.Test;
import org.springblade.core.redis.cache.BladeRedis;
import org.springframework.data.redis.core.ListOperations;
import org.trade.market.api.KlineApiController;
import org.trade.market.service.ISymbolKlineService;
import org.trade.market.utils.KlineUtil;
import org.trade.market.vo.SymbolKlineSearchVO;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class KlineApiTest {
    @Test void currentMinuteUpdatesItsParentBucketWithoutCreatingMinuteTimestampForDailyBar() {
        long minute = System.currentTimeMillis() / 60_000 * 60_000;
        long day = KlineUtil.convertKlineTypeTime(minute, "1day");
        var request = request(minute + 60_000);
        var service = mock(ISymbolKlineService.class);
        when(service.queryKlineHistory(anyString(), anyString(), anyLong(), anyInt(), isNull(), isNull()))
            .thenReturn(List.of(day + ",10,12,9,11"));
        var result = new KlineApiController(redisWithPrices(), service).klineList(request).getData();
        assertEquals(List.of(day + ",10,15,9,14"), result);
    }

    @Test void historicalQueryDoesNotLeakLivePricesIntoTheSameDailyBucket() {
        long minute = System.currentTimeMillis() / 60_000 * 60_000;
        long day = KlineUtil.convertKlineTypeTime(minute, "1day");
        var service = mock(ISymbolKlineService.class);
        when(service.queryKlineHistory(anyString(), anyString(), anyLong(), anyInt(), isNull(), isNull()))
            .thenReturn(List.of(day + ",10,12,9,11"));
        var result = new KlineApiController(redisWithPrices(), service).klineList(request(minute)).getData();
        assertEquals(List.of(day + ",10,12,9,11"), result);
    }

    @Test void missingCurrentBucketUsesUtcPeriodBoundaryAndKeepsPageSize() {
        long minute = System.currentTimeMillis() / 60_000 * 60_000;
        long day = KlineUtil.convertKlineTypeTime(minute, "1day");
        var service = mock(ISymbolKlineService.class);
        when(service.queryKlineHistory(anyString(), anyString(), anyLong(), anyInt(), isNull(), isNull()))
            .thenReturn(List.of((day - 86_400_000) + ",10,12,9,11"));
        var result = new KlineApiController(redisWithPrices(), service).klineList(request(minute + 60_000)).getData();
        assertEquals(List.of(day + ",13,15,13,14"), result);
    }

    private static SymbolKlineSearchVO request(long end) {
        var request = new SymbolKlineSearchVO();
        request.setSymbol("EURUSD"); request.setKlineType("1day"); request.setKlineTime(end); request.setSize(1);
        return request;
    }

    private static BladeRedis redisWithPrices() {
        BladeRedis redis = mock(BladeRedis.class);
        ListOperations<String, Object> lists = mock(ListOperations.class);
        when(redis.getListOps()).thenReturn(lists);
        when(lists.range(anyString(), eq(0L), eq(-1L))).thenReturn(List.of("13", "15", "14"));
        return redis;
    }
}
