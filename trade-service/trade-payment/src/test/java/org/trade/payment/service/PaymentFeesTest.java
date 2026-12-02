package org.trade.payment.service;

import org.junit.jupiter.api.Test;
import org.trade.payment.common.PaymentFees;
import org.trade.payment.entity.ChannelConfigEntity;
import org.trade.payment.entity.DepositOrderEntity;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class PaymentFeesTest {
    private final BigDecimal amount = new BigDecimal("100.123456");

    @Test
    void userAndChannelSchedulesKeepTheirOwnPrecisionAndMinimum() {
        var channel = new ChannelConfigEntity();
        channel.setUserSingleFixedFee(new BigDecimal("0.1"));
        channel.setUserTradePercentageFee(new BigDecimal("1.25"));
        channel.setUserSingleLeastFee(BigDecimal.ONE);
        channel.setChannelSingleFixedFee(BigDecimal.ZERO);
        channel.setChannelTradePercentageFee(new BigDecimal("2"));
        channel.setChannelSingleLeastFee(new BigDecimal("3.000"));

        assertEquals(new BigDecimal("1.35"), PaymentFees.userFee(channel, amount, 2));
        assertEquals(new BigDecimal("1.35154320"), PaymentFees.userFee(channel, amount, 8));
        assertEquals(new BigDecimal("3.000"), PaymentFees.channelFee(channel, amount, 8));
        assertEquals(new BigDecimal("3.000"), PaymentFees.depositChannelFee(channel, amount));
    }

    @Test
    void depositReceiptUsesOrderSnapshotAndTruncatesOnlyThePercentageComponent() {
        var order = new DepositOrderEntity();
        order.setUserSingleFixedFee(new BigDecimal("0.001"));
        order.setUserTradePercentageFee(new BigDecimal("1.25"));
        order.setUserSingleLeastFee(BigDecimal.ZERO);
        order.setChannelSingleFixedFee(BigDecimal.ONE);
        order.setChannelTradePercentageFee(new BigDecimal("2"));
        order.setChannelSingleLeastFee(new BigDecimal("3.0000"));

        assertEquals(new BigDecimal("1.251"), PaymentFees.depositUserFee(order, amount));
        assertEquals(new BigDecimal("3.00"), PaymentFees.depositChannelFee(order, amount));
    }

    @Test
    void incompleteFeesReturnZeroOnlyInTheDepositFallbackPaths() {
        var channel = new ChannelConfigEntity();
        var order = new DepositOrderEntity();
        channel.setChannelSingleFixedFee(null);
        channel.setUserTradePercentageFee(null);
        order.setChannelSingleFixedFee(null);
        order.setUserSingleLeastFee(null);
        assertEquals(BigDecimal.ZERO, PaymentFees.depositChannelFee(channel, amount));
        assertEquals(BigDecimal.ZERO, PaymentFees.depositChannelFee(order, amount));
        assertEquals(BigDecimal.ZERO, PaymentFees.depositUserFee(order, amount));
        assertThrows(NullPointerException.class, () -> PaymentFees.userFee(channel, amount, 2));
        assertThrows(NullPointerException.class, () -> PaymentFees.channelFee(channel, amount, 8));
    }
}
