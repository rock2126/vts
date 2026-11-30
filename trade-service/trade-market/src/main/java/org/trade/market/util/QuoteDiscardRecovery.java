package org.trade.market.util;

import java.math.BigDecimal;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicBoolean;

/** Confirms a bounded, stable new price regime; a timeout alone never admits a discarded quote. */
public final class QuoteDiscardRecovery {
    private static final int MIN_QUOTES = 5;
    private static final long MIN_DURATION_MS = 2_000;
    private static final long MAX_GAP_MS = 2_000;
    private static final long MAX_WINDOW_MS = 10_000;
    private static final BigDecimal MAX_JUMP_MULTIPLIER = BigDecimal.TEN;
    private final ConcurrentHashMap<String, Candidate> candidates = new ConcurrentHashMap<>();

    public void reset(String symbol) {
        candidates.remove(symbol);
    }

    public boolean confirm(String symbol, String source, long timestamp, BigDecimal bid, BigDecimal ask,
                           BigDecimal baseline, BigDecimal threshold, BigDecimal maxSpread) {
        if (source == null || source.isBlank() || bid.signum() <= 0 || ask.compareTo(bid) < 0
            || threshold.signum() <= 0 || maxSpread == null || maxSpread.signum() <= 0
            || ask.subtract(bid).compareTo(maxSpread) > 0
            || bid.subtract(baseline).abs().compareTo(threshold.multiply(MAX_JUMP_MULTIPLIER)) > 0) {
            reset(symbol);
            return false;
        }
        AtomicBoolean confirmed = new AtomicBoolean();
        candidates.compute(symbol, (ignored, previous) -> {
            if (previous != null && previous.matches(source, baseline, threshold, maxSpread)
                && timestamp <= previous.last) return previous; // Duplicate/out-of-order ticks cannot confirm recovery.
            if (previous == null || !previous.matches(source, baseline, threshold, maxSpread)
                || timestamp - previous.last > MAX_GAP_MS || timestamp - previous.first > MAX_WINDOW_MS
                || previous.maxBid.max(bid).subtract(previous.minBid.min(bid)).compareTo(threshold) > 0
                || previous.maxAsk.max(ask).subtract(previous.minAsk.min(ask)).compareTo(threshold) > 0) {
                return new Candidate(source, baseline, threshold, maxSpread, timestamp, timestamp, 1, bid, bid, ask, ask);
            }
            int count = previous.count + 1;
            if (count >= MIN_QUOTES && timestamp - previous.first >= MIN_DURATION_MS) {
                confirmed.set(true);
                return null;
            }
            return new Candidate(source, baseline, threshold, maxSpread, previous.first, timestamp, count,
                previous.minBid.min(bid), previous.maxBid.max(bid), previous.minAsk.min(ask), previous.maxAsk.max(ask));
        });
        return confirmed.get();
    }

    private record Candidate(String source, BigDecimal baseline, BigDecimal threshold, BigDecimal maxSpread,
                             long first, long last, int count, BigDecimal minBid, BigDecimal maxBid,
                             BigDecimal minAsk, BigDecimal maxAsk) {
        boolean matches(String source, BigDecimal baseline, BigDecimal threshold, BigDecimal maxSpread) {
            return this.source.equals(source) && this.baseline.compareTo(baseline) == 0
                && this.threshold.compareTo(threshold) == 0 && this.maxSpread.compareTo(maxSpread) == 0;
        }
    }
}
