package org.trade.payment.service;

import org.h2.jdbcx.JdbcDataSource;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.JdbcTemplate;
import org.trade.payment.entity.CallbackLogEntity;
import org.trade.payment.enums.callback.PaymentMessageType;
import org.trade.payment.mapper.CallbackLogMapper;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class CallbackInboxServiceTest {
    @Test void persistsBeforeBusinessProcessingAndDeduplicatesTransportRetries() {
        var ds = new JdbcDataSource(); ds.setURL("jdbc:h2:mem:" + UUID.randomUUID() + ";MODE=MySQL;DATABASE_TO_LOWER=TRUE;DB_CLOSE_DELAY=-1");
        var jdbc = new JdbcTemplate(ds);
        jdbc.execute("CREATE TABLE payment_callback_log (id bigint PRIMARY KEY, event_key char(64) UNIQUE, callback_type int, data_body clob, status int, retry_count int DEFAULT 0, create_time timestamp, update_time timestamp)");
        var mapper = mock(CallbackLogMapper.class);
        when(mapper.selectById(any())).thenAnswer(call -> {
            var log = new CallbackLogEntity(); log.setId(call.getArgument(0));
            log.setStatus(jdbc.queryForObject("SELECT status FROM payment_callback_log WHERE id = ?", Integer.class, log.getId()));
            return log;
        });
        var inbox = new CallbackInboxService(jdbc, mapper);
        var first = inbox.receive(PaymentMessageType.CREGIS_RECHARGE.getCode(), "{\"pid\":\"synthetic\",\"cid\":\"receipt-1\",\"amount\":\"10\",\"status\":1,\"nonce\":\"first\",\"sign\":\"first-sign\"}");
        assertEquals(1, first.getStatus());
        inbox.failed(first.getId());
        var retry = inbox.receive(PaymentMessageType.CREGIS_RECHARGE.getCode(), "{\"pid\":\"synthetic\",\"cid\":\"receipt-1\",\"amount\":\"10\",\"status\":1,\"nonce\":\"retry\",\"sign\":\"retry-sign\"}");
        assertEquals(first.getId(), retry.getId());
        assertEquals(3, retry.getStatus());
        assertEquals(1, jdbc.queryForObject("SELECT COUNT(*) FROM payment_callback_log", Integer.class));
        assertEquals(1, jdbc.queryForObject("SELECT retry_count FROM payment_callback_log", Integer.class));
        jdbc.update("UPDATE payment_callback_log SET status = 2");
        inbox.failed(first.getId());
        assertEquals(2, jdbc.queryForObject("SELECT status FROM payment_callback_log", Integer.class));
    }
}
