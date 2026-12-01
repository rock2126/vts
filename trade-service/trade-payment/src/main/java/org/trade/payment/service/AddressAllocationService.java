package org.trade.payment.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.cregis.core.client.CregisClient;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.Assert;
import org.springframework.web.util.UriComponentsBuilder;
import org.trade.payment.common.PaymentValidation;
import org.trade.payment.entity.ChannelConfigEntity;
import org.trade.payment.entity.RechargeAddressEntity;

import java.util.Date;

/** Allocation commits independently so a subsequent order failure cannot lose a provider address. */
@Service
@RequiredArgsConstructor
public class AddressAllocationService {
    private final IRechargeAddressService addresses;
    private final CregisClient cregis;

    @Transactional(propagation = Propagation.REQUIRES_NEW, rollbackFor = Exception.class)
    public RechargeAddressEntity allocate(ChannelConfigEntity channel, Long userId, Long accountId, String callbackUrl) {
        PaymentValidation.cregis(channel);
        Assert.notNull(userId, "收款地址必须绑定用户");
        Assert.notNull(accountId, "收款地址必须绑定交易账户");
        var query = new QueryWrapper<RechargeAddressEntity>()
            .eq("status", 0).eq("is_deleted", 0).eq("wallet_id", PaymentValidation.walletId(channel))
            .eq("symbol", channel.getSymbol()).eq("channel_no", channel.getChannelNo())
            .and(q -> q.isNull("user_id").or().eq("user_id", userId))
            .and(q -> q.isNull("trade_account_id").or().eq("trade_account_id", accountId))
            .orderByDesc("trade_account_id").orderByAsc("id").last("LIMIT 1 FOR UPDATE");
        RechargeAddressEntity address = addresses.getOne(query);
        if (address == null) {
            Assert.hasText(callbackUrl, "未配置充值回调地址");
            String callback = UriComponentsBuilder.fromUriString(callbackUrl).replaceQueryParam("apiKey")
                .replaceQueryParam("channelId", channel.getId()).build().toUriString();
            var result = cregis.addressCreate(channel.getChannelApiUrl(), channel.getChannelMenchantNo(),
                channel.getChannelApiKey(), channel.getChannelNoValue(), callback, channel.getChannelNo());
            Assert.isTrue(result != null && result.isOk() && result.getData() != null, "渠道创建收款地址失败，请联系客服");
            Assert.hasText(result.getData().getAddress(), "渠道未返回有效收款地址");
            address = new RechargeAddressEntity();
            address.setAddress(result.getData().getAddress());
            address.setCreateTime(new Date());
            address.setIsDeleted(false);
        }
        address.setWalletId(PaymentValidation.walletId(channel));
        address.setSymbol(channel.getSymbol());
        address.setChannelNo(channel.getChannelNo());
        address.setUserId(userId);
        address.setTradeAccountId(accountId);
        address.setStatus(1);
        Assert.isTrue(addresses.saveOrUpdate(address), "收款地址保存失败");
        return address;
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW, rollbackFor = Exception.class)
    public void release(Long addressId) {
        addresses.update(new com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper<RechargeAddressEntity>()
            .eq("id", addressId).eq("status", 1).set("status", 0));
    }
}
