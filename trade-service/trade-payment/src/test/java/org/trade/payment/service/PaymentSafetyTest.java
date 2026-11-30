package org.trade.payment.service;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import org.junit.jupiter.api.Test;
import org.springblade.core.tool.api.R;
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

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class PaymentSafetyTest {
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
        channel.setChannelNo("synthetic-currency"); return channel;
    }

    @Test void failedDepositNeverCallsBalanceOrFirstDepositActivity() throws Exception {
        var service = new DepositOrderServiceImpl();
        var mapper = mock(DepositOrderMapper.class);
        var order = new DepositOrderEntity(); order.setId(1L); order.setChannelId(2L);
        order.setStatus(DOrdrderSatusEnum.WAIT); order.setAddress("synthetic-address"); order.setChannelNo("synthetic-currency");
        when(mapper.selectOne(any(), anyBoolean())).thenReturn(order);
        when(mapper.updateById(any(DepositOrderEntity.class))).thenReturn(1);
        var channels = mock(IChannelConfigService.class); when(channels.getById(any())).thenReturn(channel());
        var accounts = mock(IAccountClient.class); var rabbit = mock(RabbitTemplate.class);
        inject(service, "baseMapper", mapper); inject(service, "accountClient", accounts);
        inject(service, "channelConfigService", channels); inject(service, "rabbitTemplate", rabbit);
        inject(service, "rechargeAddressService", mock(IRechargeAddressService.class));
        inject(service, "jdbc", mock(JdbcTemplate.class));
        var callback = new CallbackRechargeLogDTO(); callback.setPid("synthetic-project"); callback.setStatus(2);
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
        var accounts = mock(IAccountClient.class); when(accounts.payAccountChange(any())).thenReturn(R.data(new AccountEntity()));
        var redis = mock(RedisTemplate.class); when(redis.opsForValue()).thenReturn(mock(ValueOperations.class));
        var users = mock(IUserClient.class); when(users.userInfoById(3L)).thenReturn(R.data(new User()));
        inject(service, "baseMapper", mapper); inject(service, "channelConfigService", channels);
        inject(service, "accountClient", accounts); inject(service, "redisTemplate", redis);
        inject(service, "userClient", users); inject(service, "rabbitTemplate", mock(RabbitTemplate.class));
        var callback = new CallbackWithdrawalLogDTO(); callback.setThird_party_id("synthetic-withdrawal");
        callback.setPid("synthetic-project"); callback.setChain_id("195"); callback.setCurrency("synthetic-currency"); callback.setStatus(7);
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
        assertThrows(IllegalArgumentException.class, () -> PaymentValidation.rate(null));
        var rate = new ExchangeRateEntity(); rate.setExchangeRatio(BigDecimal.ZERO);
        assertThrows(IllegalArgumentException.class, () -> PaymentValidation.rate(rate));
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
