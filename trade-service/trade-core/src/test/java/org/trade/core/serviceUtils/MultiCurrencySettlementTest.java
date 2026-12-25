package org.trade.core.serviceUtils;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;
import org.springblade.common.constant.RabbitMqConstant;
import org.springblade.common.constant.RedisKey;
import org.springblade.common.utils.I18nUtil;
import org.springblade.core.redis.cache.BladeRedis;
import org.springblade.core.tool.utils.SpringUtil;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.trade.core.dto.SymbolConfDTO;
import org.trade.core.dto.TradeRecordsCreateDTO;
import org.trade.core.entity.AccountEntity;
import org.trade.core.entity.AccountGroupEntity;
import org.trade.core.entity.BagOrderEntity;
import org.trade.core.entity.OrdersEntity;
import org.trade.core.entity.SymbolConfEntity;
import org.trade.core.entity.SymbolsEntity;
import org.trade.core.entity.TradeRecordsEntity;
import org.trade.core.enums.BagOrderStatus;
import org.trade.core.enums.MarginType;
import org.trade.core.enums.OrderMode;
import org.trade.core.enums.OrderType;
import org.trade.core.enums.SymbolCalculationType;
import org.trade.core.enums.TradeDirection;
import org.trade.core.enums.TradeType;
import org.trade.core.service.IAccountGroupService;
import org.trade.core.service.IAccountService;
import org.trade.core.service.ISymbolsService;
import org.trade.core.serviceUtils.impl.ExchangeSettlementServiceImpl;
import org.trade.core.serviceUtils.impl.MarginServiceImpl;
import org.trade.core.serviceUtils.impl.TradeServiceImpl;

import java.lang.reflect.Field;
import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.RETURNS_DEEP_STUBS;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

class MultiCurrencySettlementTest {

	private MockedStatic<I18nUtil> i18n;

	@BeforeEach
	void setupI18n() {
		i18n = mockStatic(I18nUtil.class, invocation -> "test");
	}

	@AfterEach
	void closeI18n() {
		i18n.close();
	}

	private static void setField(Object target, String name, Object value) throws Exception {
		Field field = target.getClass().getDeclaredField(name);
		field.setAccessible(true);
		field.set(target, value);
	}

	private static BigDecimal bd(String value) {
		return new BigDecimal(value);
	}

	private static void assertBdEquals(String expected, BigDecimal actual) {
		assertEquals(0, bd(expected).compareTo(actual),
			() -> "Expected " + expected + " but got " + actual);
	}

	private static SymbolConfEntity fixedMarginConf(String prepaymentCurrency, String profitCurrency, String initialMargin) {
		SymbolConfEntity conf = new SymbolConfEntity();
		conf.setPrepaymentCurrency(prepaymentCurrency);
		conf.setProfitCurrency(profitCurrency);
		conf.setContractSize(100000);
		conf.setCalculationType(SymbolCalculationType.FOREIGN_CURRENCY);
		conf.setTradeStep(bd("0.01"));
		conf.setMinTrade(bd("0.01"));
		conf.setMaxTrade(bd("100"));
		conf.setDepthOfMarket(0);
		conf.setPrepaymentConf("{\"mode\":\"fixed_margin\",\"fixed_margin\":{\"initial_margin\":" + initialMargin
			+ ",\"locked_position_margin\":500,\"is_unilateral\":false}}");
		return conf;
	}

	// ==================== ExchangeSettlementServiceImpl ====================

