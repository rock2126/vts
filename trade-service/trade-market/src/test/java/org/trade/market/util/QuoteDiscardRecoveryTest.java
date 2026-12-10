package org.trade.market.util;

import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
import static org.junit.jupiter.api.Assertions.*;

class QuoteDiscardRecoveryTest {
    private final QuoteDiscardRecovery recovery = new QuoteDiscardRecovery();
    private boolean quote(String source, long ts, String bid, String ask) {
        return recovery.confirm("synthetic", source, ts, new BigDecimal(bid), new BigDecimal(ask),
            new BigDecimal("100"), BigDecimal.ONE, new BigDecimal("0.5"));
    }

    @Test void stableSameSourceSequenceRequiresFiveDistinctTicksAndTwoSeconds() {
        for (int i=0; i<4; i++) assertFalse(quote("source-a", 1000+i*500, "102.1", "102.3"));
        assertTrue(quote("source-a", 3000, "102.15", "102.35"));
        assertFalse(quote("source-a", 3500, "102.15", "102.35"));
    }

    @Test void burstAndDuplicateTimestampsCannotImmediatelyRebaseAnOutlier() {
        for (int i=0; i<20; i++) assertFalse(quote("source-a", 1000+i*10, "102", "102.2"));
        for (int i=0; i<20; i++) assertFalse(quote("source-a", 1190, "102", "102.2"));
        assertFalse(quote("source-a", 900, "102", "102.2"));
        assertTrue(quote("source-a", 3000, "102", "102.2"));
    }

    @Test void alternatingSourcesAndUnstablePricesNeverCombineIntoConfirmation() {
        for (int i=0; i<20; i++) assertFalse(quote("source-"+(i%2), 1000+i*500, "102", "102.2"));
        recovery.reset("synthetic");
        for (int i=0; i<20; i++) assertFalse(quote("source-a", 1000+i*500,
            i%2==0 ? "102" : "98", i%2==0 ? "102.2" : "98.2"));
    }

    @Test void staleGapsAndInvalidSpreadsBreakConfirmation() {
        for (int i=0; i<4; i++) assertFalse(quote("source-a", 1000+i*500, "102", "102.2"));
        assertFalse(quote("source-a", 5000, "102", "102.2"));
        assertFalse(quote("source-a", 5500, "102", "104"));
        assertFalse(quote("source-a", 6000, "102", "101"));
        for (int i=0; i<4; i++) assertFalse(quote("source-a", 6500+i*500, "102", "102.2"));
        assertTrue(quote("source-a", 8500, "102", "102.2"));
    }

    @Test void weekendGapWithinRelativeLimitRecoversAfterStableSequence() {
        // 超过 10 倍 threshold (10)，但仍在 25% 合理跳空上限内（如周末跳空/断连重连）
        for (int i=0; i<4; i++) assertFalse(quote("source-a", 1000+i*500, "115.0", "115.2"));
        assertTrue(quote("source-a", 3000, "115.05", "115.25"));
    }

    @Test void extremeJumpsNeverPassMerelyBecauseTheyPersist() {
        for (int i=0; i<30; i++) assertFalse(quote("source-a", 1000+i*500, "200", "200.2"));
        assertFalse(quote("source-a", 16000, "-1", "0"));
    }
}
