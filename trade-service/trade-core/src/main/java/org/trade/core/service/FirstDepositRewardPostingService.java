package org.trade.core.service;

import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.Assert;
import org.trade.core.enums.MoneyRecordsType;

import java.math.BigDecimal;

/** The account balance, claimed total and paid receipt share the same database transaction. */
@Service
@RequiredArgsConstructor
public class FirstDepositRewardPostingService {
    private final JdbcTemplate jdbc;
    private final IAccountService accounts;

    @Transactional(rollbackFor = Exception.class)
    public void post(long detailId) {
        var reward = jdbc.queryForObject("""
            SELECT d.status, d.claimed_amount, o.id, o.trade_account_id
            FROM activity_first_deposit_order_detail d
            JOIN activity_first_deposit_order o ON o.activity_order_no = d.activity_order_no
            WHERE d.id = ? AND d.close_order_id IS NOT NULL FOR UPDATE
            """, (rs, row) -> new Reward(rs.getBoolean("status"), rs.getBigDecimal("claimed_amount"),
                rs.getLong("id"), rs.getLong("trade_account_id")), detailId);
        if (reward.paid()) return;
        Assert.state(reward.amount().signum() > 0, "首充待入账金额必须大于零");
        var account = accounts.accountChangeLock(reward.accountId(), MoneyRecordsType.ACTIVITY, reward.amount(),
            "首充活动", "activity", "first-deposit:" + detailId);
        Assert.state(account != null, "首充奖励入账失败");
        Assert.state(jdbc.update("UPDATE activity_first_deposit_order SET total_claimed_amount = total_claimed_amount + ? WHERE id = ?",
            reward.amount(), reward.orderId()) == 1, "首充订单不存在");
        Assert.state(jdbc.update("UPDATE activity_first_deposit_order_detail SET status = 1 WHERE id = ? AND status = 0",
            detailId) == 1, "首充奖励明细状态异常");
    }

    private record Reward(boolean paid, BigDecimal amount, long orderId, long accountId) {}
}