	@Test
	void exchangeSettlementSupportsUsdFallbackAndNonUsdCurrencies() {
		ExchangeSettlementServiceImpl settlement = new ExchangeSettlementServiceImpl();

		// Legacy USD fallback when settlementCurrency is null or blank
		assertBdEquals("-1", settlement.exchangeSettlementUsd("CAD", bd("-1.4"), null, "USDCAD,1.4"));
		assertBdEquals("1.3", settlement.exchangeSettlementUsd("GBP", bd("1"), "   ", "GBPUSD,1.3"));

		// USD -> EUR via EURUSD (divide)
		assertBdEquals("100", settlement.exchangeSettlementUsd("USD", bd("110"), "EUR", "EURUSD,1.1"));

		// EUR -> JPY via EURJPY (multiply)
		assertBdEquals("16000", settlement.exchangeSettlementUsd("EUR", bd("100"), "JPY", "EURJPY,160"));

		// JPY -> EUR via EURJPY (divide, scale 8 ROUND_DOWN)
		assertBdEquals("6.25", settlement.exchangeSettlementUsd("JPY", bd("1000"), "EUR", "EURJPY,160"));

		// Same currency short-circuit without symbol lookup
		assertBdEquals("250.75", settlement.exchangeSettlementUsd("EUR", bd("250.75"), "eur", null));
	}

	@Test
	void reverseSettlementSupportsUsdFallbackAndNonUsdCurrencies() {
		ExchangeSettlementServiceImpl settlement = new ExchangeSettlementServiceImpl();

		// Legacy USD -> CAD (multiply) and USD -> EUR (divide) with null/blank fallback
		assertBdEquals("14", settlement.usdExchangeSettlement(null, bd("10"), "CAD", "USDCAD,1.4"));
		assertBdEquals("10", settlement.usdExchangeSettlement("", bd("11"), "EUR", "EURUSD,1.1"));

		// EUR -> USD via EURUSD (multiply)
		assertBdEquals("110", settlement.usdExchangeSettlement("EUR", bd("100"), "USD", "EURUSD,1.1"));

		// JPY -> USD via USDJPY (divide)
		assertBdEquals("10", settlement.usdExchangeSettlement("JPY", bd("1500"), "USD", "USDJPY,150"));

		// Same currency short-circuit
		assertBdEquals("500", settlement.usdExchangeSettlement("JPY", bd("500"), "JPY", null));
	}

	@Test
	void exchangeSettlementFetchesLivePairRateForNonUsdTarget() throws Exception {
		ExchangeSettlementServiceImpl settlement = new ExchangeSettlementServiceImpl();
		ISymbolsService symbolsService = mock(ISymbolsService.class);
		BladeRedis bladeRedis = mock(BladeRedis.class, RETURNS_DEEP_STUBS);
		setField(settlement, "symbolsService", symbolsService);
		setField(settlement, "bladeRedis", bladeRedis);

		SymbolsEntity eurUsd = new SymbolsEntity();
		eurUsd.setSymbol("EURUSD");
		when(symbolsService.getSymbol("USDEUR")).thenReturn(null);
		when(symbolsService.getSymbol("EURUSD")).thenReturn(eurUsd);
		when(bladeRedis.getHashOps().get(RedisKey.MARKET_LATEST_PRICE, "EURUSD"))
			.thenReturn("{\"priceData\":{\"sell\":1.25}}");

		assertBdEquals("80", settlement.exchangeSettlementUsd("USD", bd("100"), "EUR", null));
	}

	// ==================== MarginServiceImpl ====================

	@Test
	void computeOrderBaseMarginAndVolumeRespectAccountCurrencyWithUsdFallback() throws Exception {
		MarginServiceImpl marginService = new MarginServiceImpl();
		ExchangeSettlementServiceImpl settlement = new ExchangeSettlementServiceImpl();
		setField(marginService, "exchangeSettlementService", settlement);

		SymbolConfEntity usdPrepayConf = fixedMarginConf("USD", "USD", "1100");
		String confJson = JSON.toJSONString(usdPrepayConf);

		// Default USD (4-arg / null currency): no conversion
		assertBdEquals("1100", marginService.computeOrderBaseMargin(bd("1"), null, usdPrepayConf, bd("1.1")));
		assertBdEquals("1100", marginService.computeOrderBaseMargin(bd("1"), null, usdPrepayConf, bd("1.1"), null, null));

		// EUR account: 1100 USD / 1.1 = 1000 EUR
		assertBdEquals("1000", marginService.computeOrderBaseMargin(bd("1"), null, confJson, bd("1.1"), "EURUSD,1.1", "EUR"));

		// JPY account: 1100 USD * 150 = 165000 JPY
		assertBdEquals("165000", marginService.computeOrderBaseMargin(bd("1"), null, confJson, bd("1.1"), "USDJPY,150", "JPY"));

		// Reverse: EUR account baseMargin 1000 EUR -> 1100 USD -> 1.00 lot
		assertBdEquals("1", marginService.baseMarginComputeVolume(bd("1000"), null, confJson, bd("1.1"), "EURUSD,1.1", "EUR"));

		// Reverse: JPY account baseMargin 165000 JPY -> 1100 USD -> 1.00 lot
		assertBdEquals("1", marginService.baseMarginComputeVolume(bd("165000"), null, confJson, bd("1.1"), "USDJPY,150", "JPY"));

		// Reverse: Default USD fallback
		assertBdEquals("1", marginService.baseMarginComputeVolume(bd("1100"), null, confJson, bd("1.1")));
	}

