package org.trade.payment.common;

import org.trade.payment.entity.ChannelConfigEntity;
import org.trade.payment.entity.DepositOrderEntity;

import java.math.BigDecimal;
import java.math.RoundingMode;

public final class PaymentFees {
    private PaymentFees() {}

    private static BigDecimal fee(BigDecimal amount, BigDecimal fixed, BigDecimal percent, BigDecimal minimum, int scale) {
        BigDecimal variable = percent.multiply(amount).divide(BigDecimal.valueOf(100), scale, RoundingMode.DOWN);
        return fixed.add(variable).max(minimum);
    }

    public static BigDecimal userFee(ChannelConfigEntity channel, BigDecimal amount, int scale) {
        return fee(amount, channel.getUserSingleFixedFee(), channel.getUserTradePercentageFee(), channel.getUserSingleLeastFee(), scale);
    }

    public static BigDecimal channelFee(ChannelConfigEntity channel, BigDecimal amount, int scale) {
        return fee(amount, channel.getChannelSingleFixedFee(), channel.getChannelTradePercentageFee(), channel.getChannelSingleLeastFee(), scale);
    }

    // 入金按订单快照或渠道配置计费，旧数据的费用字段可能缺失。
    public static BigDecimal depositUserFee(DepositOrderEntity order, BigDecimal amount) {
        try {
            return fee(amount, order.getUserSingleFixedFee(), order.getUserTradePercentageFee(), order.getUserSingleLeastFee(), 2);
        } catch (RuntimeException e) {
            return BigDecimal.ZERO;
        }
    }

    public static BigDecimal depositChannelFee(DepositOrderEntity order, BigDecimal amount) {
        try {
            return fee(amount, order.getChannelSingleFixedFee(), order.getChannelTradePercentageFee(), order.getChannelSingleLeastFee(), 2);
        } catch (RuntimeException e) {
            return BigDecimal.ZERO;
        }
    }

    public static BigDecimal depositChannelFee(ChannelConfigEntity channel, BigDecimal amount) {
        try {
            return channelFee(channel, amount, 2);
        } catch (RuntimeException e) {
            return BigDecimal.ZERO;
        }
    }
}
