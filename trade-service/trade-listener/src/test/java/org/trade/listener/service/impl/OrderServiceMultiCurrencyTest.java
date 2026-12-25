package org.trade.listener.service.impl;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springblade.common.constant.RedisKey;
import org.trade.core.entity.AccountEntity;
import org.trade.core.entity.AccountGroupEntity;
import org.trade.core.enums.MarginType;
import org.trade.core.enums.TradeDirection;
import org.trade.listener.conf.StaticCache;
import org.trade.listener.service.IExchangeSettlementService;

import java.lang.reflect.Field;
import java.math.BigDecimal;
import java.util.concurrent.ConcurrentHashMap;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

class OrderServiceMultiCurrencyTest {

	private static final Long EUR_ACCOUNT_ID = 900001L;
	private static final Long FALLBACK_ACCOUNT_ID = 900002L;
	private static final Long JPY_GROUP_ID = 900010L;
	private static final Long DEFAULT_ACCOUNT_ID = 900003L;

	@AfterEach
	void cleanupStaticCache() {
		StaticCache.accountMap.remove(EUR_ACCOUNT_ID);
		StaticCache.accountMap.remove(FALLBACK_ACCOUNT_ID);
		StaticCache.accountMap.remove(DEFAULT_ACCOUNT_ID);
		StaticCache.accountGroupMap.remove(JPY_GROUP_ID);
		StaticCache.accountCrossProfitMap.remove(RedisKey.BAG_ORDER_CROSS + ":" + EUR_ACCOUNT_ID);
		StaticCache.accountCrossProfitMap.remove(RedisKey.BAG_ORDER_CROSS + ":" + FALLBACK_ACCOUNT_ID);
		StaticCache.accountCrossProfitMap.remove(RedisKey.BAG_ORDER_CROSS + ":" + DEFAULT_ACCOUNT_ID);
	}

	private static void setField(Object target, String name, Object value) throws Exception {
		Field field = target.getClass().getDeclaredField(name);
		field.setAccessible(true);
		field.set(target, value);
	}

	@Test
	void profitOrLossUsesAccountAndGroupSettlementCurrencyWithUsdFallback() throws Exception {
		OrderServiceImpl orderService = new OrderServiceImpl();
		IExchangeSettlementService settlementService = mock(IExchangeSettlementService.class);
		setField(orderService, "exchangeSettlementService", settlementService);

		// 1. Account currency EUR converts USD profit -> EUR
		AccountEntity eurAccount = new AccountEntity();
		eurAccount.setId(EUR_ACCOUNT_ID);
		eurAccount.setCurrencyUnit("EUR");
		StaticCache.accountMap.put(EUR_ACCOUNT_ID, eurAccount);
		seedCrossPosition(EUR_ACCOUNT_ID, "EURUSD:1:1");

		when(settlementService.exchangeSettlement(eq("USD"), argThat(v -> v != null && v.compareTo(new BigDecimal("110")) == 0), eq("EUR")))
			.thenReturn(new BigDecimal("100"));

		orderService.profitOrLoss(1L, EUR_ACCOUNT_ID, 1L, "EURUSD", TradeDirection.BUY, MarginType.CROSS_MARGIN,
			new BigDecimal("1.0000"), new BigDecimal("0.01"), BigDecimal.ZERO, BigDecimal.ZERO,
			100000, "USD", new BigDecimal("1.1100"), new BigDecimal("1.1100"));

		verify(settlementService).exchangeSettlement(eq("USD"), argThat(v -> v != null && v.compareTo(new BigDecimal("110")) == 0), eq("EUR"));
		assertEquals(0, new BigDecimal("100").compareTo(orderService.getAccountCrossProfit(EUR_ACCOUNT_ID)));

		// 2. Account currency blank -> falls back to AccountGroup JPY
		AccountEntity fallbackAccount = new AccountEntity();
		fallbackAccount.setId(FALLBACK_ACCOUNT_ID);
		fallbackAccount.setAccountGroupId(JPY_GROUP_ID);
		fallbackAccount.setCurrencyUnit(" ");
		StaticCache.accountMap.put(FALLBACK_ACCOUNT_ID, fallbackAccount);

		AccountGroupEntity jpyGroup = new AccountGroupEntity();
		jpyGroup.setId(JPY_GROUP_ID);
		jpyGroup.setCurrencyUnit("JPY");
		StaticCache.accountGroupMap.put(JPY_GROUP_ID, jpyGroup);
		seedCrossPosition(FALLBACK_ACCOUNT_ID, "EURUSD:" + JPY_GROUP_ID + ":2");

		when(settlementService.exchangeSettlement(eq("USD"), argThat(v -> v != null && v.compareTo(new BigDecimal("110")) == 0), eq("JPY")))
			.thenReturn(new BigDecimal("16500"));

		orderService.profitOrLoss(2L, FALLBACK_ACCOUNT_ID, JPY_GROUP_ID, "EURUSD", TradeDirection.BUY, MarginType.CROSS_MARGIN,
			new BigDecimal("1.0000"), new BigDecimal("0.01"), BigDecimal.ZERO, BigDecimal.ZERO,
			100000, "USD", new BigDecimal("1.1100"), new BigDecimal("1.1100"));

		verify(settlementService).exchangeSettlement(eq("USD"), argThat(v -> v != null && v.compareTo(new BigDecimal("110")) == 0), eq("JPY"));
		assertEquals(0, new BigDecimal("16500").compareTo(orderService.getAccountCrossProfit(FALLBACK_ACCOUNT_ID)));

		// 3. No account/group currency -> defaults to USD (same as profitCurrency, no exchange call)
		IExchangeSettlementService untouchedSettlement = mock(IExchangeSettlementService.class);
		setField(orderService, "exchangeSettlementService", untouchedSettlement);
		AccountEntity defaultAccount = new AccountEntity();
		defaultAccount.setId(DEFAULT_ACCOUNT_ID);
		StaticCache.accountMap.put(DEFAULT_ACCOUNT_ID, defaultAccount);
		seedCrossPosition(DEFAULT_ACCOUNT_ID, "EURUSD:null:3");

		orderService.profitOrLoss(3L, DEFAULT_ACCOUNT_ID, null, "EURUSD", TradeDirection.BUY, MarginType.CROSS_MARGIN,
			new BigDecimal("1.0000"), new BigDecimal("0.01"), BigDecimal.ZERO, BigDecimal.ZERO,
			100000, "USD", new BigDecimal("1.1100"), new BigDecimal("1.1100"));

		verifyNoInteractions(untouchedSettlement);
		assertEquals(0, new BigDecimal("110").compareTo(orderService.getAccountCrossProfit(DEFAULT_ACCOUNT_ID)));
	}

	@Test
	void listenerExchangeSettlementFallsBackToUsdWhenSettlementCurrencyBlank() {
		ExchangeSettlementServiceImpl settlement = new ExchangeSettlementServiceImpl();
		assertEquals(new BigDecimal("12.34"), settlement.exchangeSettlement("USD", new BigDecimal("12.34"), null));
		assertEquals(new BigDecimal("12.34"), settlement.exchangeSettlement("usd", new BigDecimal("12.34"), "  "));
	}

	private static void seedCrossPosition(Long accountId, String bagOrderKey) {
		ConcurrentHashMap<Object, Object> map = new ConcurrentHashMap<>();
		map.put(bagOrderKey, BigDecimal.ZERO);
		StaticCache.accountCrossProfitMap.put(RedisKey.BAG_ORDER_CROSS + ":" + accountId, map);
	}
}
