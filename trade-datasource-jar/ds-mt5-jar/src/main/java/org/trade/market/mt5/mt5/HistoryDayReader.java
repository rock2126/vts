package org.trade.market.mt5.mt5;

import java.time.LocalDate;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;

/** A fresh read-only session per day: a timed-out reply can never complete another request. */
public final class HistoryDayReader {
    private HistoryDayReader() {}

    public static List<Bar> read(long login, String password, String host, int port,
                                 String symbol, LocalDate date, int timeoutMillis) throws Exception {
        if (timeoutMillis < 1000 || timeoutMillis > 30_000 || date.getYear() < 1970 || date.getYear() > 2097
                || symbol == null || symbol.isBlank() || symbol.length() > 31 || symbol.indexOf('\0') >= 0)
            throw new IllegalArgumentException("INVALID_HISTORY_REQUEST");
        MT5API api = new MT5API(login, password, host, port);
        api.ConnectTimeout = timeoutMillis;
        api.ProcessEventsIn = ProcessEvents.SingleThread;
        CompletableFuture<List<Bar>> response = new CompletableFuture<>();
        api.OnQuoteHistory.addListener((sender, event) -> {
            if (!symbol.equals(event.Symbol)) {
                response.completeExceptionally(new IllegalStateException("HISTORY_SYMBOL_MISMATCH"));
            } else {
                response.complete(event.Bars.stream().map(Bar::clone).toList());
            }
        });
        try {
            // Do not use Connect()'s access-point fallback: this read must have a bounded login attempt.
            api.Connector.go(timeoutMillis, host, port);
            api.RequestQuoteHistoryDay(symbol, date.getYear(), date.getMonthValue(), date.getDayOfMonth());
            return response.get(timeoutMillis, TimeUnit.MILLISECONDS);
        } finally {
            api.Connector.stop();
            if (api.Connection != null) api.Connection.Close();
            api.Disconnect();
        }
    }
}