	@Test
	void accountCrossAndIsolatedMarginResolveCurrencyFromAccountAndGroupFallback() throws Exception {
		MarginServiceImpl marginService = new MarginServiceImpl();
		ExchangeSettlementServiceImpl settlement = new ExchangeSettlementServiceImpl();
		IRedisService redisService = mock(IRedisService.class);
		ICacheService cacheService = mock(ICacheService.class);
		IAccountGroupService accountGroupService = mock(IAccountGroupService.class);

		setField(marginService, "exchangeSettlementService", settlement);
		setField(marginService, "redisService", redisService);
		setField(marginService, "cacheService", cacheService);
		setField(marginService, "accountGroupService", accountGroupService);

		SymbolConfEntity usdPrepayConf = fixedMarginConf("USD", "USD", "1100");
		String confJson = JSON.toJSONString(usdPrepayConf);

		// Case 1: Account has EUR directly -> cross fixed_margin HEDGING converts USD -> EUR
		AccountEntity eurAccount = new AccountEntity();
		eurAccount.setId(101L);
		eurAccount.setAccountGroupId(10L);
		eurAccount.setCurrencyUnit("EUR");
		when(cacheService.cacheAccount(101L)).thenReturn(JSON.toJSONString(eurAccount));
		when(redisService.getBagOrderCross(101L)).thenReturn(List.of());

		TradeRecordsEntity hedgeTrade = new TradeRecordsEntity();
		hedgeTrade.setSymbol("XAUUSD");
		hedgeTrade.setMode(OrderMode.LOCKED_POSITION);
		hedgeTrade.setBuySell(TradeDirection.BUY);
		hedgeTrade.setTradingVolume(bd("1"));
		hedgeTrade.setStartPrice(bd("2000"));
		hedgeTrade.setRemark(confJson);

		assertBdEquals("1000", marginService.accountCrossMargin(101L, List.of(hedgeTrade), "EURUSD,1.1"));

		// Case 2: Account currencyUnit is blank, falls back to AccountGroup JPY -> isolated margin converts USD -> JPY
		AccountEntity groupFallbackAccount = new AccountEntity();
		groupFallbackAccount.setId(102L);
		groupFallbackAccount.setAccountGroupId(20L);
		groupFallbackAccount.setCurrencyUnit(" ");
		AccountGroupEntity jpyGroup = new AccountGroupEntity();
		jpyGroup.setId(20L);
		jpyGroup.setCurrencyUnit("JPY");
		when(cacheService.cacheAccount(102L)).thenReturn(JSON.toJSONString(groupFallbackAccount));
		when(accountGroupService.getAccountGroup(20L)).thenReturn(jpyGroup);
		when(redisService.getBagOrderIsolated(102L)).thenReturn(List.of());

		assertBdEquals("165000", marginService.accountIsolatedMargin(102L, List.of(hedgeTrade), "USDJPY,150"));

		// Case 3: Account & group both null currencyUnit -> falls back safely to USD
		AccountEntity defaultAccount = new AccountEntity();
		defaultAccount.setId(103L);
		defaultAccount.setAccountGroupId(30L);
		AccountGroupEntity defaultGroup = new AccountGroupEntity();
		defaultGroup.setId(30L);
		when(cacheService.cacheAccount(103L)).thenReturn(JSON.toJSONString(defaultAccount));
		when(accountGroupService.getAccountGroup(30L)).thenReturn(defaultGroup);
		when(redisService.getBagOrderIsolated(103L)).thenReturn(List.of());

		assertBdEquals("1100", marginService.accountIsolatedMargin(103L, List.of(hedgeTrade), null));
	}

