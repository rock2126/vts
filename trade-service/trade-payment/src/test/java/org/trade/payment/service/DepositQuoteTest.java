package org.trade.payment.service;

import org.junit.jupiter.api.Test;
import org.trade.payment.common.DepositQuote;
import org.trade.payment.entity.ChannelConfigEntity;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class DepositQuoteTest {
    private ChannelConfigEntity channel(String min, String fixed, String percent) {
        var c = new ChannelConfigEntity(); c.setSymbol("USDT");
        c.setSingleAmountMin(new BigDecimal(min)); c.setSingleAmountMax(new BigDecimal("100000"));
        c.setUserSingleFixedFee(new BigDecimal(fixed)); c.setUserTradePercentageFee(new BigDecimal(percent));
        return c;
    }

    @Test void smallErc20DepositHasZeroFeeAndPrecisePaymentAmount() {
        var q = DepositQuote.calculate(new BigDecimal("0.1"), channel("0.1", "0", "0"), BigDecimal.ONE);
        assertEquals(0, q.payable().compareTo(new BigDecimal("0.1")));
        assertEquals(0, q.fee().signum());
        assertThrows(IllegalArgumentException.class, () -> DepositQuote.calculate(new BigDecimal("0.1"), channel("50", "5", "0"), BigDecimal.ONE));
        assertThrows(IllegalArgumentException.class, () -> DepositQuote.calculate(null, channel("0.1", "0", "0"), BigDecimal.ONE));
        assertThrows(IllegalArgumentException.class, () -> DepositQuote.calculate(new BigDecimal("0.0000001"), channel("0", "0", "0"), BigDecimal.ONE));
    }

    @Test void quotedGrossPaymentCoversExistingPercentageAndFixedFeeRules() {
        var q = DepositQuote.calculate(new BigDecimal("100"), channel("50", "5", "1"), BigDecimal.ONE);
        assertEquals(0, q.payable().compareTo(new BigDecimal("106.06")));
        BigDecimal actualFee = new BigDecimal("5").add(q.payable().divide(BigDecimal.valueOf(100), 2, java.math.RoundingMode.DOWN));
        assertEquals(0, q.payable().subtract(actualFee).compareTo(q.requested()));
        var c = channel("50", "0", "1"); c.setUserSingleLeastFee(new BigDecimal("5"));
        assertEquals(0, DepositQuote.calculate(new BigDecimal("100"), c, BigDecimal.ONE).payable().compareTo(new BigDecimal("105")));
        assertThrows(IllegalArgumentException.class, () -> DepositQuote.calculate(BigDecimal.TEN, channel("0", "0", "100"), BigDecimal.ONE));
    }
}
