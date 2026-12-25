package org.trade.market.job;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.channels.FileChannel;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.locks.ReentrantLock;

/**
 * 每 5 秒持久化已完成的报价分片；入队与摘除在 ConcurrentHashMap 桶锁内原子完成，
 * 磁盘 I/O 在锁外执行，失败时有限度回填以防内存泄漏。
 */
@Slf4j
@Component
public class BatchSavePriceCron {
    static final long BUCKET_INTERVAL_MS = 5_000L;
    static final long HOUR_INTERVAL_MS = 3_600_000L;
    static final int DEFAULT_MAX_BUCKETS = 10_000;
    static final int DEFAULT_MAX_PRICES_PER_BUCKET = 50_000;
    static final long DEFAULT_MAX_RETRY_AGE_MS = 3_600_000L;

    public static final ConcurrentHashMap<String, ConcurrentLinkedQueue<String>> savePriceMap = new ConcurrentHashMap<>();

    private static final ReentrantLock[] FILE_LOCKS = new ReentrantLock[64];
    static {
        for (int i = 0; i < FILE_LOCKS.length; i++) {
            FILE_LOCKS[i] = new ReentrantLock();
        }
    }

    private final Path root;
    private final int maxBuckets;
    private final int maxPricesPerBucket;
    private final long maxRetryAgeMs;
    private final ReentrantLock flushLock = new ReentrantLock();

    @Autowired
    public BatchSavePriceCron(@Value("${market.kline.price-root:/price}") String root) {
        this(Path.of(root), DEFAULT_MAX_BUCKETS, DEFAULT_MAX_PRICES_PER_BUCKET, DEFAULT_MAX_RETRY_AGE_MS);
    }

    BatchSavePriceCron(Path root, int maxBuckets, int maxPricesPerBucket, long maxRetryAgeMs) {
        this.root = root.toAbsolutePath().normalize();
        this.maxBuckets = Math.max(1, maxBuckets);
        this.maxPricesPerBucket = Math.max(1, maxPricesPerBucket);
        this.maxRetryAgeMs = Math.max(0L, maxRetryAgeMs);
    }

    public static void addPriceMap(String symbol, long timestamp, String price) {
        addPriceMap(symbol, timestamp, price, DEFAULT_MAX_BUCKETS, DEFAULT_MAX_PRICES_PER_BUCKET);
    }

    static void addPriceMap(String symbol, long timestamp, String price, int maxBuckets, int maxPricesPerBucket) {
        if (price == null || timestamp < 0 || !isValidSymbol(symbol)) {
            return;
        }
        long bucket = (timestamp / BUCKET_INTERVAL_MS) * BUCKET_INTERVAL_MS;
        String bucketKey = symbol + "-" + bucket;
        if (!savePriceMap.containsKey(bucketKey) && savePriceMap.size() >= maxBuckets) {
            log.warn("报价归档缓冲区已达上限，跳过新分片 key={} size={}", bucketKey, savePriceMap.size());
            return;
        }
        savePriceMap.compute(bucketKey, (key, values) -> {
            BoundedPriceQueue queue = toBoundedQueue(values);
            if (queue == null) {
                if (savePriceMap.size() >= maxBuckets) {
                    return null;
                }
                queue = new BoundedPriceQueue();
            }
            if (!queue.offerIfBelowLimit(price, maxPricesPerBucket)) {
                log.warn("单分片报价条数已达上限，跳过写入 key={} limit={}", key, maxPricesPerBucket);
            }
            return queue;
        });
    }

