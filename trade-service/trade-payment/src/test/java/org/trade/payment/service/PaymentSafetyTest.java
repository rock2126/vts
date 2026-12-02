package org.trade.payment.service;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import org.junit.jupiter.api.Test;
import org.springblade.core.tool.api.R;
import org.springblade.common.utils.I18nUtil;
import org.springblade.system.entity.User;
import org.springblade.system.feign.IUserClient;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.ValueOperations;
import org.springframework.jdbc.core.JdbcTemplate;
import org.trade.core.entity.AccountEntity;
import org.trade.core.enums.MoneyRecordsType;
import org.trade.core.feign.IAccountClient;
import org.trade.core.vo.PayAccountChangeVO;
import org.trade.payment.common.PaymentValidation;
import org.trade.payment.dto.*;
import org.trade.payment.entity.*;
import org.trade.payment.enums.*;
import org.trade.payment.mapper.*;
import org.trade.payment.service.impl.*;

import java.lang.reflect.Field;
import java.math.BigDecimal;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class PaymentSafetyTest {
    @Test void depositRemainsValidAtFourMinutesAndExpiresAfterFive() throws Exception {
        var service = new DepositOrderServiceImpl();
        var mapper = mock(DepositOrderMapper.class);
        var addresses = mock(IRechargeAddressService.class);
        var order = new DepositOrderEntity();
        order.setId(1L); order.setStatus(DOrdrderSatusEnum.WAIT);
        order.setPaymentType(ChanelPaymentTypeEnum.CHAIN);
        order.setCreateTime(new java.util.Date(System.currentTimeMillis() - 4 * 60_000));
        when(mapper.selectList(any(Wrapper.class))).thenReturn(java.util.List.of(order));
        when(mapper.selectById(1L)).thenReturn(order);
        when(mapper.updateById(any(DepositOrderEntity.class))).thenReturn(1);
        var address = new RechargeAddressEntity(); address.setStatus(1);
        when(addresses.getOne(any(Wrapper.class))).thenReturn(address);
        inject(service, "baseMapper", mapper); inject(service, "rechargeAddressService", addresses);
        inject(service, "time", 5);
        service.updateOrdertatus(null);
        assertEquals(DOrdrderSatusEnum.WAIT, order.getStatus());
        verifyNoInteractions(addresses);
        order.setCreateTime(new java.util.Date(System.currentTimeMillis() - 5 * 60_000 - 5_000));
        service.updateOrdertatus(null);
        assertEquals(DOrdrderSatusEnum.FAIL, order.getStatus());
        assertEquals(2, order.getReleaseStatus());
        assertEquals(0, address.getStatus());
    }

    @Test
    void skipsOverLimitResourceAndOccupiesOnlyTheNextEligibleAccount() throws Exception {
        var service = new DepositOrderServiceImpl();
        var resources = mock(IReceiveResourceService.class);
        var mapper = mock(DepositOrderMapper.class);
        inject(service, "receiveResourceService", resources);
        inject(service, "baseMapper", mapper);

        var channel = new ChannelConfigEntity();
        channel.setId(7L);
        var order = new DepositOrderEntity();
        order.setReceiptAmount(BigDecimal.TEN);
        var first = new ReceiveResource();
        first.setId(1L);
        first.setTotalLimitAmount(BigDecimal.TEN);
        var second = new ReceiveResource();
        second.setId(2L);
        when(resources.getByChannelId(7L, null)).thenReturn(List.of(first, second));
        when(resources.getByChannelId(7L, Set.of(1L))).thenReturn(List.of(second));
        var select = DepositOrderServiceImpl.class.getDeclaredMethod("getReceiveResource", ChannelConfigEntity.class, DepositOrderEntity.class);
        select.setAccessible(true);
        try (var translations = mockStatic(I18nUtil.class)) {
            assertSame(second, select.invoke(service, channel, order));
        }
        assertEquals(ReceiveEnum.OCCUPY, second.getStatus());
        verify(resources).updateById(second);
        verify(resources, never()).updateById(first);
    }

    static void inject(Object target, String fieldName, Object value) throws Exception {
        Class<?> type = target.getClass();
        while (type != null) {
            try { Field field = type.getDeclaredField(fieldName); field.setAccessible(true); field.set(target, value); return; }
            catch (NoSuchFieldException ignored) { type = type.getSuperclass(); }
        }
        throw new NoSuchFieldException(fieldName);
    }

    static ChannelConfigEntity channel() {
        var channel = new ChannelConfigEntity(); channel.setId(2L); channel.setStatus(ChannelStatusEnum.OPEN);
        channel.setChannelMenchantNo("synthetic-project"); channel.setChannelApiKey("synthetic-test-key");
        channel.setChannelApiUrl("https://synthetic.invalid"); channel.setChannelNoValue("195");
        channel.setChannelNo("synthetic-currency"); channel.setSymbol("synthetic-currency"); channel.setChannelTokenId("test-token"); return channel;
    }

    @Test void successfulDepositCreditsOnceAndReleasesInternalChannelAddress() throws Exception {
        var service = new DepositOrderServiceImpl(); var mapper = mock(DepositOrderMapper.class);
        var order = new DepositOrderEntity(); order.setId(1L); order.setChannelId(2L); order.setUserId(3L);
        order.setCreateTime(new java.util.Date());
        order.setBaseOrderAmount(new BigDecimal("120"));
        order.setOrderAmount(new BigDecimal("120"));
        order.setTradeAccountId(4L); order.setOrderNo("synthetic-deposit"); order.setStatus(DOrdrderSatusEnum.WAIT);
        order.setAddress("synthetic-address"); order.setChannelNo("internal-trc20"); order.setExchangeRate(BigDecimal.ONE);
        when(mapper.selectOne(any(), anyBoolean())).thenReturn(order);
        when(mapper.updateById(any(DepositOrderEntity.class))).thenReturn(1);
        var channel = channel(); channel.setSingleAmountMin(BigDecimal.ONE); channel.setSingleAmountMax(new BigDecimal("1000"));
        var channels = mock(IChannelConfigService.class); when(channels.getById(any())).thenReturn(channel);
        when(channels.list(any(Wrapper.class))).thenReturn(java.util.List.of(channel));
        var accounts = mock(IAccountClient.class); when(accounts.payAccountChange(any())).thenReturn(R.data(new AccountEntity()));
        var redis = mock(RedisTemplate.class); when(redis.opsForValue()).thenReturn(mock(ValueOperations.class));
        var users = mock(IUserClient.class); when(users.userInfoById(3L)).thenReturn(R.data(new User()));
        var addresses = mock(IRechargeAddressService.class);
        var address = new RechargeAddressEntity(); address.setId(7L); address.setStatus(1);
        when(addresses.getOne(any(com.baomidou.mybatisplus.core.conditions.Wrapper.class))).thenReturn(address);
        var ds = new org.h2.jdbcx.JdbcDataSource(); ds.setURL("jdbc:h2:mem:" + java.util.UUID.randomUUID() + ";MODE=MySQL;DB_CLOSE_DELAY=-1");
        var jdbc = new JdbcTemplate(ds);
        jdbc.execute("CREATE TABLE payment_deposit_receipt (receipt_key varchar(64) PRIMARY KEY, order_no varchar(128))");
        jdbc.execute("CREATE TABLE payment_deposit_order (order_no varchar(128), txid varchar(128), symbol varchar(64), channel_no_value varchar(64), status int)");
        inject(service, "baseMapper", mapper); inject(service, "channelConfigService", channels);
        inject(service, "accountClient", accounts); inject(service, "redisTemplate", redis);
        inject(service, "userClient", users); inject(service, "rabbitTemplate", mock(RabbitTemplate.class));
        inject(service, "rechargeAddressService", addresses); inject(service, "jdbc", jdbc);
        inject(service, "time", 5);
        inject(service, "wsMsgTypeService", mock(org.trade.payment.common.IWsMsgTypeService.class));
        var callback = new CallbackRechargeLogDTO(); callback.setPid("synthetic-project"); callback.setChain_id("195");
        callback.setToken_id("test-token"); callback.setCurrency("USDT-TRC20"); callback.setStatus(1);
        callback.setAddress("synthetic-address"); callback.setTxid("synthetic-hash"); callback.setCid("synthetic-cid"); callback.setAmount("100");
        try (var translations = mockStatic(org.springblade.common.utils.I18nUtil.class)) {
            callback.setBlock_time(String.valueOf(order.getCreateTime().getTime() / 1000 - 60));
            assertThrows(IllegalArgumentException.class, () -> service.depositOrder(callback));
            verifyNoInteractions(accounts);
            callback.setBlock_time(String.valueOf(order.getCreateTime().getTime() / 1000));
            assertNotNull(service.depositOrder(callback));
            callback.setCurrency("USDT"); // A retry with another display label is the same on-chain receipt.
            assertNull(service.depositOrder(callback));
        }
        var posting = org.mockito.ArgumentCaptor.forClass(PayAccountChangeVO.class);
        verify(accounts, times(1)).payAccountChange(posting.capture());
        assertEquals(MoneyRecordsType.DEPOSIT, posting.getValue().getType());
        assertEquals(0, new BigDecimal("100").compareTo(posting.getValue().getMoney()));
        assertEquals(0, new BigDecimal("120").compareTo(order.getBaseOrderAmount()));
        assertEquals(0, new BigDecimal("100").compareTo(order.getBaseReceiptAmount()));
        assertEquals(0, address.getStatus());
        var addressQuery = org.mockito.ArgumentCaptor.forClass(com.baomidou.mybatisplus.core.conditions.Wrapper.class);
        verify(addresses).getOne(addressQuery.capture());
        var query = (com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<?>) addressQuery.getValue();
        query.getSqlSegment();
        assertTrue(query.getParamNameValuePairs().containsValue("internal-trc20"));
    }

    @Test void failedDepositNeverCallsBalanceOrFirstDepositActivity() throws Exception {
        var service = new DepositOrderServiceImpl();
        var mapper = mock(DepositOrderMapper.class);
        var order = new DepositOrderEntity(); order.setId(1L); order.setChannelId(2L);
        order.setStatus(DOrdrderSatusEnum.WAIT); order.setAddress("synthetic-address"); order.setChannelNo("synthetic-currency");
        when(mapper.selectOne(any(), anyBoolean())).thenReturn(order);
        when(mapper.updateById(any(DepositOrderEntity.class))).thenReturn(1);
        var channels = mock(IChannelConfigService.class); when(channels.getById(any())).thenReturn(channel());
        when(channels.list(any(Wrapper.class))).thenReturn(java.util.List.of(channel()));
        var accounts = mock(IAccountClient.class); var rabbit = mock(RabbitTemplate.class);
        inject(service, "baseMapper", mapper); inject(service, "accountClient", accounts);
        inject(service, "channelConfigService", channels); inject(service, "rabbitTemplate", rabbit);
        inject(service, "rechargeAddressService", mock(IRechargeAddressService.class));
        inject(service, "jdbc", mock(JdbcTemplate.class));
        var callback = new CallbackRechargeLogDTO(); callback.setToken_id("test-token"); callback.setPid("synthetic-project"); callback.setStatus(2);
        callback.setAmount("100"); // A failed notification with a positive amount must still never credit.
        service.depositOrderHandler(callback);
        assertEquals(DOrdrderSatusEnum.FAIL, order.getStatus());
        verifyNoInteractions(accounts, rabbit);
    }

    @Test void failedPayoutRefundsPositiveAmountAndIgnoresRepeatedFinalCallback() throws Exception {
        var service = new WithdrawalOrderServiceImpl(); var mapper = mock(WithdrawalOrderMapper.class);
        var order = new WithdrawalOrderEntity(); order.setId(1L); order.setChannelId("2"); order.setUserId(3L);
        order.setTradeAccountId(4L); order.setOrderNo("synthetic-withdrawal"); order.setStatus(WOrdrderSatusEnum.WITHDRAW);
        order.setBaseOrderAmount(new BigDecimal("100")); order.setBaseReceiptAmount(new BigDecimal("99"));
        when(mapper.selectOne(any(), anyBoolean())).thenReturn(order); when(mapper.updateById(any(WithdrawalOrderEntity.class))).thenReturn(1);
        var channels = mock(IChannelConfigService.class); when(channels.getById(any())).thenReturn(channel());
        when(channels.list(any(Wrapper.class))).thenReturn(java.util.List.of(channel()));
        var accounts = mock(IAccountClient.class); when(accounts.payAccountChange(any())).thenReturn(R.data(new AccountEntity()));
        var redis = mock(RedisTemplate.class); when(redis.opsForValue()).thenReturn(mock(ValueOperations.class));
        var users = mock(IUserClient.class); when(users.userInfoById(3L)).thenReturn(R.data(new User()));
        inject(service, "baseMapper", mapper); inject(service, "channelConfigService", channels);
        inject(service, "accountClient", accounts); inject(service, "redisTemplate", redis);
        inject(service, "userClient", users); inject(service, "rabbitTemplate", mock(RabbitTemplate.class));
        var callback = new CallbackWithdrawalLogDTO(); callback.setThird_party_id("synthetic-withdrawal");
        callback.setToken_id("test-token"); callback.setPid("synthetic-project"); callback.setChain_id("195"); callback.setCurrency("synthetic-currency"); callback.setStatus(7);
        try (var translations = mockStatic(org.springblade.common.utils.I18nUtil.class)) {
            service.withdrawalOrderHandler(callback); service.withdrawalOrderHandler(callback);
        }
        var capture = org.mockito.ArgumentCaptor.forClass(PayAccountChangeVO.class);
        verify(accounts, times(1)).payAccountChange(capture.capture());
        assertEquals(MoneyRecordsType.BACK, capture.getValue().getType());
        assertEquals(0, capture.getValue().getMoney().compareTo(new BigDecimal("100")));
        assertEquals(WOrdrderSatusEnum.FAIL, order.getStatus());
    }

    @Test void rejectsClosedMissingAndUnconfiguredChannelsAndRates() {
        assertThrows(IllegalArgumentException.class, () -> PaymentValidation.channel(null));
        var channel = channel(); channel.setStatus(null);
        assertThrows(IllegalArgumentException.class, () -> PaymentValidation.channel(channel));
        channel.setChannelApiKey(null);
        assertThrows(IllegalArgumentException.class, () -> PaymentValidation.cregis(channel));
        var noToken = channel(); noToken.setChannelTokenId(null);
        assertThrows(IllegalArgumentException.class, () -> PaymentValidation.payoutCurrency(noToken));
        assertThrows(IllegalArgumentException.class, () -> PaymentValidation.rate(null));
        var rate = new ExchangeRateEntity(); rate.setExchangeRatio(BigDecimal.ZERO);
        assertThrows(IllegalArgumentException.class, () -> PaymentValidation.rate(rate));
    }

    @Test void onlyReceiptsInsideTheFiveMinutePaymentWindowMatch() {
        var created = new java.util.Date(1_700_000_000_000L);
        assertDoesNotThrow(() -> PaymentValidation.depositTime("1700000000", created, 5));
        assertDoesNotThrow(() -> PaymentValidation.depositTime("1700000300", created, 5));
        assertThrows(IllegalArgumentException.class, () -> PaymentValidation.depositTime("1699999999", created, 5));
        assertThrows(IllegalArgumentException.class, () -> PaymentValidation.depositTime("1700000301", created, 5));
        assertThrows(IllegalArgumentException.class, () -> PaymentValidation.depositTime(null, created, 5));
        assertThrows(IllegalArgumentException.class, () -> PaymentValidation.depositTime("invalid", created, 5));
    }

    @Test void anotherUsersOrderCannotBeReadOrCancelled() throws Exception {
        var service = new DepositOrderServiceImpl(); var mapper = mock(DepositOrderMapper.class);
        var order = new DepositOrderEntity(); order.setId(1L); order.setUserId(99L);
        when(mapper.selectById(any())).thenReturn(order);
        when(mapper.selectOne(any(), anyBoolean())).thenReturn(order);
        inject(service, "baseMapper", mapper);
        try (var auth = mockStatic(org.springblade.core.secure.utils.AuthUtil.class);
             var translations = mockStatic(org.springblade.common.utils.I18nUtil.class)) {
            auth.when(org.springblade.core.secure.utils.AuthUtil::getUserId).thenReturn(1L);
            var search = new OrderSearchDTO(); search.setId(1L);
            assertThrows(IllegalArgumentException.class, () -> service.getOrderDetail(search));
            var cancel = new DepositOrderCancelDTO(); cancel.setId(1L);
            assertThrows(IllegalArgumentException.class, () -> service.cancelDepositOrdder(cancel));
            verify(mapper, never()).updateById(any(DepositOrderEntity.class));
        }
    }

    @Test void incompleteKycCannotReachPasswordCheckOrDebit() throws Exception {
        var service = new WithdrawalOrderServiceImpl(); var accounts = mock(IAccountClient.class);
        var account = new AccountEntity(); account.setClientId(1L);
        when(accounts.getAccount(any())).thenReturn(R.data(account));
        var clients = mock(org.trade.crm.feign.IClient.class);
        var client = new org.trade.crm.entity.ClientEntity(); client.setIsKycAuth(false); client.setIsBaseAuth(true);
        when(clients.getClientInfo(any())).thenReturn(R.data(client));
        var users = mock(IUserClient.class);
        inject(service, "accountClient", accounts); inject(service, "clientService", clients); inject(service, "userClient", users);
        try (var auth = mockStatic(org.springblade.core.secure.utils.AuthUtil.class);
             var translations = mockStatic(org.springblade.common.utils.I18nUtil.class)) {
            auth.when(org.springblade.core.secure.utils.AuthUtil::getUserId).thenReturn(1L);
            var request = new WithdrawalOrderAddDTO(); request.setTradeAccountId(4L); request.setBaseOrderAmount(new BigDecimal("100"));
            assertThrows(IllegalArgumentException.class, () -> service.createWithdrawalOrder(request));
            verifyNoInteractions(users);
            verify(accounts, never()).payAccountChange(any());
        }
    }
}
