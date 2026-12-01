package org.trade.market.repair;

import org.junit.jupiter.api.Test;
import org.springblade.core.redis.cache.BladeRedis;
import org.springframework.data.redis.core.ListOperations;
import org.trade.market.api.KlineApiController;
import org.trade.market.service.ISymbolKlineService;
import org.trade.market.utils.KlineUtil;
import org.trade.market.service.impl.KlineWriter;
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
        var result = new KlineApiController(redisWithPrices(), service, mock(KlineWriter.class, CALLS_REAL_METHODS)).klineList(request).getData();
        assertEquals(List.of(day + ",10,15,9,14"), result);
    }

    @Test void historicalQueryDoesNotLeakLivePricesIntoTheSameDailyBucket() {
        long minute = System.currentTimeMillis() / 60_000 * 60_000;
        long day = KlineUtil.convertKlineTypeTime(minute, "1day");
        var service = mock(ISymbolKlineService.class);
        when(service.queryKlineHistory(anyString(), anyString(), anyLong(), anyInt(), isNull(), isNull()))
            .thenReturn(List.of(day + ",10,12,9,11"));
        var result = new KlineApiController(redisWithPrices(), service, mock(KlineWriter.class, CALLS_REAL_METHODS)).klineList(request(minute)).getData();
        assertEquals(List.of(day + ",10,12,9,11"), result);
    }

    @Test void missingCurrentBucketUsesUtcPeriodBoundaryAndKeepsPageSize() {
        long minute = System.currentTimeMillis() / 60_000 * 60_000;
        long day = KlineUtil.convertKlineTypeTime(minute, "1day");
        var service = mock(ISymbolKlineService.class);
        when(service.queryKlineHistory(anyString(), anyString(), anyLong(), anyInt(), isNull(), isNull()))
            .thenReturn(List.of((day - 86_400_000) + ",10,12,9,11"));
        var result = new KlineApiController(redisWithPrices(), service, mock(KlineWriter.class, CALLS_REAL_METHODS)).klineList(request(minute + 60_000)).getData();
        assertEquals(List.of(day + ",13,15,13,14"), result);
    }

    @Test void firstTickOfDayBuildsTickerForExistingAndNewSymbol() {
        long minute = System.currentTimeMillis() / 60_000 * 60_000;
        long day = KlineUtil.convertKlineTypeTime(minute, "1day");
        var service = mock(ISymbolKlineService.class);
        var yesterday = new org.trade.market.entity.SymbolKlineEntity();
        yesterday.setKlineTime(day - 86_400_000);
        when(service.queryLastKline("OLD", "1day")).thenReturn(yesterday);
        var api = new KlineApiController(redisWithPrices(), service, mock(KlineWriter.class, CALLS_REAL_METHODS));
        for (String symbol : List.of("OLD", "NEW")) {
            var ticker = api.newTicker(symbol).getData();
            assertEquals(day, ticker.getTime()); assertEquals("13",ticker.getOpen().toString());
            assertEquals("15",ticker.getHigh().toString()); assertEquals("13",ticker.getLow().toString());
            assertEquals("14",ticker.getClose().toString());
        }
    }

    @Test void chartPageKeepsRawPaginationKeyAndUsesVenueDateForTradingView() {
        long start = java.time.Instant.parse("2026-11-28T22:00:00Z").toEpochMilli();
        var service = mock(ISymbolKlineService.class);
        var query = request(start + 1); query.setKlineType("1week");
        when(service.queryKlineHistory("EURUSD","1week",start + 1,1,null,null))
            .thenReturn(List.of(start + ",10,12,9,11"));
        var writer = mock(KlineWriter.class);
        when(writer.calendarZone("EURUSD","1week")).thenReturn("Europe/Helsinki");
        var api = new KlineApiController(redisWithPrices(), service, writer);
        var page = api.chartHistory(query).getData();
        long label = java.time.Instant.parse("2026-11-29T00:00:00Z").toEpochMilli();
        assertEquals(List.of(start + ",10,12,9,11," + label), page.bars());
        assertEquals(32, page.buckets().size());
        long previousEnd = page.buckets().get(0).start();
        for (var bucket : page.buckets()) {
            assertEquals(previousEnd, bucket.start());
            var local = java.time.Instant.ofEpochMilli(bucket.start()).atZone(java.time.ZoneId.of("Europe/Helsinki"));
            assertEquals(java.time.DayOfWeek.SUNDAY, local.getDayOfWeek());
            assertEquals(java.time.LocalTime.MIDNIGHT, local.toLocalTime());
            assertEquals(local.toLocalDate().atStartOfDay(java.time.ZoneOffset.UTC).toInstant().toEpochMilli(), bucket.chartTime());
            previousEnd = bucket.end();
        }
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
