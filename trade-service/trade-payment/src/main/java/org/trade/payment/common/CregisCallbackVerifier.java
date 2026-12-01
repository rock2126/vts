package org.trade.payment.common;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.cregis.core.util.SignUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.trade.payment.conf.YmlConfig;
import org.trade.payment.entity.ChannelConfigEntity;
import org.trade.payment.service.IChannelConfigService;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

/** The callback supplies identifiers; signing secrets always come from trusted configuration. */
@Component
@RequiredArgsConstructor
public class CregisCallbackVerifier {
    private final IChannelConfigService channels;
    private final YmlConfig config;

    public boolean verify(Map<String, Object> params, String ip) {
        if (params == null || !StringUtils.hasText(ip) || !StringUtils.hasText(config.getChannelIpAddress())
            || Arrays.stream(config.getChannelIpAddress().split(",")).map(String::trim).noneMatch(ip::equals)) {
            return false;
        }
        String pid = java.util.Objects.toString(params.get("pid"), null), chain = java.util.Objects.toString(params.get("chain_id"), null);
        String currency = java.util.Objects.toString(params.get("currency"), null), signature = java.util.Objects.toString(params.get("sign"), null);
        if (!StringUtils.hasText(pid) || !StringUtils.hasText(chain) || !StringUtils.hasText(currency)
            || !StringUtils.hasText(signature) || !StringUtils.hasText(java.util.Objects.toString(params.get("token_id"), null))) return false;
        Map<String, Object> unsigned = new HashMap<>(params);
        unsigned.remove("sign");
        for (ChannelConfigEntity channel : channels.list(new QueryWrapper<ChannelConfigEntity>()
            .eq("channel_menchant_no", pid).eq("channel_no_value", chain).eq("symbol", currency).eq("channel_token_id", params.get("token_id")))) {
            if (StringUtils.hasText(channel.getChannelApiKey()) && MessageDigest.isEqual(
                SignUtil.doSign(unsigned, channel.getChannelApiKey()).getBytes(StandardCharsets.UTF_8),
                signature.getBytes(StandardCharsets.UTF_8))) return true;
        }
        return false;
    }
}
