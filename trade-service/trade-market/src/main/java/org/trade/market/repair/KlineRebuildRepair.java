package org.trade.market.repair;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.trade.market.mapper.KlineRebuildMapper;
import org.trade.market.service.impl.KlineWriter;
import org.trade.market.vo.SaveKlineVO;

/** 即使没有报价归档，也能从现有 M1 双向补齐派生周期；不创建缺失的 M1。 */
@Slf4j
@Component
public class KlineRebuildRepair {
    private final KlineRebuildMapper mapper;
    private final KlineWriter writer;
    private final boolean enabled;
    private String afterSymbol = "";

    public KlineRebuildRepair(KlineRebuildMapper mapper, KlineWriter writer,
                             @Value("${market.kline.repair.enabled:true}") boolean enabled) {
        this.mapper = mapper; this.writer = writer; this.enabled = enabled;
    }

    @Scheduled(fixedDelayString = "${market.kline.repair.interval-ms:60000}", initialDelayString = "${market.kline.repair.initial-delay-ms:15000}")
    public synchronized void repair() {
        if (!enabled) return;
        long end = (System.currentTimeMillis() - 10_000) / 60_000 * 60_000;
        long deadline = System.nanoTime() + 20_000_000_000L;
        try {
            var symbols = mapper.symbols(afterSymbol);
            for (String symbol : symbols) {
                if (System.nanoTime() >= deadline) return;
                afterSymbol = symbol;
                try {
                    mapper.initialize(symbol, end);
                    runDirection(symbol, true, end);
                    if (System.nanoTime() < deadline) runDirection(symbol, false, end);
                } catch (Exception failure) { log.error("K线重建初始化失败 symbol={}", symbol, failure); }
            }
            if (symbols.size() < 20) afterSymbol = "";
        } catch (Exception failure) { log.error("K线重建扫描失败", failure); }
    }

    void runDirection(String symbol, boolean forward, long end) {
        try {
            Long cursor = mapper.cursor(symbol, forward);
            if (cursor == null) throw new IllegalStateException("MISSING_REBUILD_PROGRESS");
            var rows = mapper.minutes(symbol, cursor, end, forward);
            if (rows.isEmpty()) {
                if (!forward) {
                    long now = System.currentTimeMillis();
                    mapper.restartHistory(symbol, cursor, end, now, now + java.time.Duration.ofDays(1).toMillis());
                }
                return;
            }
            var bars = rows.stream().map(row -> new SaveKlineVO(row.getKlineTime(), row.getOpen(),
                row.getHigh().max(row.getOpen()).max(row.getClose()),
                row.getLow().min(row.getOpen()).min(row.getClose()), row.getClose())).toList();
            writer.write(symbol, bars, true);
            long next = rows.get(rows.size() - 1).getKlineTime() + (forward ? 60_000 : 0);
            // 只有整批落库及缓存处理成功才推进；CAS 失败可由另一实例完成，下轮重读进度。
            mapper.advance(symbol, forward, cursor, next);
            log.info("K线重建成功 symbol={} direction={} from={} to={} minutes={}", symbol,
                forward ? "FORWARD" : "BACKWARD", cursor, next, rows.size());
        } catch (Exception failure) {
            log.error("K线重建失败，进度不推进 symbol={} direction={}", symbol, forward, failure);
        }
    }
}
