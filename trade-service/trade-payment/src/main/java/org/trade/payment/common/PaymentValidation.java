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
        cregisCredentials(channel);
        Assert.isTrue(StringUtils.hasText(channel.getChannelNoValue())
            && !channel.getChannelNoValue().contains("PLEASE_UPDATE")
            && !channel.getChannelNoValue().startsWith("0x"), "链上支付渠道的链标识未正确配置，请联系客服");
    }

    public static long cregisCredentials(ChannelConfigEntity channel) {
        Assert.notNull(channel, "支付渠道不存在");
        Assert.hasText(channel.getChannelApiUrl(), "未配置 Cregis 项目 Base URL");
        Assert.hasText(channel.getChannelApiKey(), "未配置 Cregis API Key");
        String configured = channel.getChannelMenchantNo();
        long projectId;
        try {
            projectId = Long.parseLong(configured);
        } catch (NumberFormatException invalidId) {
            throw new IllegalArgumentException("Cregis 项目 ID 必须为正整数");
        }
        Assert.isTrue(projectId > 0 && Long.toString(projectId).equals(configured), "Cregis 项目 ID 必须为规范的正整数");
        return projectId;
    }

    public static String payoutCurrency(ChannelConfigEntity channel) {
        cregis(channel);
        return channel.getChannelNoValue() + "@" + channel.getChannelTokenId();
    }

    public static String walletId(ChannelConfigEntity channel) {
        return "cregis:" + channel.getChannelMenchantNo() + ":" + channel.getChannelNoValue();
    }

    public static void depositTime(String blockTime, java.util.Date createdAt, Integer minutes) {
        Assert.isTrue(createdAt != null && minutes != null && minutes > 0, "入金订单缺少有效时间配置");
        long blockSeconds;
        try {
            blockSeconds = Long.parseLong(blockTime);
        } catch (RuntimeException e) {
            throw new IllegalArgumentException("到账通知缺少有效链上时间，请人工核对", e);
        }
        long createdSeconds = createdAt.getTime() / 1000;
        Assert.isTrue(blockSeconds >= createdSeconds && blockSeconds <= createdSeconds + minutes * 60L,
            "链上转账不在入金订单有效期内，请人工核对");
    }
}
