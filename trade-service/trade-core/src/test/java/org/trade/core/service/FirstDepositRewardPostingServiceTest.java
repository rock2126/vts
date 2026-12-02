package org.trade.core.service;

import org.h2.jdbcx.JdbcDataSource;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.aop.framework.ProxyFactory;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;
import org.springframework.transaction.annotation.AnnotationTransactionAttributeSource;
import org.springframework.transaction.interceptor.TransactionInterceptor;
import org.trade.core.entity.AccountEntity;
import org.trade.core.enums.MoneyRecordsType;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.Callable;
import java.util.concurrent.Executors;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class FirstDepositRewardPostingServiceTest {
    JdbcTemplate db;
    IAccountService accounts;
    FirstDepositRewardPostingService posting;

    @BeforeEach void setup() {
        var source = new JdbcDataSource();
        source.setURL("jdbc:h2:mem:" + UUID.randomUUID() + ";MODE=MySQL;DB_CLOSE_DELAY=-1");
        db = new JdbcTemplate(source);
        db.execute("CREATE TABLE activity_first_deposit_order (id bigint primary key, activity_order_no varchar(64), trade_account_id bigint, total_claimed_amount decimal(24,8))");
        db.execute("CREATE TABLE activity_first_deposit_order_detail (id bigint primary key, activity_order_no varchar(64), close_order_id bigint, status tinyint, claimed_amount decimal(24,8))");
        db.execute("CREATE TABLE test_account (id bigint primary key, balance decimal(24,8))");
        db.update("INSERT INTO activity_first_deposit_order VALUES (1,'A',3,0)");
        db.update("INSERT INTO activity_first_deposit_order_detail VALUES (2,'A',9,0,1)");
        db.update("INSERT INTO test_account VALUES (3,100)");
        accounts = mock(IAccountService.class);
        when(accounts.accountChangeLock(eq(3L), eq(MoneyRecordsType.ACTIVITY), any(), anyString(), eq("activity"), eq("first-deposit:2")))
            .thenAnswer(c -> {db.update("UPDATE test_account SET balance=balance+? WHERE id=3", (BigDecimal)c.getArgument(2)); return new AccountEntity();});
        var proxy = new ProxyFactory(new FirstDepositRewardPostingService(db, accounts));
        proxy.addAdvice(new TransactionInterceptor(new DataSourceTransactionManager(source), new AnnotationTransactionAttributeSource()));
        posting = (FirstDepositRewardPostingService)proxy.getProxy();
    }

    @Test void concurrentPostingAndLostReplyCreditExactlyOnce() throws Exception {
        var pool = Executors.newFixedThreadPool(4);
        try {
            Callable<Void> duplicate = () -> {posting.post(2); return null;};
            for (var f : pool.invokeAll(List.of(duplicate, duplicate, duplicate, duplicate))) f.get();
        } finally { pool.shutdownNow(); }
        posting.post(2);
        assertEquals(101, db.queryForObject("SELECT balance FROM test_account", Integer.class));
        assertEquals(1, db.queryForObject("SELECT total_claimed_amount FROM activity_first_deposit_order", Integer.class));
        assertEquals(1, db.queryForObject("SELECT status FROM activity_first_deposit_order_detail", Integer.class));
    }

    @Test void failedCreditRollsBackAllThreeWrites() {
        doAnswer(c -> {db.update("UPDATE test_account SET balance=200"); throw new IllegalStateException("rollback");})
            .when(accounts).accountChangeLock(anyLong(), any(), any(), anyString(), anyString(), anyString());
        assertThrows(IllegalStateException.class, () -> posting.post(2));
        assertEquals(100, db.queryForObject("SELECT balance FROM test_account", Integer.class));
        assertEquals(0, db.queryForObject("SELECT total_claimed_amount FROM activity_first_deposit_order", Integer.class));
        assertEquals(0, db.queryForObject("SELECT status FROM activity_first_deposit_order_detail", Integer.class));
    }
}
