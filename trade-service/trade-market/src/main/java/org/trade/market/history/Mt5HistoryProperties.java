package org.trade.market.history;

import org.trade.market.utils.BrokerZone;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;
import java.time.Instant;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import org.trade.market.conf.StaticCacheInfo;

/** Explicit source identity and time semantics; never infer these from a broker name. */
@Data
@Component
@ConfigurationProperties(prefix = "market.kline.mt5-history")
public class Mt5HistoryProperties {
    private boolean enabled;
    private int windowMinutes = 500;
    private int timeoutMillis = 15_000;
    private List<Route> routes = new ArrayList<>();
    private String quoteSourceCode;
    private String from;
    private String timestampZone;
    private String calendarZone;

    /** Explicit routes override discovery; discovered names use the same resolved mapping as live subscriptions. */
    public List<Route> resolvedRoutes() {
        if (!routes.isEmpty() || !enabled || quoteSourceCode == null || quoteSourceCode.isBlank()) return List.copyOf(routes);
        Map<String, Route> resolved = new TreeMap<>();
        String prefix = quoteSourceCode + "-";
        var catalog = StaticCacheInfo.quoteSourceSymbolsMap.get(quoteSourceCode);
        if (catalog == null || catalog.isEmpty()) return List.of();
        StaticCacheInfo.subscribeSymbolMap.forEach((key, symbols) -> {
            if (!key.startsWith(prefix)) return;
            String sourceSymbol = key.substring(prefix.length());
            if (!catalog.contains(sourceSymbol)) return;
            for (String symbol : symbols) {
                Route route = new Route(); route.setSymbol(symbol); route.setQuoteSourceCode(quoteSourceCode);
                route.setSourceSymbol(sourceSymbol); route.setFrom(from); route.setTimestampZone(timestampZone);
                route.setCalendarZone(calendarZone);
                Route previous = resolved.putIfAbsent(symbol, route);
                if (previous != null && !previous.getSourceSymbol().equals(sourceSymbol))
                    throw new IllegalArgumentException("AMBIGUOUS_HISTORY_SYMBOL_MAPPING");
            }
        });
        return List.copyOf(resolved.values());
    }

    @Data
    public static class Route {
        private String symbol;
        private String quoteSourceCode;
        private String sourceSymbol;
        private String timestampZone;
        private String calendarZone;
        private String from;

        public long start() { return Instant.parse(from).toEpochMilli(); }
        public String identity() {
            validate();
            return quoteSourceCode + "|" + sourceSymbol + "|" + timestampZone + "|" + calendarZone + "|" + from;
        }
        public void validate() {
            if (symbol == null || symbol.isBlank() || symbol.length() > 64 || quoteSourceCode == null || quoteSourceCode.isBlank()
                    || sourceSymbol == null || sourceSymbol.isBlank() || sourceSymbol.length() > 31
                    || timestampZone == null || calendarZone == null || from == null)
                throw new IllegalArgumentException("INCOMPLETE_MT5_HISTORY_ROUTE");
            BrokerZone.resolve(timestampZone); BrokerZone.resolve(calendarZone);
            if (start() < 0 || start() % 60_000 != 0) throw new IllegalArgumentException("INVALID_HISTORY_START");
        }
    }

    public Route route(String symbol) {
        Route result = null;
        for (Route route : resolvedRoutes()) if (symbol.equals(route.getSymbol())) {
            route.validate();
            if (result != null) throw new IllegalArgumentException("DUPLICATE_HISTORY_SYMBOL");
            result = route;
        }
        return result;
    }
    public void validate() {
        if (windowMinutes < 1 || windowMinutes > 500 || timeoutMillis < 1000 || timeoutMillis > 30_000)
            throw new IllegalArgumentException("INVALID_HISTORY_LIMITS");
        for (Route route : resolvedRoutes()) route(route.getSymbol());
    }
}