	// ==================== TradeServiceImpl ====================

	@Test
	void tradeServiceProfitExchangeRateTradeAmountAndRecordsUseAccountCurrency() throws Exception {
		TradeServiceImpl tradeService = new TradeServiceImpl();
		ExchangeSettlementServiceImpl settlement = new ExchangeSettlementServiceImpl();
		IAccountService accountService = mock(IAccountService.class);
		IAccountGroupService accountGroupService = mock(IAccountGroupService.class);
		ISymbolsService symbolsService = mock(ISymbolsService.class);
		BladeRedis bladeRedis = mock(BladeRedis.class, RETURNS_DEEP_STUBS);

		setField(tradeService, "exchangeSettlementService", settlement);
		setField(tradeService, "accountService", accountService);
		setField(tradeService, "hedgeGroupService", accountGroupService);
		setField(tradeService, "symbolsService", symbolsService);
		setField(tradeService, "bladeRedis", bladeRedis);

		// 1. profitOrLoss resolves EUR from AccountEntity (no explicit currency arg)
		AccountEntity eurAccount = new AccountEntity();
		eurAccount.setId(201L);
		eurAccount.setClientId(888L);
		eurAccount.setAccountGroupId(1L);
		eurAccount.setCurrencyUnit("EUR");
		when(accountService.getAccount(201L)).thenReturn(eurAccount);

		BagOrderEntity bag = new BagOrderEntity();
		bag.setTradeAccountId(201L);
		bag.setAccountGroupId(1L);
		bag.setBuySell(TradeDirection.BUY);
		bag.setStartPrice(bd("1.0000"));

		TradeRecordsEntity record = new TradeRecordsEntity();
		record.setTradeAccountId(201L);
		record.setTradingVolume(bd("0.01"));

		SymbolConfDTO symbolConfDto = new SymbolConfDTO();
		symbolConfDto.setContractSize(100000);
		symbolConfDto.setProfitCurrency("USD");

		// Raw profit = (1.1100 - 1.0000) * 0.01 * 100000 = 110 USD -> 110 / 1.1 = 100 EUR
		assertBdEquals("100", tradeService.profitOrLoss(record, bag, bd("1.1100"), symbolConfDto, "EURUSD,1.1"));

		// Default USD when account has no currencyUnit
		AccountEntity usdAccount = new AccountEntity();
		usdAccount.setId(202L);
		usdAccount.setClientId(889L);
		when(accountService.getAccount(202L)).thenReturn(usdAccount);
		bag.setTradeAccountId(202L);
		bag.setAccountGroupId(null);
		record.setTradeAccountId(202L);
		assertBdEquals("110", tradeService.profitOrLoss(record, bag, bd("1.1100"), symbolConfDto, null));

		// 2. exchangeRate looks up non-USD pair (USD -> EUR uses EURUSD) and skips same currency
		SymbolsEntity eurUsd = new SymbolsEntity();
		eurUsd.setSymbol("EURUSD");
		when(symbolsService.getSymbol("USDEUR")).thenReturn(null);
		when(symbolsService.getSymbol("EURUSD")).thenReturn(eurUsd);
		when(bladeRedis.getHashOps().get(RedisKey.MARKET_LATEST_PRICE, "EURUSD"))
			.thenReturn("{\"priceData\":{\"sell\":1.1}}");

		JSONObject rateJson = new JSONObject();
		assertEquals("EURUSD,1.1", tradeService.exchangeRate(rateJson, "USD", "profit", "EUR"));
		assertEquals("EURUSD,1.1", rateJson.getString("profit"));
		assertNull(tradeService.exchangeRate(new JSONObject(), "EUR", "profit", "EUR"));

		// 3. tradeAmount converts nominal value into JPY via live rate
		setField(settlement, "symbolsService", symbolsService);
		setField(settlement, "bladeRedis", bladeRedis);
		SymbolsEntity usdJpy = new SymbolsEntity();
		usdJpy.setSymbol("USDJPY");
		when(symbolsService.getSymbol("USDJPY")).thenReturn(usdJpy);
		when(bladeRedis.getHashOps().get(RedisKey.MARKET_LATEST_PRICE, "USDJPY"))
			.thenReturn("{\"priceData\":{\"sell\":150}}");

		// 100000 * 1.1 * 0.01 = 1100 USD -> 165000 JPY
		assertBdEquals("165000", tradeService.tradeAmount(100000, bd("1.1"), bd("0.01"), "USD", "JPY"));
		// Default USD fallback (no conversion)
		assertBdEquals("1100", tradeService.tradeAmount(100000, bd("1.1"), bd("0.01"), "USD"));

		// 4. tradeRecordsCreate uses account currency EUR for tradeAmount conversion
		SymbolConfEntity conf = fixedMarginConf("USD", "USD", "1000");
		TradeRecordsCreateDTO dto = new TradeRecordsCreateDTO();
		dto.setTradeAccountId(201L);
		dto.setTradeAccountGroupId(1L);
		dto.setOrderId(10L);
		dto.setSymbol("EURUSD");
		dto.setMode(OrderMode.LOCKED_POSITION);
		dto.setBuySell(TradeDirection.BUY);
		dto.setType(OrderType.MARKET_ORDER);
		dto.setOrderVolume(bd("0.01"));
		dto.setTradeVolume(bd("0.01"));
		dto.setExchangeRate("{\"profit\":\"EURUSD,1.1\"}");
		dto.setConf(JSON.toJSONString(conf));

		JSONObject priceData = new JSONObject();
		priceData.put("sell", "[{\"price\":1.1,\"amount\":10}]");
		priceData.put("buy", "[{\"price\":1.1,\"amount\":10}]");

		List<TradeRecordsEntity> records = tradeService.tradeRecordsCreate(null, dto, priceData, false);
		assertEquals(1, records.size());
		// 1.1 * 0.01 * 100000 = 1100 USD -> 1100 / 1.1 = 1000 EUR
		assertBdEquals("1000", records.get(0).getTradeAmount());
		assertEquals(888L, records.get(0).getUserId());
	}

