package org.trade.payment.common;

import org.springframework.util.Assert;
import org.trade.payment.entity.ChannelConfigEntity;

import java.math.BigDecimal;
import java.math.RoundingMode;

/** Quote a net account deposit using the same fee rounding as receipt processing. */
public record DepositQuote(BigDecimal requested, BigDecimal fee, BigDecimal rate, BigDecimal payable) {
    public static DepositQuote calculate(BigDecimal requested, ChannelConfigEntity channel, BigDecimal baseRate) {
        Assert.isTrue(requested != null && requested.signum() > 0 && requested.stripTrailingZeros().scale() <= 6,
            "请输入大于零且最多六位小数的充值金额");
        Assert.isTrue(channel.getSingleAmountMin() != null && channel.getSingleAmountMax() != null
            && requested.compareTo(channel.getSingleAmountMin()) >= 0
            && requested.compareTo(channel.getSingleAmountMax()) <= 0, "充值金额超出当前网络限额");
        BigDecimal fixed = zero(channel.getUserSingleFixedFee()), least = zero(channel.getUserSingleLeastFee());
        BigDecimal percent = zero(channel.getUserTradePercentageFee());
        Assert.isTrue(fixed.signum() >= 0 && least.signum() >= 0 && percent.signum() >= 0
            && percent.compareTo(BigDecimal.valueOf(100)) < 0, "充值手续费配置无效");
        Assert.isTrue(baseRate != null && baseRate.signum() > 0, "充值汇率配置无效");
        BigDecimal rate = baseRate.multiply(BigDecimal.ONE.add(zero(channel.getUserExchangeDifferencePercentage())
            .divide(BigDecimal.valueOf(100), 8, RoundingMode.DOWN)));
        Assert.isTrue(rate.signum() > 0, "充值汇率配置无效");
        // The percentage component is truncated to cents by the existing callback fee calculator.
        BigDecimal variable = requested.add(fixed).multiply(percent)
            .divide(BigDecimal.valueOf(100).subtract(percent), 2, RoundingMode.DOWN);
        BigDecimal fee = fixed.add(variable).max(least);
        BigDecimal payable = requested.add(fee).multiply(rate)
            .setScale("USDT".equalsIgnoreCase(channel.getSymbol()) ? 6 : 8, RoundingMode.UP);
        return new DepositQuote(requested, fee, rate, payable);
    }

    private static BigDecimal zero(BigDecimal value) { return value == null ? BigDecimal.ZERO : value; }
}
