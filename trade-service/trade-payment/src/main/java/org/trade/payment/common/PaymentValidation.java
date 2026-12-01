package org.trade.payment.common;

import org.springframework.util.Assert;
import org.springframework.util.StringUtils;
import org.trade.payment.entity.ChannelConfigEntity;
import org.trade.payment.entity.ExchangeRateEntity;
import org.trade.payment.enums.ChannelStatusEnum;

public final class PaymentValidation {
    private PaymentValidation() { }

    public static void channel(ChannelConfigEntity channel) {
        Assert.isTrue(channel != null && channel.getStatus() == ChannelStatusEnum.OPEN, "支付渠道不存在或已关闭");
    }

    public static void rate(ExchangeRateEntity rate) {
        Assert.isTrue(rate != null && rate.getExchangeRatio() != null && rate.getExchangeRatio().signum() > 0,
            "支付渠道未配置有效汇率，请联系客服");
    }

    public static void cregis(ChannelConfigEntity channel) {
        Assert.notNull(channel, "支付渠道不存在");
        Assert.hasText(channel.getSymbol(), "未配置链上支付币种");
        Assert.hasText(channel.getChannelTokenId(), "未配置 Cregis Token ID，请从项目币种接口获取");
        Assert.isTrue(StringUtils.hasText(channel.getChannelMenchantNo())
            && StringUtils.hasText(channel.getChannelApiKey()) && StringUtils.hasText(channel.getChannelApiUrl()),
            "链上支付渠道尚未配置完成，请联系客服");
        Assert.isTrue(StringUtils.hasText(channel.getChannelNoValue())
            && !channel.getChannelNoValue().contains("PLEASE_UPDATE")
            && !channel.getChannelNoValue().startsWith("0x"), "链上支付渠道的链标识未正确配置，请联系客服");
    }

    public static String payoutCurrency(ChannelConfigEntity channel) {
        cregis(channel);
        return channel.getChannelNoValue() + "@" + channel.getChannelTokenId();
    }

    public static String walletId(ChannelConfigEntity channel) {
        return "cregis:" + channel.getChannelMenchantNo() + ":" + channel.getChannelNoValue();
    }
}
