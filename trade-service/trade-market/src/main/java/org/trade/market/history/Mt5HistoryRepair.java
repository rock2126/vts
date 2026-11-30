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
    private int nextRoute;

    public Mt5HistoryRepair(Mt5HistoryProperties properties, Mt5HistorySource source, KlineHistoryMapper mapper, KlineWriter writer) {
        this.properties = properties; this.source = source; this.mapper = mapper; this.writer = writer;
    }

    @Scheduled(fixedDelayString = "${market.kline.mt5-history.interval-ms:1000}",
        initialDelayString = "${market.kline.mt5-history.initial-delay-ms:30000}")
    public synchronized void repair() {
        if (!properties.isEnabled()) return;
        java.util.List<Mt5HistoryProperties.Route> routes;
        try { properties.validate(); routes = properties.resolvedRoutes(); }
        catch (IllegalArgumentException failure) {
            log.error("MT5历史配置未就绪 error={}", errorCode(failure));
            return;
        }
        if (routes.isEmpty()) return;
        var route = routes.get(Math.floorMod(nextRoute++, routes.size()));
        long end = (System.currentTimeMillis() - 10_000) / 60_000 * 60_000;
        try {
            if (route.start() >= end) return;
            String identity = source.identity(route);
            mapper.initialize(route.getSymbol(), identity, route.start(), end, route.getCalendarZone());
            // Independent directions: a failed recent request does not block historical progress.
            runDirection(route, identity, true, end);
            runDirection(route, identity, false, end);
            writer.refreshHistoryCaches(route.getSymbol());
        } catch (Exception failure) {
            log.error("MT5历史修复失败 symbol={} error={}", route.getSymbol(), errorCode(failure));
        }
    }

    private static String errorCode(Exception failure) {
        String message = failure.getMessage();
        return message != null && message.matches("[A-Z0-9_]{1,100}") ? message : failure.getClass().getSimpleName();
    }

    void runDirection(Mt5HistoryProperties.Route route, String identity, boolean forward, long end) {
        try {
            HistoryProgress progress = mapper.progress(route.getSymbol());
            if (progress == null || !identity.equals(progress.getSourceIdentity()) || progress.getStartTime() != route.start())
                throw new IllegalStateException("HISTORY_SOURCE_CHANGED_REQUIRES_NEW_PLAN");
            long cursor = forward ? progress.getForwardCursor() : progress.getBackwardCursor();
            long window = properties.getWindowMinutes() * 60_000L;
            long from = forward ? cursor : Math.max(progress.getStartTime(), cursor - window);
            long to = forward ? Math.min(end, cursor + window) : cursor;
            if (from >= to) return;
            var result = source.fetch(route, from, to, properties.getTimeoutMillis());
            if (!identity.equals(result.sourceIdentity()) || result.from() != from || result.to() != to)
                throw new IllegalStateException("HISTORY_RESULT_MISMATCH");
            writer.writeHistory(route, result, forward);
            log.info("MT5历史窗口完成 symbol={} direction={} from={} to={} bars={}", route.getSymbol(),
                forward ? "FORWARD" : "BACKWARD", from, to, result.bars().size());
        } catch (Exception failure) {
            if (failure instanceof InterruptedException) Thread.currentThread().interrupt();
            log.error("MT5历史窗口失败，保留进度 symbol={} direction={} error={}", route.getSymbol(),
                forward ? "FORWARD" : "BACKWARD", errorCode(failure));
        }
    }
}
