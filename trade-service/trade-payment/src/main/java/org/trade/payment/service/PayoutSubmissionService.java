package org.trade.payment.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.util.Assert;
import org.springframework.web.util.UriComponentsBuilder;
import org.trade.payment.common.PaymentValidation;
import org.trade.payment.entity.ChannelConfigEntity;
import org.trade.payment.entity.WithdrawalOrderEntity;
import org.trade.payment.enums.WOrdrderSatusEnum;
import org.trade.payment.mapper.WithdrawalOrderMapper;

/** Commit the submission state before contacting the provider; unknown outcomes must not be refunded. */
@Service
@RequiredArgsConstructor
public class PayoutSubmissionService {
    private final WithdrawalOrderMapper orders;
    private final IChannelConfigService channels;
    private final CregisClientFactory cregisClients;
    private final PlatformTransactionManager transactionManager;

    private record Submission(WithdrawalOrderEntity order, ChannelConfigEntity channel) {}

    public boolean submit(Long id, String remark, String approver, String callbackUrl) {
        TransactionTemplate tx = new TransactionTemplate(transactionManager);
        tx.setPropagationBehavior(TransactionDefinition.PROPAGATION_REQUIRES_NEW);
        Submission submission = tx.execute(status -> {
            var current = orders.selectOne(new QueryWrapper<WithdrawalOrderEntity>().eq("id", id).last("FOR UPDATE"));
            Assert.isTrue(current != null && current.getStatus() == WOrdrderSatusEnum.WAIT, "提现订单已审核，不能重复处理");
            Assert.isTrue(Integer.valueOf(1).equals(current.getFundsStatus()), "提现扣款尚未确认，请先核对");
            var channel = channels.getById(current.getChannelId());
            PaymentValidation.channel(channel); PaymentValidation.cregis(channel);
            Assert.isTrue(current.getReceiptAmount() != null && current.getReceiptAmount().signum() > 0, "提币实际支付金额必须大于零");
            Assert.hasText(callbackUrl, "未配置提币回调地址");
            current.setStatus(WOrdrderSatusEnum.WITHDRAW);
            current.setApprover(approver); current.setRemark(remark);
            Assert.isTrue(orders.updateById(current) == 1, "提现状态保存失败");
            return new Submission(current, channel);
        });
        var order = submission.order();
        var channel = submission.channel();
        String callback = UriComponentsBuilder.fromUriString(callbackUrl).replaceQueryParam("apiKey")
            .replaceQueryParam("channelId", channel.getId()).build().toUriString();
        com.cregis.core.model.Result<com.cregis.core.model.Payout> result;
        try {
            result = cregisClients.forChannel(channel).payout(
                order.getAddress(), PaymentValidation.payoutCurrency(channel), order.getReceiptAmount().stripTrailingZeros().toPlainString(),
                order.getOrderNo(), callback, channel.getChannelNo());
        } catch (RuntimeException e) {
            throw new IllegalStateException("提币渠道结果尚未确认，请按原订单核对，勿重复付款或退款");
        }
        Assert.isTrue(result != null && result.isOk() && result.getData() != null && result.getData().getCid() != null,
            "提币渠道结果尚未确认，请按原订单核对，勿重复付款或退款");
        tx.executeWithoutResult(status -> {
            var current = orders.selectOne(new QueryWrapper<WithdrawalOrderEntity>().eq("id", id).last("FOR UPDATE"));
            // A callback may already have finalized the order. Preserve that status.
            current.setChannelOrderNo(result.getData().getCid().toString());
            Assert.isTrue(orders.updateById(current) == 1, "渠道流水号保存失败，请按原订单核对");
        });
        return true;
    }
}
