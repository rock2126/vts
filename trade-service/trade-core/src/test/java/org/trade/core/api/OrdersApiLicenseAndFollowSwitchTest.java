package org.trade.core.api;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springblade.common.utils.I18nUtil;
import org.trade.core.conf.InitRedisConfig;
import org.trade.core.entity.AccountEntity;
import org.trade.core.entity.OrdersEntity;
import org.trade.core.enums.AccountStatus;
import org.trade.core.enums.OrderType;
import org.trade.core.job.CollectMonthTradeAmountCron;
import org.trade.core.service.IAccountGroupSymbolsService;
import org.trade.core.service.IAccountService;
import org.trade.core.service.IBagOrderService;
import org.trade.core.service.IDelayUserService;
import org.trade.core.service.IHolidayService;
import org.trade.core.service.IOrdersService;
import org.trade.core.service.ITradeRecordsService;
import org.trade.core.serviceUtils.ICommonService;
import org.trade.core.vo.CollectTradeAmountVO;
import org.trade.core.vo.save.OrderCreateVO;

import java.lang.reflect.Field;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Collections;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class OrdersApiLicenseAndFollowSwitchTest {

	@AfterEach
	void resetMonthTradeAmount() {
		CollectMonthTradeAmountCron.updatePlatformMonthTradeAmount(BigDecimal.ZERO);
	}

	@Test
	void createOrderSucceedsByDefaultWhenLicenseAndFollowSwitchesAreDisabled() {
		IOrdersService ordersService = mock(IOrdersService.class);
		ICommonService commonService = mock(ICommonService.class);
		IAccountService accountService = mock(IAccountService.class);
		OrdersApiController api = new OrdersApiController(
			null, ordersService, null, commonService, accountService, null, null);

		AccountEntity followAccount = new AccountEntity();
		followAccount.setId(10L);
		followAccount.setStatus(AccountStatus.FOLLOW);
		when(accountService.getAccount(10L)).thenReturn(followAccount);
		when(commonService.operateAccountAuth(followAccount)).thenReturn(true);
		OrdersEntity created = new OrdersEntity();
		created.setId(1001L);
		when(ordersService.marketOrderLock(any())).thenReturn(created);

		OrderCreateVO req = new OrderCreateVO();
		req.setTradeAccountId(10L);
		req.setType(OrderType.MARKET_ORDER);

		try (var i18n = mockStatic(I18nUtil.class)) {
			i18n.when(() -> I18nUtil.language(anyString())).thenReturn("msg");
			var resp = api.createOrder(req);
			assertTrue(resp.isSuccess());
			assertEquals(1001L, resp.getData().getId());
		}
		verify(ordersService).marketOrderLock(req);
	}

	@Test
	void createOrderBlocksWhenLicenseEnabledAndExpiredOrOverMonthlyLimit() {
		IOrdersService ordersService = mock(IOrdersService.class);
		ICommonService commonService = mock(ICommonService.class);
		IAccountService accountService = mock(IAccountService.class);
		OrdersApiController api = new OrdersApiController(
			null, ordersService, null, commonService, accountService, null, null);
		api.setLicenseEnabled(true);

		OrderCreateVO openOrder = new OrderCreateVO();
		openOrder.setTradeAccountId(10L);
		openOrder.setType(OrderType.MARKET_ORDER);

		// Case 1: Expired tradeTimeLimit
		api.setLicenseTradeTimeLimit("2020-01-01 00:00:00");
		api.setLicenseTradeAmountLimit("1000000");
		IllegalArgumentException expiredEx = assertThrows(IllegalArgumentException.class, () -> api.createOrder(openOrder));
		assertTrue(expiredEx.getMessage().contains("交易时间过期"));

		// Case 2: Monthly trade amount exceeds limit
		api.setLicenseTradeTimeLimit("2099-12-31 23:59:59");
		api.setLicenseTradeAmountLimit("10000");
		CollectMonthTradeAmountCron.updatePlatformMonthTradeAmount(new BigDecimal("10000.01"));
		IllegalArgumentException limitEx = assertThrows(IllegalArgumentException.class, () -> api.createOrder(openOrder));
		assertTrue(limitEx.getMessage().contains("月交易额超出限制"));

		verifyNoInteractions(ordersService);

		// Case 3: Closing an existing position (executeOrderId != null) bypasses license block
		OrderCreateVO closeOrder = new OrderCreateVO();
		closeOrder.setExecuteOrderId(555L);
		closeOrder.setTradeAccountId(10L);
		closeOrder.setType(OrderType.MARKET_ORDER);
		AccountEntity activeAccount = new AccountEntity();
		activeAccount.setId(10L);
		activeAccount.setStatus(AccountStatus.ENABLE);
		when(accountService.getAccount(10L)).thenReturn(activeAccount);
		when(commonService.operateAccountAuth(activeAccount)).thenReturn(true);
		when(ordersService.marketOrderLock(closeOrder)).thenReturn(new OrdersEntity());

		try (var i18n = mockStatic(I18nUtil.class)) {
			i18n.when(() -> I18nUtil.language(anyString())).thenReturn("msg");
			assertTrue(api.createOrder(closeOrder).isSuccess());
		}
		verify(ordersService).marketOrderLock(closeOrder);
	}

	@Test
	void createOrderAllowsWhenLicenseEnabledAndWithinLimits() {
		IOrdersService ordersService = mock(IOrdersService.class);
		ICommonService commonService = mock(ICommonService.class);
		IAccountService accountService = mock(IAccountService.class);
		OrdersApiController api = new OrdersApiController(
			null, ordersService, null, commonService, accountService, null, null);
		api.setLicenseEnabled(true);
		api.setLicenseTradeTimeLimit("2099-12-31 23:59:59");
		api.setLicenseTradeAmountLimit("50000");
		CollectMonthTradeAmountCron.updatePlatformMonthTradeAmount(new BigDecimal("50000"));

		AccountEntity activeAccount = new AccountEntity();
		activeAccount.setId(20L);
		activeAccount.setStatus(AccountStatus.ENABLE);
		when(accountService.getAccount(20L)).thenReturn(activeAccount);
		when(commonService.operateAccountAuth(activeAccount)).thenReturn(true);
		when(ordersService.limitOrderLock(any())).thenReturn(new OrdersEntity());

		OrderCreateVO req = new OrderCreateVO();
		req.setTradeAccountId(20L);
		req.setType(OrderType.LIMIT_BUY_ORDER);

		try (var i18n = mockStatic(I18nUtil.class)) {
			i18n.when(() -> I18nUtil.language(anyString())).thenReturn("msg");
			assertTrue(api.createOrder(req).isSuccess());
		}
		verify(ordersService).limitOrderLock(req);
	}

	@Test
	void createOrderBlocksFollowAccountOnlyWhenFollowSwitchEnabled() {
		IOrdersService ordersService = mock(IOrdersService.class);
		ICommonService commonService = mock(ICommonService.class);
		IAccountService accountService = mock(IAccountService.class);
		OrdersApiController api = new OrdersApiController(
			null, ordersService, null, commonService, accountService, null, null);
		api.setFollowEnabled(true);

		AccountEntity followAccount = new AccountEntity();
		followAccount.setId(30L);
		followAccount.setStatus(AccountStatus.FOLLOW);
		when(accountService.getAccount(30L)).thenReturn(followAccount);

		OrderCreateVO req = new OrderCreateVO();
		req.setTradeAccountId(30L);
		req.setType(OrderType.MARKET_ORDER);

		try (var i18n = mockStatic(I18nUtil.class)) {
			i18n.when(() -> I18nUtil.language("core.follow_account_not_create_order"))
				.thenReturn("follow account cannot create order");
			IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> api.createOrder(req));
			assertEquals("follow account cannot create order", ex.getMessage());
		}
		verifyNoInteractions(ordersService);
	}

	@Test
	void collectMonthTradeAmountCronRespectsLicenseEnabledFlag() throws Exception {
		ITradeRecordsService tradeRecordsService = mock(ITradeRecordsService.class);
		CollectMonthTradeAmountCron cron = new CollectMonthTradeAmountCron();
		setField(cron, "tradeRecordsService", tradeRecordsService);

		// Disabled: no query
		setField(cron, "licenseEnabled", false);
		cron.collectMonthTradeAmount();
		verifyNoInteractions(tradeRecordsService);
		assertEquals(BigDecimal.ZERO, CollectMonthTradeAmountCron.getPlatformMonthTradeAmount());

		// Enabled: queries and updates monthly trade amount
		CollectTradeAmountVO vo = new CollectTradeAmountVO();
		vo.setTradeAmount(new BigDecimal("88888.50"));
		when(tradeRecordsService.collectTradeAmount(any(LocalDateTime.class), any(LocalDateTime.class))).thenReturn(vo);
		setField(cron, "licenseEnabled", true);
		cron.collectMonthTradeAmount();
		verify(tradeRecordsService, times(1)).collectTradeAmount(any(LocalDateTime.class), any(LocalDateTime.class));
		assertEquals(new BigDecimal("88888.50"), CollectMonthTradeAmountCron.getPlatformMonthTradeAmount());

		// Null result falls back cleanly to ZERO without NPE
		when(tradeRecordsService.collectTradeAmount(any(LocalDateTime.class), any(LocalDateTime.class))).thenReturn(null);
		cron.collectMonthTradeAmount();
		assertEquals(BigDecimal.ZERO, CollectMonthTradeAmountCron.getPlatformMonthTradeAmount());
	}

	@Test
	void initRedisConfigRespectsLicenseEnabledFlag() throws Exception {
		InitRedisConfig config = new InitRedisConfig();
		IHolidayService holidayService = mock(IHolidayService.class);
		IAccountGroupSymbolsService accountGroupSymbolsService = mock(IAccountGroupSymbolsService.class);
		IDelayUserService delayUserService = mock(IDelayUserService.class);
		IOrdersService ordersService = mock(IOrdersService.class);
		IBagOrderService bagOrderService = mock(IBagOrderService.class);
		ITradeRecordsService tradeRecordsService = mock(ITradeRecordsService.class);
		when(ordersService.list(any(Wrapper.class))).thenReturn(Collections.emptyList());
		when(bagOrderService.list(any(Wrapper.class))).thenReturn(Collections.emptyList());

		setField(config, "holidayService", holidayService);
		setField(config, "accountGroupSymbolsService", accountGroupSymbolsService);
		setField(config, "delayUserService", delayUserService);
		setField(config, "ordersService", ordersService);
		setField(config, "bagOrderService", bagOrderService);
		setField(config, "tradeRecordsService", tradeRecordsService);

		// Disabled: skips monthly trade amount query
		setField(config, "licenseEnabled", false);
		config.initRedisCache();
		verifyNoInteractions(tradeRecordsService);
		verify(holidayService, times(1)).clearOrUpdateRedisSymbolHoliday();

		// Enabled: initializes monthly trade amount
		CollectTradeAmountVO vo = new CollectTradeAmountVO();
		vo.setTradeAmount(new BigDecimal("12345.67"));
		when(tradeRecordsService.collectTradeAmount(any(LocalDateTime.class), any(LocalDateTime.class))).thenReturn(vo);
		setField(config, "licenseEnabled", true);
		config.initRedisCache();
		verify(tradeRecordsService, times(1)).collectTradeAmount(any(LocalDateTime.class), any(LocalDateTime.class));
		assertEquals(new BigDecimal("12345.67"), CollectMonthTradeAmountCron.getPlatformMonthTradeAmount());
	}

	private static void setField(Object target, String name, Object value) throws Exception {
		Field f = target.getClass().getDeclaredField(name);
		f.setAccessible(true);
		f.set(target, value);
	}
}
