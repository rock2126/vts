package org.trade.market.job;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.channels.FileChannel;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.LinkedList;
import java.util.concurrent.ConcurrentHashMap;

/** 每 5 秒持久化已完成的报价分片；失败保留分片，追加与移除使用同一 key 的互斥计算。 */
@Slf4j
@Component
public class BatchSavePriceCron {
    public static final ConcurrentHashMap<String, LinkedList<String>> savePriceMap = new ConcurrentHashMap<>();
    private final Path root;

    public BatchSavePriceCron(@Value("${market.kline.price-root:/price}") String root) {
        this.root = Path.of(root).toAbsolutePath().normalize();
    }

    public static void addPriceMap(String symbol, long timestamp, String price) {
        if (price == null) return;
        long bucket = timestamp - timestamp % 5000;
        savePriceMap.compute(symbol + "-" + bucket, (key, values) -> {
            if (values == null) values = new LinkedList<>();
            values.add(price);
            return values;
        });
    }

    @Scheduled(cron = "0/5 * * * * ?")
    public void countMinKline() {
        long end = System.currentTimeMillis() / 5000 * 5000;
        for (String key : savePriceMap.keySet()) {
            int separator = key.lastIndexOf('-');
            if (separator <= 0) continue;
            try {
                long timestamp = Long.parseLong(key.substring(separator + 1));
                if (timestamp >= end) continue;
                String symbol = key.substring(0, separator);
                long hour = timestamp / 3_600_000 * 3_600_000;
                savePriceMap.computeIfPresent(key, (ignored, values) -> {
                    try {
                        append(symbol, hour, String.join(",", values));
                        return null;
                    } catch (IOException failure) {
                        log.error("报价归档失败，保留分片 key={}", key, failure);
                        return values;
                    }
                });
            } catch (RuntimeException failure) { log.error("报价分片处理失败 key={}", key, failure); }
        }
    }

    private void append(String symbol, long hour, String values) throws IOException {
        if (values.isEmpty()) return;
        Path directory = root.resolve(symbol).normalize();
        if (!root.equals(directory.getParent()) || symbol.contains("/") || symbol.contains("\\")) {
            throw new IOException("INVALID_ARCHIVE_SYMBOL");
        }
        Files.createDirectories(directory);
        Path file = directory.resolve("price-" + symbol + "-" + hour + ".json");
        try (FileChannel channel = FileChannel.open(file, StandardOpenOption.CREATE, StandardOpenOption.WRITE);
             var lock = channel.lock()) {
            long originalSize = channel.size();
            try {
                channel.position(originalSize);
                ByteBuffer bytes = StandardCharsets.UTF_8.encode((originalSize == 0 ? "" : ",") + values);
                while (bytes.hasRemaining()) channel.write(bytes);
                channel.force(false);
            } catch (IOException failure) {
                channel.truncate(originalSize);
                channel.force(false);
                throw failure;
            }
        }
    }
}
