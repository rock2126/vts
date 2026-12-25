package org.trade.market.job;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;

class BatchSavePriceCronConcurrencyTest {

    @TempDir
    Path tempDir;

    @Test
    void concurrentIngestionAndFlushesLoseZeroQuotesAndNeverThrow() throws Exception {
        String symbol = "CONC-" + UUID.randomUUID().toString().substring(0, 8);
        long baseBucket = (System.currentTimeMillis() / 3_600_000L) * 3_600_000L - 3_600_000L;
        int producers = 8;
        int quotesPerProducer = 250;
        int totalExpected = producers * quotesPerProducer;

        BatchSavePriceCron cron = new BatchSavePriceCron(tempDir, 10_000, 50_000, 3_600_000L);
        ExecutorService pool = Executors.newFixedThreadPool(producers + 4);
        CountDownLatch start = new CountDownLatch(1);
        List<Future<?>> futures = new ArrayList<>();
        try {
            for (int p = 0; p < producers; p++) {
                final int producerId = p;
                futures.add(pool.submit(() -> {
                    start.await();
                    for (int i = 0; i < quotesPerProducer; i++) {
                        long ts = baseBucket + (i % 4) * 5_000L + (i % 100);
                        String payload = "\"" + producerId + "-" + i + "\"";
                        BatchSavePriceCron.addPriceMap(symbol, ts, payload);
                    }
                    return null;
                }));
            }
            for (int f = 0; f < 4; f++) {
                futures.add(pool.submit(() -> {
                    start.await();
                    for (int i = 0; i < 40; i++) {
                        cron.countMinKline();
                    }
                    return null;
                }));
            }

            start.countDown();
            for (Future<?> future : futures) {
                future.get(15, TimeUnit.SECONDS);
            }
            // Final flush drains any remaining completed buckets
            cron.countMinKline();

            Path archive = tempDir.resolve(symbol).resolve("price-" + symbol + "-" + baseBucket + ".json");
            assertTrue(Files.exists(archive), "Expected archive file to be created");
            String content = Files.readString(archive);
            String[] entries = content.split(",");
            assertEquals(totalExpected, entries.length, "Every ingested quote must be persisted exactly once");
            Set<String> unique = new HashSet<>(List.of(entries));
            assertEquals(totalExpected, unique.size(), "No quote should be duplicated or corrupted");
            for (int b = 0; b < 4; b++) {
                assertFalse(BatchSavePriceCron.savePriceMap.containsKey(symbol + "-" + (baseBucket + b * 5_000L)));
            }
        } finally {
            pool.shutdownNow();
            BatchSavePriceCron.savePriceMap.keySet().removeIf(k -> k.startsWith(symbol + "-"));
        }
    }

    @Test
    void invalidSymbolsAndNegativeTimestampsAreRejectedWithoutLeaking() {
        long bucket = (System.currentTimeMillis() / 5_000L) * 5_000L - 5_000L;
        int before = BatchSavePriceCron.savePriceMap.size();
        BatchSavePriceCron.addPriceMap(null, bucket, "\"q\"");
        BatchSavePriceCron.addPriceMap("", bucket, "\"q\"");
        BatchSavePriceCron.addPriceMap("   ", bucket, "\"q\"");
        BatchSavePriceCron.addPriceMap("..", bucket, "\"q\"");
        BatchSavePriceCron.addPriceMap("../escape", bucket, "\"q\"");
        BatchSavePriceCron.addPriceMap("a/b", bucket, "\"q\"");
        BatchSavePriceCron.addPriceMap("a\\b", bucket, "\"q\"");
        BatchSavePriceCron.addPriceMap("EURUSD", -5_000L, "\"q\"");
        BatchSavePriceCron.addPriceMap("EURUSD", bucket, null);
        assertEquals(before, BatchSavePriceCron.savePriceMap.size());
    }

    @Test
    void malformedKeysInMapAreEvictedDuringFlush() {
        String malformedNoDash = "MALFORMED" + UUID.randomUUID();
        String malformedBadTs = "SYM-" + UUID.randomUUID() + "-notanumber";
        String malformedTraversal = "../evil-" + ((System.currentTimeMillis() / 5_000L) * 5_000L - 5_000L);
        try {
            BatchSavePriceCron.savePriceMap.put(malformedNoDash, new ConcurrentLinkedQueue<>(List.of("\"a\"")));
            BatchSavePriceCron.savePriceMap.put(malformedBadTs, new ConcurrentLinkedQueue<>(List.of("\"b\"")));
            BatchSavePriceCron.savePriceMap.put(malformedTraversal, new ConcurrentLinkedQueue<>(List.of("\"c\"")));

            new BatchSavePriceCron(tempDir.toString()).countMinKline();

            assertFalse(BatchSavePriceCron.savePriceMap.containsKey(malformedNoDash));
            assertFalse(BatchSavePriceCron.savePriceMap.containsKey(malformedBadTs));
            assertFalse(BatchSavePriceCron.savePriceMap.containsKey(malformedTraversal));
        } finally {
            BatchSavePriceCron.savePriceMap.remove(malformedNoDash);
            BatchSavePriceCron.savePriceMap.remove(malformedBadTs);
            BatchSavePriceCron.savePriceMap.remove(malformedTraversal);
        }
    }

    @Test
    void failedFlushEvictsExpiredBucketsAndEnforcesPerBucketLimit() throws Exception {
        Path blockingFile = tempDir.resolve("not-a-dir");
        Files.writeString(blockingFile, "blocked");
        String symbol = "LEAK-" + UUID.randomUUID().toString().substring(0, 8);
        long nowBucket = (System.currentTimeMillis() / 5_000L) * 5_000L;
        long expiredBucket = nowBucket - 120_000L;
        long recentBucket = nowBucket - 5_000L;
        String expiredKey = symbol + "-" + expiredBucket;
        String recentKey = symbol + "-" + recentBucket;
        try {
            BatchSavePriceCron.addPriceMap(symbol, expiredBucket, "\"old\"", 10_000, 2);
            BatchSavePriceCron.addPriceMap(symbol, recentBucket, "\"q1\"", 10_000, 2);
            BatchSavePriceCron.addPriceMap(symbol, recentBucket, "\"q2\"", 10_000, 2);
            BatchSavePriceCron.addPriceMap(symbol, recentBucket, "\"q3-dropped\"", 10_000, 2);

            assertEquals(2, BatchSavePriceCron.savePriceMap.get(recentKey).size());

            BatchSavePriceCron cron = new BatchSavePriceCron(blockingFile, 10_000, 2, 30_000L);
            cron.countMinKline();

            assertFalse(BatchSavePriceCron.savePriceMap.containsKey(expiredKey),
                "Expired failed bucket should be evicted to prevent unbounded memory growth");
            assertTrue(BatchSavePriceCron.savePriceMap.containsKey(recentKey),
                "Recent failed bucket within retry window should be retained");
            assertEquals(List.of("\"q1\"", "\"q2\""), new ArrayList<>(BatchSavePriceCron.savePriceMap.get(recentKey)));
        } finally {
            BatchSavePriceCron.savePriceMap.remove(expiredKey);
            BatchSavePriceCron.savePriceMap.remove(recentKey);
        }
    }
}
