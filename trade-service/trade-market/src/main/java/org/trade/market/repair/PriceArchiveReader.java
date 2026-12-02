package org.trade.market.repair;

import com.alibaba.fastjson2.JSON;
import org.trade.market.util.MinuteBars;
import org.trade.market.vo.SaveKlineVO;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.*;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.*;

/** 读取 VTS 原生报价归档。只使用 NORMAL 报价，时间采用已接收的 UTC 毫秒。 */
public class PriceArchiveReader {
    public record Snapshot(long size, long modified, long closedUntil, List<SaveKlineVO> bars) { }

    public Snapshot read(Path file, long hour, long closedUntil, long maxBytes) throws IOException {
        return read(file, hour, closedUntil, maxBytes, "");
    }

    public Snapshot read(Path file, long hour, long closedUntil, long maxBytes, String requiredQuoteSource) throws IOException {
        BasicFileAttributes before = Files.readAttributes(file, BasicFileAttributes.class);
        if (!before.isRegularFile() || before.size() > maxBytes) throw new IOException("ARCHIVE_TOO_LARGE_OR_INVALID");
        // 有界读取，避免文件在 stat 后增长绕过限制。
        byte[] bytes;
        try (var input = Files.newInputStream(file)) { bytes = input.readNBytes(Math.toIntExact(maxBytes + 1)); }
        if (bytes.length > maxBytes) throw new IOException("ARCHIVE_TOO_LARGE");
        String content = new String(bytes, java.nio.charset.StandardCharsets.UTF_8);
        BasicFileAttributes after = Files.readAttributes(file, BasicFileAttributes.class);
        if (before.size() != after.size() || !before.lastModifiedTime().equals(after.lastModifiedTime())) {
            throw new IOException("ARCHIVE_CHANGED_DURING_READ");
        }
        // 文件格式是逗号分隔的 JSON 字符串，没有外层 []。截断或非法记录整批拒绝。
        List<String> records;
        try { records = JSON.parseArray("[" + content + "]", String.class); }
        catch (RuntimeException invalid) { throw new IOException("INVALID_ARCHIVE_JSON", invalid); }
        TreeMap<Long, List<Tick>> minutes = new TreeMap<>();
        for (String record : records) {
            String[] fields = record.split(",", -1);
            if (fields.length != 7) throw new IOException("INVALID_ARCHIVE_RECORD");
            long timestamp;
            try { timestamp = Long.parseLong(fields[0]); }
            catch (NumberFormatException invalid) { throw new IOException("INVALID_ARCHIVE_TIME", invalid); }
            if (timestamp < hour || timestamp >= hour + 3_600_000) throw new IOException("ARCHIVE_TIME_OUT_OF_RANGE");
            if (!"NORMAL".equals(fields[6]) || timestamp >= closedUntil) continue;
            if (!requiredQuoteSource.isEmpty() && !requiredQuoteSource.equals(fields[3])) continue;
            long minute = timestamp / 60_000 * 60_000;
            try {
                BigDecimal bid = new BigDecimal(fields[1]);
                if (bid.signum() <= 0) throw new NumberFormatException();
                minutes.computeIfAbsent(minute, ignored -> new ArrayList<>()).add(new Tick(timestamp, bid));
            } catch (NumberFormatException invalid) { throw new IOException("INVALID_ARCHIVE_PRICE", invalid); }
        }
        List<SaveKlineVO> bars = new ArrayList<>();
        for (var minute : minutes.entrySet()) {
            minute.getValue().sort(Comparator.comparingLong(Tick::time));
            var ticks = minute.getValue();
            var bar = MinuteBars.aggregate(minute.getKey(), ticks.stream().map(Tick::bid).toList());
            bar.setFirstTick(ticks.get(0).time());
            bar.setLastTick(ticks.get(ticks.size() - 1).time());
            bars.add(bar);
        }
        return new Snapshot(before.size(), before.lastModifiedTime().toMillis(), closedUntil, bars);
    }

    private record Tick(long time, BigDecimal bid) { }
}