    @Scheduled(cron = "0/5 * * * * ?")
    public void countMinKline() {
        if (!flushLock.tryLock()) {
            return;
        }
        try {
            long end = (System.currentTimeMillis() / BUCKET_INTERVAL_MS) * BUCKET_INTERVAL_MS;
            List<String> keys = new ArrayList<>(savePriceMap.keySet());
            for (String key : keys) {
                int separator = key.lastIndexOf('-');
                if (separator <= 0) {
                    savePriceMap.remove(key);
                    continue;
                }
                String symbol = key.substring(0, separator);
                long timestamp;
                try {
                    timestamp = Long.parseLong(key.substring(separator + 1));
                } catch (NumberFormatException failure) {
                    savePriceMap.remove(key);
                    log.warn("移除非法报价分片 key={}", key);
                    continue;
                }
                if (timestamp < 0 || !isValidSymbol(symbol)) {
                    savePriceMap.remove(key);
                    log.warn("移除非法品种报价分片 key={}", key);
                    continue;
                }
                if (timestamp >= end) {
                    continue;
                }
                // 原子摘除分片，避免在 ConcurrentHashMap 桶锁内执行磁盘 I/O 阻塞行情写入线程
                ConcurrentLinkedQueue<String> drained = savePriceMap.remove(key);
                if (drained == null || drained.isEmpty()) {
                    continue;
                }
                long hour = (timestamp / HOUR_INTERVAL_MS) * HOUR_INTERVAL_MS;
                try {
                    append(symbol, hour, String.join(",", drained));
                } catch (IOException | RuntimeException failure) {
                    if (end - timestamp > maxRetryAgeMs) {
                        log.error("报价归档失败且分片已超过保留时长，放弃重试 key={} count={}", key, drained.size(), failure);
                    } else if (savePriceMap.size() >= maxBuckets) {
                        log.error("报价归档失败且缓冲区已满，放弃重试 key={} count={}", key, drained.size(), failure);
                    } else {
                        log.error("报价归档失败，保留分片等待重试 key={}", key, failure);
                        requeue(key, drained);
                    }
                }
            }
        } finally {
            flushLock.unlock();
        }
    }

    private void requeue(String key, ConcurrentLinkedQueue<String> drained) {
        savePriceMap.compute(key, (ignored, existing) -> {
            BoundedPriceQueue merged = new BoundedPriceQueue();
            for (String price : drained) {
                if (!merged.offerIfBelowLimit(price, maxPricesPerBucket)) {
                    break;
                }
            }
            if (existing != null) {
                for (String price : existing) {
                    if (!merged.offerIfBelowLimit(price, maxPricesPerBucket)) {
                        break;
                    }
                }
            }
            return merged.isEmpty() ? null : merged;
        });
    }

    private void append(String symbol, long hour, String values) throws IOException {
        if (values.isEmpty()) {
            return;
        }
        if (!isValidSymbol(symbol)) {
            throw new IOException("INVALID_ARCHIVE_SYMBOL");
        }
        Path directory = root.resolve(symbol).normalize();
        if (!root.equals(directory.getParent())) {
            throw new IOException("INVALID_ARCHIVE_SYMBOL");
        }
        Files.createDirectories(directory);
        Path file = directory.resolve("price-" + symbol + "-" + hour + ".json").normalize();
        ReentrantLock fileLock = FILE_LOCKS[Math.floorMod(file.hashCode(), FILE_LOCKS.length)];
        fileLock.lock();
        try (FileChannel channel = FileChannel.open(file, StandardOpenOption.CREATE, StandardOpenOption.WRITE);
             var lock = channel.lock()) {
            long originalSize = channel.size();
            try {
                channel.position(originalSize);
                ByteBuffer bytes = StandardCharsets.UTF_8.encode((originalSize == 0 ? "" : ",") + values);
                while (bytes.hasRemaining()) {
                    channel.write(bytes);
                }
                channel.force(false);
            } catch (IOException failure) {
                channel.truncate(originalSize);
                channel.force(false);
                throw failure;
            }
        } finally {
            fileLock.unlock();
        }
    }

    static boolean isValidSymbol(String symbol) {
        return symbol != null
            && !symbol.isBlank()
            && !".".equals(symbol)
            && !"..".equals(symbol)
            && !symbol.contains("/")
            && !symbol.contains("\\")
            && !symbol.contains("\0");
    }

    private static BoundedPriceQueue toBoundedQueue(ConcurrentLinkedQueue<String> existing) {
        if (existing == null) {
            return null;
        }
        if (existing instanceof BoundedPriceQueue bounded) {
            return bounded;
        }
        BoundedPriceQueue copy = new BoundedPriceQueue();
        for (String item : existing) {
            copy.offer(item);
        }
        return copy;
    }

    static final class BoundedPriceQueue extends ConcurrentLinkedQueue<String> {
        private final AtomicInteger approxSize = new AtomicInteger();

        boolean offerIfBelowLimit(String value, int limit) {
            if (approxSize.get() >= limit) {
                return false;
            }
            if (super.offer(value)) {
                approxSize.incrementAndGet();
                return true;
            }
            return false;
        }

        @Override
        public boolean offer(String value) {
            boolean added = super.offer(value);
            if (added) {
                approxSize.incrementAndGet();
            }
            return added;
        }

        @Override
        public String poll() {
            String value = super.poll();
            if (value != null) {
                approxSize.decrementAndGet();
            }
            return value;
        }

        @Override
        public void clear() {
            super.clear();
            approxSize.set(0);
        }

        @Override
        public int size() {
            return Math.max(0, approxSize.get());
        }
    }
}
