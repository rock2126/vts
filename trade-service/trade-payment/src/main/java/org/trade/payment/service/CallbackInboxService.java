package org.trade.payment.service;

import com.alibaba.fastjson2.JSON;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.Assert;
import org.springframework.util.DigestUtils;
import org.trade.payment.entity.CallbackLogEntity;
import org.trade.payment.enums.callback.PaymentMessageType;

import org.trade.payment.mapper.CallbackLogMapper;

import java.nio.charset.StandardCharsets;

/** Persist verified callbacks before attempting any financial side effect. */
@Service
@RequiredArgsConstructor
public class CallbackInboxService {
    private final JdbcTemplate jdbc;
    private final CallbackLogMapper logs;

    @Transactional(propagation = Propagation.REQUIRES_NEW, rollbackFor = Exception.class)
    public CallbackLogEntity receive(String type, String body) {
        var data = JSON.parseObject(body);
        Assert.hasText(data.getString("cid"), "渠道回调缺少流水号");
        // Exclude transport nonce/signature/timestamp from the retry identity.
        data.remove("sign"); data.remove("nonce"); data.remove("timestamp");
        String key = cn.hutool.crypto.digest.DigestUtil.sha256Hex(type + ":" + JSON.toJSONString(new java.util.TreeMap<>(data)));
        jdbc.update("INSERT INTO payment_callback_log (id, event_key, callback_type, data_body, status, create_time) "
            + "VALUES (?, ?, ?, ?, 1, CURRENT_TIMESTAMP) ON DUPLICATE KEY UPDATE event_key = event_key",
            com.baomidou.mybatisplus.core.toolkit.IdWorker.getId(), key,
            PaymentMessageType.CREGIS_RECHARGE.getCode().equals(type) ? 1 : 2, body);
        Long id = jdbc.queryForObject("SELECT id FROM payment_callback_log WHERE event_key = ?", Long.class, key);
        return logs.selectById(id);
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void failed(Long id) {
        jdbc.update("UPDATE payment_callback_log SET status = 3, retry_count = retry_count + 1, update_time = CURRENT_TIMESTAMP WHERE id = ? AND status <> 2", id);
    }
}
