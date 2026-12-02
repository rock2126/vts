package org.trade.market.history;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.scheduling.annotation.Scheduled;
import org.trade.market.mapper.KlineHistoryMapper;
import org.trade.market.service.impl.KlineWriter;

/** One persistent anchor, two independent half-open interval cursors, successful windows only. */
@Slf4j
@Component
public class Mt5HistoryRepair {
    private final Mt5HistoryProperties properties;
    private final Mt5HistorySource source;
    private final KlineHistoryMapper mapper;
    private final KlineWriter writer;
    private record BlockedWindow(long cursor, String identity, long retryAfter) {}
    private final java.util.concurrent.ConcurrentMap<String, BlockedWindow> ambiguousWindows =
        new java.util.concurrent.ConcurrentHashMap<>();
    private int recentRoute;
    private int pastRoute;

    public Mt5HistoryRepair(Mt5HistoryProperties properties, Mt5HistorySource source, KlineHistoryMapper mapper, KlineWriter writer) {
        this.properties = properties; this.source = source; this.mapper = mapper; this.writer = writer;
    }

    @Scheduled(fixedDelayString = "${market.kline.mt5-history.interval-ms:1000}",
        initialDelayString = "${market.kline.mt5-history.initial-delay-ms:30000}")
    public void repair() { repairNext(false, pastRoute++); }

    // 追新与回补独立轮转，旧窗口的写入和重建不会阻塞新收盘柱的校准。
    @Scheduled(fixedDelayString = "${market.kline.mt5-history.recent-interval-ms:250}",
        initialDelayString = "${market.kline.mt5-history.initial-delay-ms:30000}")
    public void repairRecent() { repairNext(true, recentRoute++); }

    private void repairNext(boolean forward, int index) {
        if (!properties.isEnabled()) return;
        java.util.List<Mt5HistoryProperties.Route> routes;
        try { properties.validate(); routes = properties.resolvedRoutes(); }
        catch (IllegalArgumentException failure) {
            log.error("MT5历史配置未就绪 error={}", errorCode(failure));
            return;
        }
        if (routes.isEmpty()) return;
        var route = routes.get(Math.floorMod(index, routes.size()));
        long end = (System.currentTimeMillis() - 10_000) / 60_000 * 60_000;
        try {
            if (route.start() >= end) return;
            String identity = source.identity(route);
            if (mapper.progress(route.getSymbol()) == null)
                mapper.initialize(route.getSymbol(), identity, route.start(), end, route.getCalendarZone());
            runDirection(route, identity, forward, end);
            if (forward) writer.refreshHistoryCaches(route.getSymbol());
        } catch (Exception failure) {
            log.error("MT5历史修复失败 symbol={} error={}", route.getSymbol(), errorCode(failure));
        }
    }

    private static String errorCode(Exception failure) {
        if (failure instanceof java.util.concurrent.ExecutionException && failure.getCause() instanceof Exception cause)
            failure = cause;
        String message = failure.getMessage();
        return message != null && message.matches("[A-Z0-9_]{1,100}") ? message : failure.getClass().getSimpleName();
    }

    void runDirection(Mt5HistoryProperties.Route route, String identity, boolean forward, long end) {
        String key = route.getSymbol() + (forward ? "/forward" : "/backward");
        long cursor = -1;
        try {
            HistoryProgress progress = mapper.progress(route.getSymbol());
            if (progress == null || !identity.equals(progress.getSourceIdentity()) || progress.getStartTime() != route.start())
                throw new IllegalStateException("HISTORY_SOURCE_CHANGED_REQUIRES_NEW_PLAN");
            cursor = forward ? progress.getForwardCursor() : progress.getBackwardCursor();
            BlockedWindow blocked = ambiguousWindows.get(key);
            if (blocked != null && blocked.cursor() == cursor && blocked.identity().equals(identity)
                    && System.currentTimeMillis() < blocked.retryAfter()) return;
            ambiguousWindows.remove(key);
            long window = properties.getWindowMinutes() * 60_000L;
            long from = forward ? cursor : Math.max(progress.getStartTime(), cursor - window);
            long to = forward ? Math.min(end, cursor + window) : cursor;
            if (from >= to) return;
            // 单次请求限定一个券商交易日，较早日期读取失败也不会阻止最近日期先完成校准。
            var day = HistoryCalendar.bucket(forward ? from : to - 1, "1day", route.getTimestampZone());
            if (forward) to = Math.min(to, day.end());
            else from = Math.max(from, day.start());
            var result = source.fetch(route, from, to, properties.getTimeoutMillis());
            if (!identity.equals(result.sourceIdentity()) || result.from() != from || result.to() != to)
                throw new IllegalStateException("HISTORY_RESULT_MISMATCH");
            writer.writeHistory(route, result, forward);
            log.info("MT5历史窗口完成 symbol={} direction={} from={} to={} bars={}", route.getSymbol(),
                forward ? "FORWARD" : "BACKWARD", from, to, result.bars().size());
        } catch (Exception failure) {
            if (failure instanceof InterruptedException) Thread.currentThread().interrupt();
            String code = errorCode(failure);
            if ("AMBIGUOUS_HISTORY_TIMESTAMP".equals(code)) {
                ambiguousWindows.put(key, new BlockedWindow(cursor, identity, System.currentTimeMillis() + 1_800_000));
            } else if ("KLINE_WRITE_BUSY".equals(code)) {
                log.warn("K线写锁被占用，下轮从原游标重试 symbol={} direction={} cursor={}", route.getSymbol(),
                    forward ? "FORWARD" : "BACKWARD", cursor);
                return;
            }
            log.error("MT5历史窗口失败，保留进度 symbol={} direction={} cursor={} error={}", route.getSymbol(),
                forward ? "FORWARD" : "BACKWARD", cursor, code);
        }
    }
}
