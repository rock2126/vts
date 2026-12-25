package org.trade.market.repair;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.trade.market.mapper.KlineArchiveMapper;
import org.trade.market.service.impl.KlineWriter;
import java.io.IOException;
import java.nio.file.*;
import java.util.*;

/** 每轮追查最近文件并向历史反扫；两个方向各自失败停止，不互相占用处理预算。 */
@Slf4j
@Component
public class KlineArchiveRepair {
    private final KlineWriter writer;
    private final KlineArchiveMapper receipts;
    @Value("${market.quotes.required-quote-source:}")
    private String requiredQuoteSource = "";

    private final PriceArchiveReader reader = new PriceArchiveReader();
    private final Path root;
    private final boolean enabled;
    private final int filesPerDirection;
    private final long recheckMillis;
    private final long maxBytes;
    private int symbolCursor;

    public KlineArchiveRepair(KlineWriter writer, KlineArchiveMapper receipts,
        @Value("${market.kline.repair.enabled:true}") boolean enabled,
        @Value("${market.kline.price-root:/price}") String root,
        @Value("${market.kline.repair.files-per-direction:2}") int filesPerDirection,
        @Value("${market.kline.repair.recheck-hours:24}") int recheckHours,
        @Value("${market.kline.repair.max-file-bytes:67108864}") long maxBytes) {
        if (filesPerDirection < 1 || filesPerDirection > 24 || recheckHours < 1
            || maxBytes < 1 || maxBytes >= Integer.MAX_VALUE) throw new IllegalArgumentException("INVALID_REPAIR_CONFIG");
        this.writer = writer; this.receipts = receipts; this.enabled = enabled;
        this.root = Path.of(root).toAbsolutePath().normalize(); this.filesPerDirection = filesPerDirection;
        this.recheckMillis = recheckHours * 3_600_000L; this.maxBytes = maxBytes;
    }

    @Scheduled(fixedDelayString = "${market.kline.repair.interval-ms:60000}", initialDelayString = "${market.kline.repair.initial-delay-ms:15000}")
    public synchronized void repair() {
        if (!enabled || !Files.isDirectory(root)) return;
        long now = System.currentTimeMillis();
        // 给每 5 秒一次的归档写盘留 10 秒，排除未闭合分钟。
        long end = (now - 10_000) / 60_000 * 60_000;
        try (var directories = Files.list(root)) {
            List<Path> symbols = directories.filter(path -> Files.isDirectory(path, LinkOption.NOFOLLOW_LINKS)).sorted().toList();
            if (symbols.isEmpty()) return;
            long deadline = System.nanoTime() + 20_000_000_000L;
            for (int visited = 0; visited < symbols.size() && System.nanoTime() < deadline; visited++) {
                Path directory = symbols.get(Math.floorMod(symbolCursor++, symbols.size()));
                try { repairSymbol(directory, end, now, deadline); }
                catch (Exception failure) { log.error("归档修复失败，保留未确认文件 symbol={}", directory.getFileName(), failure); }
            }
        } catch (IOException failure) { log.error("无法扫描报价归档", failure); }
    }

    private void repairSymbol(Path directory, long end, long now, long deadline) throws IOException {
        String symbol = directory.getFileName().toString();
        List<Archive> files = new ArrayList<>();
        String prefix = "price-" + symbol + "-";
        try (var paths = Files.list(directory)) {
            for (Path path : paths.filter(p -> Files.isRegularFile(p, LinkOption.NOFOLLOW_LINKS)).toList()) {
                String name = path.getFileName().toString();
                if (!name.startsWith(prefix) || !name.endsWith(".json")) continue;
                try {
                    long hour = Long.parseLong(name.substring(prefix.length(), name.length() - 5));
                    if (hour >= 0 && hour % 3_600_000 == 0 && hour < end) files.add(new Archive(path, hour));
                } catch (NumberFormatException ignored) { log.warn("跳过非法归档文件名 {}", name); }
            }
        }
        if (files.isEmpty()) return;
        Map<Long, KlineArchiveMapper.Receipt> doneByHour = new HashMap<>();
        List<KlineArchiveMapper.Receipt> loaded = receipts.listReceipts(symbol, now - recheckMillis);
        if (loaded != null) {
            for (KlineArchiveMapper.Receipt receipt : loaded) {
                doneByHour.put(receipt.getHour(), receipt);
            }
        }
        files.sort(Comparator.comparingLong(Archive::hour));
        long recentStart = end / 3_600_000 * 3_600_000 - 3_600_000;
        // 追新从较旧文件向现在；历史从较新文件向过去。回执逐文件持久化，缺文件不伪造空柱。
        process(symbol, files.stream().filter(f -> f.hour >= recentStart).toList(), doneByHour, end, now, deadline);
        List<Archive> history = new ArrayList<>(files.stream().filter(f -> f.hour < recentStart).toList());
        Collections.reverse(history);
        process(symbol, history, doneByHour, end, now, deadline);
    }

    private void process(String symbol, List<Archive> files, Map<Long, KlineArchiveMapper.Receipt> doneByHour,
                         long end, long now, long deadline) {
        int processed = 0;
        for (Archive file : files) {
            if (processed >= filesPerDirection || System.nanoTime() >= deadline) break;
            try {
                long closedUntil = Math.min(end, file.hour + 3_600_000);
                long size = Files.size(file.path), modified = Files.getLastModifiedTime(file.path).toMillis();
                KlineArchiveMapper.Receipt done = doneByHour.get(file.hour);
                if (done != null && done.getSize() == size && done.getModified() == modified
                    && done.getClosedUntil() >= closedUntil) continue;
                PriceArchiveReader.Snapshot snapshot = reader.read(file.path, file.hour, closedUntil, maxBytes, requiredQuoteSource);
                writer.write(symbol, snapshot.bars(), true);
                receipts.acknowledge(symbol, file.hour, snapshot.size(), snapshot.modified(), closedUntil, now);
                doneByHour.put(file.hour, new KlineArchiveMapper.Receipt(file.hour, snapshot.size(), snapshot.modified(), closedUntil));
                processed++;
                log.info("归档K线修复成功 symbol={} hour={} minutes={}", symbol, file.hour, snapshot.bars().size());
            } catch (Exception failure) {
                log.error("归档修复窗口失败，下轮从该文件重试 symbol={} hour={}", symbol, file.hour, failure);
                break;
            }
        }
    }

    private record Archive(Path path, long hour) { }
}
