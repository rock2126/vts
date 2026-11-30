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
import org.trade.core.vo.PayAccountChangeVO;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.UUID;
import java.util.concurrent.Executors;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class PaymentPostingServiceTest {
    JdbcTemplate jdbc;
    IAccountService accounts;
    PaymentPostingService service;

    @BeforeEach void setup() {
        JdbcDataSource ds = new JdbcDataSource();
        ds.setURL("jdbc:h2:mem:" + UUID.randomUUID() + ";MODE=MySQL;DATABASE_TO_LOWER=TRUE;DB_CLOSE_DELAY=-1");
        jdbc = new JdbcTemplate(ds);
        jdbc.execute("CREATE TABLE trade_payment_posting (order_no varchar(128), operation_type varchar(16), account_id bigint, amount decimal(24,8), completed int, PRIMARY KEY(order_no, operation_type))");
        jdbc.execute("CREATE TABLE trade_money_records (account_id bigint, money decimal(24,8), type varchar(16), order_no varchar(128), operation_user varchar(32))");
        jdbc.execute("CREATE TABLE test_balance (id bigint PRIMARY KEY, money decimal(24,8))");
        jdbc.update("INSERT INTO test_balance VALUES (1, 100)");
        accounts = mock(IAccountService.class);
        when(accounts.getById(any())).thenAnswer(call -> balance());
        when(accounts.accountChangeLock(anyLong(), any(), any(), any(), eq("payment"), anyString())).thenAnswer(call -> {
            BigDecimal amount = call.getArgument(2);
            jdbc.update("UPDATE test_balance SET money = money + ? WHERE id = 1", amount);
            jdbc.update("INSERT INTO trade_money_records VALUES (1, ?, ?, ?, 'payment')", amount,
                ((MoneyRecordsType) call.getArgument(1)).getCode(), call.getArgument(5));
            return balance();
        });
        ProxyFactory proxy = new ProxyFactory(new PaymentPostingService(jdbc, accounts));
        proxy.setProxyTargetClass(true);
        proxy.addAdvice(new TransactionInterceptor(new DataSourceTransactionManager(ds), new AnnotationTransactionAttributeSource()));
        service = (PaymentPostingService) proxy.getProxy();
    }

    AccountEntity balance() {
        AccountEntity account = new AccountEntity(); account.setId(1L);
        account.setMoney(jdbc.queryForObject("SELECT money FROM test_balance WHERE id = 1", BigDecimal.class));
        return account;
    }

    PayAccountChangeVO request(MoneyRecordsType type, String amount) {
        var request = new PayAccountChangeVO(); request.setOrderNo("synthetic-order"); request.setAccountId(1L);
        request.setType(type); request.setMoney(new BigDecimal(amount)); return request;
    }

    @Test void retryAfterLostResponseDoesNotCreditTwice() {
        var request = request(MoneyRecordsType.DEPOSIT, "25");
        service.post(request); // Simulate the caller discarding a successful response.
        service.post(request);
        assertEquals(0, balance().getMoney().compareTo(new BigDecimal("125")));
        assertEquals(1, jdbc.queryForObject("SELECT COUNT(*) FROM trade_money_records", Integer.class));
    }

    @Test void concurrentRetriesProduceOneDebitAndOneRefund() throws Exception {
        var pool = Executors.newFixedThreadPool(4);
        try {
            var work = new ArrayList<java.util.concurrent.Callable<AccountEntity>>();
            for (int i = 0; i < 8; i++) work.add(() -> service.post(request(MoneyRecordsType.WITHDRAWAL, "-20")));
            for (var result : pool.invokeAll(work)) result.get();
            work.clear();
            for (int i = 0; i < 8; i++) work.add(() -> service.post(request(MoneyRecordsType.BACK, "20")));
            for (var result : pool.invokeAll(work)) result.get();
        } finally { pool.shutdownNow(); }
        assertEquals(0, balance().getMoney().compareTo(new BigDecimal("100")));
        assertEquals(2, jdbc.queryForObject("SELECT COUNT(*) FROM trade_money_records", Integer.class));
    }

    @Test void balanceAndReceiptRollBackTogether() {
        doAnswer(call -> {
            jdbc.update("UPDATE test_balance SET money = 999 WHERE id = 1");
            throw new IllegalStateException("synthetic failure before transaction commit");
        }).when(accounts).accountChangeLock(anyLong(), any(), any(), any(), anyString(), anyString());
        assertThrows(IllegalStateException.class, () -> service.post(request(MoneyRecordsType.DEPOSIT, "20")));
        assertEquals(0, balance().getMoney().compareTo(new BigDecimal("100")));
        assertEquals(0, jdbc.queryForObject("SELECT COUNT(*) FROM trade_payment_posting", Integer.class));
    }

    @Test void changedAmountOrAccountCannotReuseBusinessKey() {
        service.post(request(MoneyRecordsType.DEPOSIT, "20"));
        assertThrows(IllegalArgumentException.class, () -> service.post(request(MoneyRecordsType.DEPOSIT, "21")));
        var foreign = request(MoneyRecordsType.DEPOSIT, "20"); foreign.setAccountId(2L);
        assertThrows(IllegalArgumentException.class, () -> service.post(foreign));
    }

    @Test void upgradeRecognizesExistingPaymentMoneyRecord() {
        jdbc.update("INSERT INTO trade_money_records VALUES (1, 20, '10', 'synthetic-order', 'payment')");
        service.post(request(MoneyRecordsType.DEPOSIT, "20"));
        verify(accounts, never()).accountChangeLock(anyLong(), any(), any(), any(), anyString(), anyString());
    }

    @Test void rejectsWrongDirectionZeroAndUnrepresentableAmounts() {
        assertThrows(IllegalArgumentException.class, () -> service.post(request(MoneyRecordsType.BACK, "-20")));
        assertThrows(IllegalArgumentException.class, () -> service.post(request(MoneyRecordsType.DEPOSIT, "0")));
        assertThrows(IllegalArgumentException.class, () -> service.post(request(MoneyRecordsType.WITHDRAWAL, "20")));
        assertThrows(IllegalArgumentException.class, () -> service.post(request(MoneyRecordsType.DEPOSIT, "0.000000001")));
    }
}
