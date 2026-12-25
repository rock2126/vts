package org.trade.payment.job;

import lombok.extern.slf4j.Slf4j;
import org.springblade.core.redis.lock.LockType;
import org.springblade.core.redis.lock.RedisLock;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.trade.payment.common.PaymentMessagePluginService;
import org.trade.payment.entity.CallbackLogEntity;
import org.trade.payment.service.CallbackInboxService;
import org.trade.payment.mapper.CallbackLogMapper;

@Component
@EnableScheduling
@Slf4j
public class PaymentCallbackRetryJob {
    public static final String LOCK_KEY = "lock:payment:job:callback-retry";

    private final JdbcTemplate jdbc;
    private final CallbackLogMapper logs;
    private final CallbackInboxService inbox;
    private final PaymentMessagePluginService plugin;

    public PaymentCallbackRetryJob(JdbcTemplate jdbc, CallbackLogMapper logs, CallbackInboxService inbox,
                                  @Qualifier("cregisCallbackLogPluginServiceImpl") PaymentMessagePluginService plugin) {
        this.jdbc = jdbc; this.logs = logs; this.inbox = inbox; this.plugin = plugin;
    }

    @Scheduled(fixedDelayString = "${payment.callback.retry-delay-ms:30000}", initialDelay = 30000)
    @RedisLock(value = LOCK_KEY, waitTime = 0, leaseTime = -1, type = LockType.REENTRANT)
    public void retry() {
        // Only callbacks recorded by the verified inbox are eligible; legacy raw logs are excluded.
        for (Long id : jdbc.queryForList("SELECT id FROM payment_callback_log WHERE event_key IS NOT NULL "
            + "AND status IN (1, 3) AND retry_count < 10 "
            + "AND COALESCE(update_time, create_time) < DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 30 SECOND) "
            + "ORDER BY create_time LIMIT 20", Long.class)) {
            try {
                CallbackLogEntity callback = logs.selectById(id);
                if (callback == null) {
                    continue;
                }
                plugin.handle(callback);
            } catch (RuntimeException e) {
                inbox.failed(id);
                log.warn("支付回调重试未完成，callbackId={}", id);
            }
        }
    }
}
