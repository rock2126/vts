package org.trade.core.service;

import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.Assert;
import org.trade.core.entity.AccountEntity;
import org.trade.core.enums.MoneyRecordsType;
import org.trade.core.vo.PayAccountChangeVO;

import java.math.BigDecimal;
import java.util.Map;

/** Payment retries must share a durable key with the balance mutation. */
@Service
@RequiredArgsConstructor
public class PaymentPostingService {
    private final JdbcTemplate jdbc;
    private final IAccountService accounts;

    @Transactional(rollbackFor = Exception.class)
    public AccountEntity post(PayAccountChangeVO request) {
        validate(request);
        String type = request.getType().getCode();
        jdbc.update("INSERT INTO trade_payment_posting (order_no, operation_type, account_id, amount, completed) "
                + "VALUES (?, ?, ?, ?, 0) ON DUPLICATE KEY UPDATE order_no = order_no",
            request.getOrderNo(), type, request.getAccountId(), request.getMoney());
        Map<String, Object> posting = jdbc.queryForMap("SELECT account_id, amount, completed FROM trade_payment_posting "
            + "WHERE order_no = ? AND operation_type = ? FOR UPDATE", request.getOrderNo(), type);
        Assert.isTrue(((Number) posting.get("account_id")).longValue() == request.getAccountId()
            && ((BigDecimal) posting.get("amount")).compareTo(request.getMoney()) == 0,
            "支付订单重复请求的账户或金额不一致");
        if (((Number) posting.get("completed")).intValue() == 1) {
            return accounts.getById(request.getAccountId());
        }
        // Preserve historical postings when upgrading an existing deployment.
        var previous = jdbc.queryForList("SELECT account_id, money FROM trade_money_records "
            + "WHERE order_no = ? AND type = ? AND operation_user = 'payment'", request.getOrderNo(), type);
        Assert.isTrue(previous.size() <= 1, "历史支付流水重复，请人工核对");
        AccountEntity result;
        if (previous.isEmpty()) {
            result = accounts.accountChangeLock(request.getAccountId(), request.getType(), request.getMoney(),
                request.getRemark(), "payment", request.getOrderNo());
        } else {
            Map<String, Object> old = previous.get(0);
            Assert.isTrue(((Number) old.get("account_id")).longValue() == request.getAccountId()
                && ((BigDecimal) old.get("money")).compareTo(request.getMoney()) == 0,
                "历史支付流水与请求不一致，请人工核对");
            result = accounts.getById(request.getAccountId());
        }
        Assert.notNull(result, "交易账户不存在");
        jdbc.update("UPDATE trade_payment_posting SET completed = 1 WHERE order_no = ? AND operation_type = ?",
            request.getOrderNo(), type);
        return result;
    }

    static void validate(PayAccountChangeVO request) {
        Assert.notNull(request, "支付请求不能为空");
        Assert.notNull(request.getAccountId(), "交易账户不能为空");
        Assert.hasText(request.getOrderNo(), "支付订单号不能为空");
        Assert.isTrue(request.getOrderNo().length() <= 128, "支付订单号过长");
        Assert.notNull(request.getMoney(), "支付金额不能为空");
        Assert.isTrue(request.getMoney().scale() <= 8 && request.getMoney().precision() - request.getMoney().scale() <= 16,
            "支付金额精度超出范围");
        MoneyRecordsType type = request.getType();
        Assert.isTrue(type == MoneyRecordsType.DEPOSIT || type == MoneyRecordsType.WITHDRAWAL || type == MoneyRecordsType.BACK,
            "不支持的支付资金操作");
        Assert.isTrue(type == MoneyRecordsType.WITHDRAWAL ? request.getMoney().signum() < 0 : request.getMoney().signum() > 0,
            "支付资金操作的金额方向不正确");
    }
}