	@Test
	void saveTradeDataFollowQueueDisabledByDefaultAndResilientWhenEnabled() throws Exception {
		TradeServiceImpl tradeService = new TradeServiceImpl();
		IMarginService marginService = mock(IMarginService.class);
		RabbitTemplate rabbitTemplate = mock(RabbitTemplate.class);
		ITradeService persistence = mock(ITradeService.class);

		setField(tradeService, "marginService", marginService);
		setField(tradeService, "rabbitTemplate", rabbitTemplate);
		when(marginService.accountCrossMargin(anyLong(), anyList(), isNull())).thenReturn(BigDecimal.ZERO);

		AccountEntity account = new AccountEntity();
		account.setId(301L);
		account.setClientId(501L);
		account.setMoney(bd("1000"));
		account.setMargin(BigDecimal.ZERO);
		account.setIsolatedMargin(BigDecimal.ZERO);
		account.setCurrencyUnit("EUR");

		AccountGroupEntity group = new AccountGroupEntity();
		group.setCurrencyUnit("EUR");

		BagOrderEntity bag = new BagOrderEntity();
		bag.setId(1L);
		bag.setTradeAccountId(301L);
		bag.setStatus(BagOrderStatus.BAG);
		bag.setMarginType(MarginType.CROSS_MARGIN);
		bag.setOrderVolume(bd("0.01"));
		bag.setStartPrice(bd("1.1"));
		bag.setConf(JSON.toJSONString(fixedMarginConf("USD", "USD", "1000")));

		OrdersEntity order = new OrdersEntity();
		order.setId(2L);
		order.setOrderVolume(bd("0.01"));

		TradeRecordsEntity fill = new TradeRecordsEntity();
		fill.setInOut(TradeType.IN);
		fill.setTradingVolume(bd("0.01"));
		fill.setHandlingFees(BigDecimal.ZERO);
		fill.setInterestFees(BigDecimal.ZERO);
		fill.setStartPrice(bd("1.1"));
		fill.setTradePrice(bd("1.1"));
		fill.setTradeAmount(bd("1000"));
		fill.setBuySell(TradeDirection.BUY);
		fill.setRemark(bag.getConf());

		try (MockedStatic<SpringUtil> spring = mockStatic(SpringUtil.class)) {
			spring.when(() -> SpringUtil.getBean(ITradeService.class)).thenReturn(persistence);

			// 1. Default vts.follow.enabled=false: must NOT publish to FOLLOW_TRADE_RECORDS_QUEUE
			tradeService.saveTradeData(order, bag, List.of(fill), null, account, group);
			verifyNoInteractions(rabbitTemplate);
			verify(marginService).computeOrderBaseMargin(eq(bd("0.01")), isNull(), eq(bag.getConf()), eq(bd("1.1")), isNull(), eq("EUR"));

			// 2. When enabled=true: publishes JSON array of TradeRecordsEntity
			setField(tradeService, "followEnabled", true);
			order.setTradingVolume(BigDecimal.ZERO);
			fill.setRemark(bag.getConf());
			tradeService.saveTradeData(order, bag, List.of(fill), null, account, group);
			verify(rabbitTemplate).convertAndSend(eq(RabbitMqConstant.FOLLOW_TRADE_RECORDS_QUEUE), anyString());

			// 3. When MQ throws, committed trade must still succeed
			doThrow(new RuntimeException("broker down")).when(rabbitTemplate)
				.convertAndSend(eq(RabbitMqConstant.FOLLOW_TRADE_RECORDS_QUEUE), anyString());
			order.setTradingVolume(BigDecimal.ZERO);
			fill.setRemark(bag.getConf());
			BigDecimal volume = tradeService.saveTradeData(order, bag, List.of(fill), null, account, group);
			assertBdEquals("0.01", volume);
		}
	}

