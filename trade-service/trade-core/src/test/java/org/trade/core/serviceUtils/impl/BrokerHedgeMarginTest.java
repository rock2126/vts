package org.trade.core.serviceUtils.impl;

import java.math.BigDecimal;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;

class BrokerHedgeMarginTest {
    @Test
    void onlyUncoveredVolumeRequiresMargin() {
        assertMargin(0, 1, 10, 1, 15);
        assertMargin(10, 3, 30, 2, 30);
        assertMargin(15, 2, 20, 3, 45);
        assertMargin(20, 2, 20, 0, 0);
    }

    private void assertMargin(int expected, int buy, int buyMargin, int sell, int sellMargin) {
        BigDecimal result = MarginServiceImpl.uncoveredMargin(BigDecimal.valueOf(buy), BigDecimal.valueOf(buyMargin),
            BigDecimal.valueOf(sell), BigDecimal.valueOf(sellMargin));
        assertEquals(0, result.compareTo(BigDecimal.valueOf(expected)));
    }
}
