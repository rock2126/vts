package org.trade.core.utils;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;
import org.springblade.common.utils.I18nUtil;
import org.trade.core.dto.TradeRecordsCreateDTO;
import org.trade.core.entity.SymbolConfEntity;
import org.trade.core.enums.OrderType;
import org.trade.core.enums.TradeDirection;
import org.trade.core.serviceUtils.IRedisService;
import org.trade.core.serviceUtils.impl.TradeServiceImpl;

import java.lang.reflect.Field;
import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.when;

class QuoteFreshnessValidatorTest {

	@Test
	void effectiveMaxAgeMsRespectsCapAndQuotationDelay() {
		assertEquals(15_000L, QuoteFreshnessValidator.effectiveMaxAgeMs((Integer) null, 15_000L));
		assertEquals(5_000L, QuoteFreshnessValidator.effectiveMaxAgeMs(5, 15_000L));
		assertEquals(15_000L, QuoteFreshnessValidator.effectiveMaxAgeMs(60, 15_000L));
		assertEquals(0L, QuoteFreshnessValidator.effectiveMaxAgeMs(0, 15_000L));
		assertEquals(0L, QuoteFreshnessValidator.effectiveMaxAgeMs(-3, 15_000L));
	}

	@Test
	void timestampFreshnessAllowsRecentAndSmallSkewButRejectsStaleMissingAndFuture() {
		long now = 1_800_000_000_000L;
		assertTrue(QuoteFreshnessValidator.isTimestampFresh(now, now, 15_000L));
		assertTrue(QuoteFreshnessValidator.isTimestampFresh(now - 15_000L, now, 15_000L));
		assertTrue(QuoteFreshnessValidator.isTimestampFresh(now + 5_000L, now, 15_000L));

		assertFalse(QuoteFreshnessValidator.isTimestampFresh(now - 15_001L, now, 15_000L));
		assertFalse(QuoteFreshnessValidator.isTimestampFresh(now + 5_001L, now, 15_000L));
		assertFalse(QuoteFreshnessValidator.isTimestampFresh(null, now, 15_000L));
		assertFalse(QuoteFreshnessValidator.isTimestampFresh(0L, now, 15_000L));
		assertFalse(QuoteFreshnessValidator.isTimestampFresh(-100L, now, 15_000L));
		assertFalse(QuoteFreshnessValidator.isTimestampFresh(now, now, 0L));
	}

	@Test
	void tradeRecordsCreateRejectsStaleMissingAndFutureSpreadPriceButAcceptsFresh() throws Exception {
		IRedisService redisService = mock(IRedisService.class);
		TradeServiceImpl tradeService = new TradeServiceImpl();
		Field redisField = TradeServiceImpl.class.getDeclaredField("redisService");
		redisField.setAccessible(true);
		redisField.set(tradeService, redisService);

		SymbolConfEntity conf = new SymbolConfEntity();
		conf.setDepthOfMarket(0);
		conf.setQuotationDelay(15);
		conf.setContractSize(100);
		conf.setPrepaymentConf("{\"mode\":\"fixed_margin\",\"fixed_margin\":{\"leverage\":100}}");
		conf.setPrepaymentCurrency("USD");
		conf.setProfitCurrency("USD");
		conf.setTransactionFeeConf("{\"isEnable\":false}");

		TradeRecordsCreateDTO dto = new TradeRecordsCreateDTO();
		dto.setSymbol("XAUUSD");
		dto.setTradeAccountGroupId(13L);
		dto.setBuySell(TradeDirection.BUY);
		dto.setType(OrderType.MARKET_ORDER);
		dto.setOrderVolume(new BigDecimal("1"));
		dto.setTradeVolume(new BigDecimal("1"));
		dto.setConf(JSON.toJSONString(conf));

		org.trade.core.serviceUtils.IMarginService marginService = mock(org.trade.core.serviceUtils.IMarginService.class);
		Field marginField = TradeServiceImpl.class.getDeclaredField("marginService");
		marginField.setAccessible(true);
		marginField.set(tradeService, marginService);
		org.trade.core.service.IAccountGroupService groupService = mock(org.trade.core.service.IAccountGroupService.class);
		Field groupField = TradeServiceImpl.class.getDeclaredField("hedgeGroupService");
		groupField.setAccessible(true);
		groupField.set(tradeService, groupService);
		when(groupService.getAccountGroup(13L)).thenReturn(new org.trade.core.entity.AccountGroupEntity());

		long now = System.currentTimeMillis();
		when(redisService.getPriceJson("XAUUSD-13")).thenReturn(
			price(now - 20_000L, "3636.64", "3636.656"),
			price(null, "3636.64", "3636.656"),
			price(now + 10_000L, "3636.64", "3636.656"),
			price(now - 1_000L, "3636.64", "3636.656")
		);

		try (MockedStatic<I18nUtil> i18n = mockStatic(I18nUtil.class)) {
			i18n.when(() -> I18nUtil.language(anyString())).thenAnswer(inv -> inv.getArgument(0));
			assertThrows(IllegalArgumentException.class, () -> tradeService.tradeRecordsCreate(null, dto, null, true));
			assertThrows(IllegalArgumentException.class, () -> tradeService.tradeRecordsCreate(null, dto, null, true));
			assertThrows(IllegalArgumentException.class, () -> tradeService.tradeRecordsCreate(null, dto, null, true));

			var records = tradeService.tradeRecordsCreate(null, dto, null, true);
			assertEquals(1, records.size());
			assertEquals(0, records.get(0).getStartPrice().compareTo(new BigDecimal("3636.656")));
		}
	}

	private static JSONObject price(Long id, String buy, String sell) {
		JSONObject obj = new JSONObject();
		if (id != null) {
			obj.put("id", id);
		}
		obj.put("buy", new BigDecimal(buy));
		obj.put("sell", new BigDecimal(sell));
		return obj;
	}
}
