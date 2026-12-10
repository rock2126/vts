package org.trade.market.util;

import java.math.BigDecimal;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * 连续丢弃后的基准恢复，仅供显式启用此功能的品种使用。
 * 同一品种、同一行情源至少5条不同接收时间的报价，持续不少于2秒，才允许恢复。
 * 相邻报价间隔不得超过2秒，确认窗口最长10秒；买价、卖价各自的波动区间不得超过丢弃阈值。
 * 点差不得超过单独配置的恢复点差上限，距旧买价不得超过 max(丢弃阈值×10, 旧买价×25%)，
 * 以便周末开盘/停服重连后的合理跳空能够自动恢复，同时继续拦截极端异常报价。
 * 换源、旧基准或阈值变化、异常点差都会重新确认；单纯等待超时不会放行报价。
 * 本类接收的阈值已经从点数换算成价格金额，与买价、卖价使用同一单位。
 */
public final class QuoteDiscardRecovery {
    private static final int MIN_QUOTES = 5;
    private static final long MIN_DURATION_MS = 2_000;
    private static final long MAX_GAP_MS = 2_000;
    private static final long MAX_WINDOW_MS = 10_000;
    private static final BigDecimal MAX_JUMP_MULTIPLIER = BigDecimal.TEN;
    private static final BigDecimal MAX_RELATIVE_JUMP = new BigDecimal("0.25");
    private final ConcurrentHashMap<String, Candidate> candidates = new ConcurrentHashMap<>();

    public void reset(String symbol) {
        candidates.remove(symbol);
    }

    public boolean confirm(String symbol, String source, long timestamp, BigDecimal bid, BigDecimal ask,
                           BigDecimal baseline, BigDecimal threshold, BigDecimal maxSpread) {
        if (source == null || source.isBlank() || bid.signum() <= 0 || ask.compareTo(bid) < 0
            || baseline == null || baseline.signum() <= 0
            || threshold.signum() <= 0 || maxSpread == null || maxSpread.signum() <= 0
            || ask.subtract(bid).compareTo(maxSpread) > 0) {
            reset(symbol);
            return false;
        }
        BigDecimal maxJump = threshold.multiply(MAX_JUMP_MULTIPLIER)
            .max(baseline.abs().multiply(MAX_RELATIVE_JUMP));
        if (bid.subtract(baseline).abs().compareTo(maxJump) > 0) {
            reset(symbol);
            return false;
        }
        AtomicBoolean confirmed = new AtomicBoolean();
        candidates.compute(symbol, (ignored, previous) -> {
            if (previous != null && previous.matches(source, baseline, threshold, maxSpread)
                && timestamp <= previous.last) return previous; // 重复或乱序报价不累计确认次数。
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
