package org.trade.activity.service.impl;

import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.extension.spring.MybatisSqlSessionFactoryBean;
import org.h2.jdbcx.JdbcDataSource;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mybatis.spring.SqlSessionTemplate;
import org.springblade.core.tool.api.R;
import org.springblade.system.entity.User;
import org.springblade.system.feign.IUserClient;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;
import org.trade.activity.mapper.FirstDepositOrderMapper;
import org.trade.activity.mapper.FirstDepositOrderDetailMapper;
import org.trade.activity.service.IFirstDepositConfigService;
import org.trade.activity.service.IFirstDepositOrderDetailService;
import org.trade.activity.vo.*;
import org.trade.core.feign.IAccountClient;
import org.trade.core.feign.ITradeMoneyRecordsClient;
import org.trade.core.vo.MoneyRecordsVO;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.Callable;
import java.util.concurrent.Executors;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class FirstDepositRewardsTest {
    final FirstDepositOrderServiceImpl service = new FirstDepositOrderServiceImpl();
    final ITradeMoneyRecordsClient ledger = mock(ITradeMoneyRecordsClient.class);
    final IAccountClient accounts = mock(IAccountClient.class);
    final FirstDepositConfigVO config = new FirstDepositConfigVO();
    final Date start = new Date();
    JdbcTemplate db;

    @BeforeEach void setup() throws Exception {
        var source = new JdbcDataSource();
        source.setURL("jdbc:h2:mem:" + UUID.randomUUID() + ";MODE=MySQL;DB_CLOSE_DELAY=-1");
        db = new JdbcTemplate(source);
        db.execute("""
            CREATE TABLE activity_first_deposit_order (id bigint primary key, activity_order_no varchar(64), customer_uid varchar,
            email varchar, phone varchar, user_id bigint, trade_account_id bigint, signup_time timestamp, end_time timestamp,
            status boolean, total_recharge_amount decimal(24,8), remaining_reward_amount decimal(24,8),
            total_claimed_amount decimal(24,8), remaining_trade_volume decimal(24,8) default 0, total_trade_volume decimal(24,8),
            trade_order_num bigint default 0, create_time timestamp, update_time timestamp)
            """);
        db.execute("""
            CREATE TABLE activity_first_deposit_order_detail (id bigint primary key, activity_order_no varchar(64), trade_order_no varchar(64), close_order_id bigint unique,
            symbol varchar, symbol_group_id bigint, symbol_group_name varchar, trade_volume decimal(24,8), settle_trade_volume decimal(24,8),
            claimed_amount decimal(24,8), status boolean, create_time timestamp, update_time timestamp)
            """);
        db.execute("CREATE TABLE activity_first_deposit_credit (money_record_id bigint primary key, activity_order_no varchar(64))");
        var cfg = new MybatisConfiguration();
        cfg.addMapper(FirstDepositOrderMapper.class);
        cfg.addMapper(FirstDepositOrderDetailMapper.class);
        var factory = new MybatisSqlSessionFactoryBean();
        factory.setConfiguration(cfg);
        factory.setDataSource(source);
        var sessions = new SqlSessionTemplate(factory.getObject());
        inject("transactions", new TransactionTemplate(new DataSourceTransactionManager(source)));
        inject("firstDepositOrderMapper", sessions.getMapper(FirstDepositOrderMapper.class));
        var details = sessions.getMapper(FirstDepositOrderDetailMapper.class);
        var detailService = mock(IFirstDepositOrderDetailService.class);
        when(detailService.getOne(any())).thenAnswer(c -> details.selectOne(c.getArgument(0)));
        when(detailService.count(any())).thenAnswer(c -> details.selectCount(c.getArgument(0)));
        when(detailService.save(any())).thenAnswer(c -> details.insert((org.trade.activity.entity.FirstDepositOrderDetailEntity)c.getArgument(0)) == 1);
        inject("firstDepositOrderDetailService", detailService);
        inject("tradeMoneyRecordsClient", ledger);
        inject("accountClient", accounts);
        var users = mock(IUserClient.class);
        when(users.userInfoById(2L)).thenReturn(R.data(new User()));
        inject("userClient", users);
        config.setActivitySwitch(true);
        config.setMinRechargeAmount(new BigDecimal("100"));
        config.setRewardPercentage(BigDecimal.TEN);
        config.setActivityDuration(30);
        config.setVarietyRewards("[{\"symbolGroupId\":4,\"rewardAmount\":3}]");
        var configs = mock(IFirstDepositConfigService.class);
        when(configs.firstDepositConfigQuery()).thenReturn(config);
        inject("firstDepositConfigService", configs);
    }

    void inject(String name, Object value) throws Exception {
        var field = service.getClass().getDeclaredField(name);
        field.setAccessible(true);
        field.set(service, value);
    }

    MoneyRecordsVO record(long id, String orderNo, String amount, long offset) {
        var row = new MoneyRecordsVO();
        row.setId(id); row.setAccountId(3L); row.setOrderNo(orderNo); row.setMoney(new BigDecimal(amount));
        row.setCreateTime(new Date(start.getTime() + offset));
        return row;
    }

    DepositParamVO event(String no) {
        var e = new DepositParamVO();
        e.setUserId(2L); e.setTradeAccountId(3L); e.setOrderNo(no); e.setBaseReceiptAmount(new BigDecimal("100"));
        return e;
    }

    void enrol() {
        when(ledger.getUserMoneyByType(any())).thenReturn(R.data(List.of(record(1, "a", "100", 0))));
        assertTrue(service.activityOrderHandler(event("a")));
    }

    TradeRecordsMsgDTO close(long id, String lots) {
        var t = new TradeRecordsMsgDTO();
        t.setUserId(2L); t.setTradeAccountId(3L); t.setOrderId(id); t.setBagOrderId(90L);
        t.setTradeVolume(new BigDecimal(lots)); t.setOrderVolume(new BigDecimal(lots).setScale(4));
        t.setSymbolGroupId(4L);
        return t;
    }

    void amount(String query, String expected) {
        assertEquals(0, new BigDecimal(expected).compareTo(db.queryForObject(query, BigDecimal.class)));
    }

    @Test void replayDistinctEqualDepositsAndWindowBoundary() throws Exception {
        enrol();
        var a = record(1, "a", "100", 0);
        var b = record(2, "b", "100", 10);
        var late = record(3, "c", "100", 86_400_000);
        when(ledger.getUserMoneyByType(any())).thenReturn(R.data(List.of(late, b, a)));
        service.activityOrderHandler(event("a"));
        amount("SELECT total_recharge_amount FROM activity_first_deposit_order", "100");
        var pool = Executors.newFixedThreadPool(4);
        try {
            Callable<Boolean> duplicate = () -> service.activityOrderHandler(event("b"));
            for (var task : pool.invokeAll(List.of(duplicate, duplicate, duplicate, duplicate))) assertTrue(task.get());
        } finally { pool.shutdownNow(); }
        service.activityOrderHandler(event("c"));
        amount("SELECT remaining_reward_amount FROM activity_first_deposit_order", "20");
        amount("SELECT COUNT(*) FROM activity_first_deposit_credit", "2");
    }

    @Test void manualLegacyMessagesAndPreUpgradeTotals() {
        var first = record(1, null, "100", 0);
        when(ledger.getUserMoneyByType(any())).thenReturn(R.data(List.of(first)));
        service.activityOrderHandler(event(null));
        db.update("DELETE FROM activity_first_deposit_credit");
        service.activityOrderHandler(event(null));
        amount("SELECT remaining_reward_amount FROM activity_first_deposit_order", "10");
        when(ledger.getUserMoneyByType(any())).thenReturn(R.data(List.of(first, record(2, null, "100", 1000))));
        service.activityOrderHandler(event(null));
        service.activityOrderHandler(event(null));
        amount("SELECT remaining_reward_amount FROM activity_first_deposit_order", "20");
    }

    @Test void oldTotalsThatCannotBeAttributedRequireReconciliation() {
        enrol();
        db.update("DELETE FROM activity_first_deposit_credit");
        db.update("UPDATE activity_first_deposit_order SET total_recharge_amount=155");
        when(ledger.getUserMoneyByType(any())).thenReturn(R.data(List.of(
            record(1, "a", "100", 0), record(2, "b", "100", 1000))));
        assertThrows(IllegalStateException.class, () -> service.activityOrderHandler(event("b")));
        amount("SELECT remaining_reward_amount FROM activity_first_deposit_order", "10");
        amount("SELECT COUNT(*) FROM activity_first_deposit_credit", "0");
    }

    @Test void reversedDeliveryAndRetryStillCreditBothDistinctPostings() {
        config.setUpdateTime(new Date(start.getTime()-1000));
        when(ledger.getUserMoneyByType(any())).thenReturn(R.data(List.of(
            record(2, "b", "100", 500), record(1, "a", "100", 0))));
        service.activityOrderHandler(event("b"));
        service.activityOrderHandler(event("a"));
        service.activityOrderHandler(event("b"));
        amount("SELECT remaining_reward_amount FROM activity_first_deposit_order", "20");
        amount("SELECT COUNT(*) FROM activity_first_deposit_credit", "2");
    }

    @Test void concurrentClosesCapReservationAndNeverRequestZero() throws Exception {
        enrol();
        db.update("UPDATE activity_first_deposit_order SET remaining_reward_amount=1");
        when(accounts.settleFirstDepositReward(anyLong())).thenReturn(R.data(true));
        var pool = Executors.newFixedThreadPool(2);
        try {
            Callable<Boolean> one = () -> service.tradeOrderHandler(close(80, "1"));
            Callable<Boolean> two = () -> service.tradeOrderHandler(close(81, "1"));
            for (var result : pool.invokeAll(List.of(one, two))) assertTrue(result.get());
        } finally { pool.shutdownNow(); }
        amount("SELECT remaining_reward_amount FROM activity_first_deposit_order", "0");
        amount("SELECT SUM(claimed_amount) FROM activity_first_deposit_order_detail", "1");
        verify(accounts, times(1)).settleFirstDepositReward(anyLong());
    }

    @Test void fractionalReplayAndPendingCreditSurviveLostResponseAndDisable() {
        enrol();
        service.tradeOrderHandler(close(70, "0.4"));
        service.tradeOrderHandler(close(70, "0.4"));
        amount("SELECT remaining_trade_volume FROM activity_first_deposit_order", "0.4");
        when(accounts.settleFirstDepositReward(anyLong())).thenThrow(new IllegalStateException("lost reply")).thenReturn(R.data(true));
        assertThrows(IllegalStateException.class, () -> service.tradeOrderHandler(close(71, "0.6")));
        config.setActivitySwitch(false);
        assertTrue(service.tradeOrderHandler(close(71, "0.6")));
        long id = db.queryForObject("SELECT id FROM activity_first_deposit_order_detail WHERE status=false", Long.class);
        verify(accounts, times(2)).settleFirstDepositReward(id);
        amount("SELECT remaining_reward_amount FROM activity_first_deposit_order", "7");
        amount("SELECT SUM(settle_trade_volume) FROM activity_first_deposit_order_detail", "1");
    }
}