	@Test
	void saveTradeDataDoesNotPublishEmptyListEvenWhenFollowEnabled() throws Exception {
		TradeServiceImpl tradeService = new TradeServiceImpl();
		IMarginService marginService = mock(IMarginService.class);
		RabbitTemplate rabbitTemplate = mock(RabbitTemplate.class);
		ITradeService persistence = mock(ITradeService.class);

		setField(tradeService, "marginService", marginService);
		setField(tradeService, "rabbitTemplate", rabbitTemplate);
		setField(tradeService, "followEnabled", true);
		when(marginService.accountCrossMargin(anyLong(), anyList(), isNull())).thenReturn(BigDecimal.ZERO);

		AccountEntity account = new AccountEntity();
		account.setId(302L);
		account.setClientId(502L);
		account.setMoney(bd("1000"));
		account.setMargin(BigDecimal.ZERO);
		account.setIsolatedMargin(BigDecimal.ZERO);

		AccountGroupEntity group = new AccountGroupEntity();
		BagOrderEntity bag = new BagOrderEntity();
		bag.setId(1L);
		bag.setTradeAccountId(302L);
		bag.setStatus(BagOrderStatus.FINISH);
		bag.setMarginType(MarginType.CROSS_MARGIN);
		OrdersEntity order = new OrdersEntity();
		order.setId(3L);
		order.setOrderVolume(bd("0.01"));

		try (MockedStatic<SpringUtil> spring = mockStatic(SpringUtil.class)) {
			spring.when(() -> SpringUtil.getBean(ITradeService.class)).thenReturn(persistence);
			tradeService.saveTradeData(order, bag, List.of(), null, account, group);
			verify(rabbitTemplate, never()).convertAndSend(anyString(), anyString());
		}
	}
}
