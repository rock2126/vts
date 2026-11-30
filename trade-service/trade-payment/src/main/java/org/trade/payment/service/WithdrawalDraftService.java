package org.trade.payment.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.Assert;
import org.trade.payment.entity.WithdrawalOrderEntity;
import org.trade.payment.mapper.WithdrawalOrderMapper;

/** Keep the business key even if a debit succeeds but its RPC response is lost. */
@Service
@RequiredArgsConstructor
public class WithdrawalDraftService {
    private final WithdrawalOrderMapper orders;

    @Transactional(propagation = Propagation.REQUIRES_NEW, rollbackFor = Exception.class)
    public void save(WithdrawalOrderEntity order) {
        order.setFundsStatus(0);
        Assert.isTrue(orders.insert(order) == 1, "提现申请保存失败");
    }
}
