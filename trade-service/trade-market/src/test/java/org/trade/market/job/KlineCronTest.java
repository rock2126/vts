package org.trade.market.job;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springblade.common.constant.RedisKey;
import org.springblade.core.redis.cache.BladeRedis;
import org.springblade.core.redis.lock.RedisLockClient;
import org.springblade.core.redis.lock.LockType;
import org.springframework.data.redis.core.ListOperations;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.trade.market.service.IKlineService;
import java.util.*;
import java.nio.file.*;
import java.util.concurrent.TimeUnit;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class KlineCronTest {
    @TempDir Path directory;

    @Test void databaseFailureRetainsQuotesAndReleasesConsumerLock() throws Exception {
        BladeRedis redis = mock(BladeRedis.class);
        ListOperations<String, Object> lists = mock(ListOperations.class);
        RedisLockClient locks = mock(RedisLockClient.class);
        IKlineService service = mock(IKlineService.class);
        long minute = System.currentTimeMillis() / 60_000 * 60_000 - 60_000;
        String key = RedisKey.MARKET_PRICE_1MIN + ":BTC:USD:" + minute;
        when(redis.keys(anyString())).thenReturn(Set.of(key));
        when(redis.getListOps()).thenReturn(lists);
        when(lists.range(key, 0, -1)).thenReturn(List.of("10", "12"));
        when(locks.tryLock(anyString(), any(), anyLong(), anyLong(), any())).thenReturn(true);
        doThrow(new IllegalStateException("write failed")).when(service).updateAllKline(anyString(), anyLong(), any(), any(), any(), any());
        new CountKlineCron(redis, service, locks).countMinKline();
        verify(service).updateAllKline(eq("BTC:USD"), eq(minute), any(), any(), any(), any());
        verify(redis, never()).getStringRedisTemplate();
        verify(locks).unLock(anyString(), eq(LockType.REENTRANT));
    }

    @Test void anotherConsumerHoldingLockPreventsSnapshotAndDelete() throws Exception {
        BladeRedis redis = mock(BladeRedis.class);
        RedisLockClient locks = mock(RedisLockClient.class);
        IKlineService service = mock(IKlineService.class);
        when(redis.keys(anyString())).thenReturn(Set.of(RedisKey.MARKET_PRICE_1MIN + ":EURUSD:60000"));
        new CountKlineCron(redis, service, locks).countMinKline();
        verifyNoInteractions(service);
        verify(redis, never()).getListOps();
        verify(locks, never()).unLock(anyString(), any());
    }

    @Test void hyphenatedSymbolsAppendValidArchiveAcrossFlushes() throws Exception {
        String symbol = "TEST-" + UUID.randomUUID();
        long minute = System.currentTimeMillis() / 60_000 * 60_000 - 60_000;
        BatchSavePriceCron cron = new BatchSavePriceCron(directory.toString());
        String first = "\"" + minute + ",10,11,source,symbol,0,NORMAL\"";
        BatchSavePriceCron.addPriceMap(symbol, minute, first);
        cron.countMinKline();
        BatchSavePriceCron.addPriceMap(symbol, minute + 1, first);
        cron.countMinKline();
        long hour = minute / 3_600_000 * 3_600_000;
        String stored = Files.readString(directory.resolve(symbol).resolve("price-" + symbol + "-" + hour + ".json"));
        assertEquals(first + "," + first, stored);
        assertFalse(BatchSavePriceCron.savePriceMap.containsKey(symbol + "-" + minute));
    }

    @Test void failedArchiveWriteKeepsBufferForRetry() throws Exception {
        Path notDirectory = directory.resolve("file");
        Files.writeString(notDirectory, "x");
        String symbol = "TEST-" + UUID.randomUUID();
        long bucket = System.currentTimeMillis() / 5000 * 5000 - 5000;
        String key = symbol + "-" + bucket;
        try {
            BatchSavePriceCron.addPriceMap(symbol, bucket, "\"quote\"");
            new BatchSavePriceCron(notDirectory.toString()).countMinKline();
            assertTrue(BatchSavePriceCron.savePriceMap.containsKey(key));
        } finally { BatchSavePriceCron.savePriceMap.remove(key); }
    }
}
