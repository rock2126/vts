package org.trade.market.repair;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.trade.market.util.MinuteBars;
import org.trade.market.utils.KlineUtil;
import org.trade.market.vo.SaveKlineVO;
import org.trade.market.mapper.KlineArchiveMapper;
import org.trade.market.service.impl.KlineWriter;
import java.nio.file.*;
import java.io.IOException;
import java.time.Instant;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class KlineRepairTest {
    @TempDir Path root;

    @Test void openAndExtremaComeFromThisMinute() {
        SaveKlineVO bar = MinuteBars.aggregate(60_000, List.of("105", "100", "110", "102"));
        assertEquals("105", bar.getOpen().toPlainString());
        assertEquals("110", bar.getHigh().toPlainString());
        assertEquals("100", bar.getLow().toPlainString());
        assertEquals("102", bar.getClose().toPlainString());
        assertThrows(IllegalArgumentException.class, () -> MinuteBars.aggregate(60_001, List.of("1")));
        assertThrows(IllegalArgumentException.class, () -> MinuteBars.aggregate(60_000, List.of("0")));
    }

    @Test void legacyWeekAndLeapMonthDoNotDependOnHostTimezone() {
        TimeZone original = TimeZone.getDefault();
        try {
            for (String zone : List.of("Asia/Shanghai", "America/New_York", "UTC")) {
                TimeZone.setDefault(TimeZone.getTimeZone(zone));
                long time = Instant.parse("2024-02-29T15:59:00Z").toEpochMilli();
                long month = KlineUtil.convertKlineTypeTime(time, "1mon");
                assertEquals(Instant.parse("2024-01-31T16:00:00Z").toEpochMilli(), month);
                assertEquals(Instant.parse("2024-02-29T16:00:00Z").toEpochMilli(), KlineUtil.nextKlineTypeTime(month, "1mon"));
                assertEquals(Instant.parse("2024-02-24T16:00:00Z").toEpochMilli(), KlineUtil.convertKlineTypeTime(time, "1week"));
            }
        } finally { TimeZone.setDefault(original); }
    }

    @Test void archiveSortsTicksFiltersRejectedPricesAndExcludesOpenMinute() throws Exception {
        Path file = root.resolve("prices.json");
        Files.writeString(file, tick(62_000, "12", "NORMAL") + "," + tick(61_000, "10", "NORMAL")
            + "," + tick(63_000, "999", "DISCARD") + "," + tick(120_000, "20", "NORMAL"));
        var snapshot = new PriceArchiveReader().read(file, 0, 120_000, 4096);
        assertEquals(1, snapshot.bars().size());
        SaveKlineVO bar = snapshot.bars().get(0);
        assertEquals("10", bar.getOpen().toPlainString());
        assertEquals("12", bar.getClose().toPlainString());
        assertEquals("12", bar.getHigh().toPlainString());
    }

    @Test void missingTruncatedOversizeAndWrongHourArchivesFailWithoutInventingBars() throws Exception {
        PriceArchiveReader reader = new PriceArchiveReader();
        Path file = root.resolve("prices.json");
        assertThrows(IOException.class, () -> reader.read(file, 0, 120_000, 4096));
        Files.writeString(file, "\"60000,1");
        assertThrows(IOException.class, () -> reader.read(file, 0, 120_000, 4096));
        Files.writeString(file, tick(60_000, "10", "NORMAL"));
        assertThrows(IOException.class, () -> reader.read(file, 0, 120_000, 2));
        assertThrows(IOException.class, () -> reader.read(file, 3_600_000, 7_200_000, 4096));
    }

    @Test void emptyAndRejectedOnlyArchivesDoNotCreateFlatCandles() throws Exception {
        Path file = root.resolve("prices.json");
        Files.writeString(file, tick(60_000, "999", "DISCARD"));
        assertTrue(new PriceArchiveReader().read(file, 0, 120_000, 4096).bars().isEmpty());
        Files.writeString(file, "");
        assertTrue(new PriceArchiveReader().read(file, 0, 120_000, 4096).bars().isEmpty());
    }

    @Test void failedRecentWindowKeepsReceiptPendingAndHistoricalLaneStillRuns() throws Exception {
        long hour = System.currentTimeMillis() / 3_600_000 * 3_600_000;
        archive("XAU-USD", hour - 3_600_000);
        archive("XAU-USD", hour - 5 * 3_600_000);
        KlineWriter writer = mock(KlineWriter.class);
        KlineArchiveMapper receipts = mock(KlineArchiveMapper.class);
        doThrow(new IllegalStateException("database down")).doNothing().when(writer).write(eq("XAU-USD"), anyList(), eq(true));
        KlineArchiveRepair repair = new KlineArchiveRepair(writer, receipts, true, root.toString(), 2, 24, 4096);
        repair.repair();
        verify(receipts, never()).acknowledge(eq("XAU-USD"), eq(hour - 3_600_000), anyLong(), anyLong(), anyLong(), anyLong());
        verify(receipts).acknowledge(eq("XAU-USD"), eq(hour - 5 * 3_600_000), anyLong(), anyLong(), anyLong(), anyLong());
        repair.repair();
        verify(receipts).acknowledge(eq("XAU-USD"), eq(hour - 3_600_000), anyLong(), anyLong(), anyLong(), anyLong());
    }

    @Test void persistedReceiptsSurviveSchedulerRecreationAndBatchLoadPerSymbol() throws Exception {
        long baseHour = System.currentTimeMillis() / 3_600_000 * 3_600_000;
        long recentHour = baseHour - 3_600_000;
        long histHour1 = baseHour - 5 * 3_600_000;
        long histHour2 = baseHour - 6 * 3_600_000;
        archive("EURUSD", recentHour);
        archive("EURUSD", histHour1);
        archive("EURUSD", histHour2);
        List<KlineArchiveMapper.Receipt> existing = new ArrayList<>();
        for (long h : List.of(recentHour, histHour1, histHour2)) {
            Path p = root.resolve("EURUSD").resolve("price-EURUSD-" + h + ".json");
            existing.add(new KlineArchiveMapper.Receipt(h, Files.size(p), Files.getLastModifiedTime(p).toMillis(), h + 3_600_000));
        }
        KlineWriter writer = mock(KlineWriter.class);
        KlineArchiveMapper receipts = mock(KlineArchiveMapper.class);
        when(receipts.listReceipts(eq("EURUSD"), anyLong())).thenReturn(existing);
        new KlineArchiveRepair(writer, receipts, true, root.toString(), 2, 24, 4096).repair();
        verifyNoInteractions(writer);
        verify(receipts, times(1)).listReceipts(eq("EURUSD"), anyLong());
        verify(receipts, never()).isDone(anyString(), anyLong(), anyLong(), anyLong(), anyLong(), anyLong());

        // Modifying one file causes only that file to be replayed while reusing the single batch load.
        Path modifiedFile = root.resolve("EURUSD").resolve("price-EURUSD-" + histHour1 + ".json");
        Files.writeString(modifiedFile, tick(histHour1 + 60_000, "10", "NORMAL") + "," + tick(histHour1 + 120_000, "11", "NORMAL"));
        new KlineArchiveRepair(writer, receipts, true, root.toString(), 2, 24, 4096).repair();
        verify(writer, times(1)).write(eq("EURUSD"), anyList(), eq(true));
        verify(receipts, times(1)).acknowledge(eq("EURUSD"), eq(histHour1), anyLong(), anyLong(), eq(histHour1 + 3_600_000), anyLong());
    }

    @Test void brokerOnlyArchiveIgnoresFallbackTicksInTheSameMinute() throws IOException {
        Path file = root.resolve("mixed.json");
        Files.writeString(file, tick(60001, "100", "NORMAL").replace("source", "onezero1") + ","
            + tick(60002, "10", "NORMAL").replace("source", "mt51"));
        var bars = new PriceArchiveReader().read(file, 0, 120000, 4096, "mt51").bars();
        assertEquals(1, bars.size());
        assertEquals(new java.math.BigDecimal("10"), bars.get(0).getHigh());
    }

    private void archive(String symbol, long hour) throws IOException {
        Path directory = Files.createDirectories(root.resolve(symbol));
        Files.writeString(directory.resolve("price-" + symbol + "-" + hour + ".json"), tick(hour + 60_000, "10", "NORMAL"));
    }

    private static String tick(long time, String price, String status) {
        return "\"" + time + "," + price + ",11,source,symbol," + time + "," + status + "\"";
    }
}
