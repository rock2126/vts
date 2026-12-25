package org.trade.market.job;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springblade.common.constant.RedisKey;
import org.springblade.core.redis.cache.BladeRedis;
import org.springframework.data.redis.core.HashOperations;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.trade.market.util.SpreadQuoteCalculator;

import java.lang.reflect.Field;
import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class ClosingQuoteWarmupJobTest {

	@Test
	void spreadCalculatorMatchesFixedAndFloatFormulasAndRejectsInvalidInputs() {
		BigDecimal[] fixed = SpreadQuoteCalculator.applyTopOfBookSpread(
			"{\"type\":\"fixed\",\"fixed\":{\"buy\":16}}",
			new BigDecimal("3636.64"), new BigDecimal("3636.86"), new BigDecimal("0.001"));
		assertNotNull(fixed);
		assertEquals(0, fixed[0].compareTo(new BigDecimal("3636.64")));
		assertEquals(0, fixed[1].compareTo(new BigDecimal("3636.656")));

		BigDecimal[] floating = SpreadQuoteCalculator.applyTopOfBookSpread(
			"{\"type\":\"float\",\"float\":{\"buy\":10}}",
			new BigDecimal("1.07008"), new BigDecimal("1.07071"), new BigDecimal("0.00001"));
		assertNotNull(floating);
		assertEquals(0, floating[0].compareTo(new BigDecimal("1.07008")));
		assertEquals(0, floating[1].compareTo(new BigDecimal("1.07081")));

		assertNull(SpreadQuoteCalculator.applyTopOfBookSpread("{\"type\":\"fixed\",\"fixed\":{\"buy\":10}}",
			BigDecimal.ZERO, new BigDecimal("10"), new BigDecimal("0.01")));
		assertNull(SpreadQuoteCalculator.applyTopOfBookSpread("{\"type\":\"fixed\",\"fixed\":{\"buy\":10}}",
			new BigDecimal("11"), new BigDecimal("10"), new BigDecimal("0.01")));
		assertNull(SpreadQuoteCalculator.applyTopOfBookSpread("{\"type\":\"unknown\"}",
			new BigDecimal("10"), new BigDecimal("11"), new BigDecimal("0.01")));
	}

	@Test
	void warmupWritesOnlyMissingNonCryptoDisplayQuotesPreservingHistoricalTimestamp() throws Exception {
		BladeRedis bladeRedis = mock(BladeRedis.class);
		@SuppressWarnings("unchecked")
		HashOperations<String, Object, Object> bladeHash = mock(HashOperations.class);
		StringRedisTemplate stringTemplate = mock(StringRedisTemplate.class);
		@SuppressWarnings("unchecked")
		HashOperations<String, String, String> stringHash = mock(HashOperations.class);
		when(bladeRedis.getHashOps()).thenReturn(bladeHash);
		when(bladeRedis.getStringRedisTemplate()).thenReturn(stringTemplate);
		when(stringTemplate.<String, String>opsForHash()).thenReturn(stringHash);

		Map<Object, Object> symbolConfs = new HashMap<>();
		symbolConfs.put("XAUUSD", "{\"classify\":\"COMMODITIES\",\"symbolDecimal\":0.001,\"accountGroupIds\":[1,13]}");
		symbolConfs.put("BTC", "{\"classify\":\"CRYPTO\",\"symbolDecimal\":0.01,\"accountGroupIds\":[13]}");
		symbolConfs.put("BAD", "{\"classify\":\"FOREX\",\"symbolDecimal\":0.00001,\"accountGroupIds\":[13]}");

		Map<Object, Object> groupConfs = new HashMap<>();
		groupConfs.put("XAUUSD-1", "{\"spreadConf\":\"{\\\"type\\\":\\\"fixed\\\",\\\"fixed\\\":{\\\"buy\\\":16}}\"}");
		groupConfs.put("XAUUSD-13", "{\"spreadConf\":\"{\\\"type\\\":\\\"fixed\\\",\\\"fixed\\\":{\\\"buy\\\":16}}\"}");
		groupConfs.put("BTC-13", "{\"spreadConf\":\"{\\\"type\\\":\\\"fixed\\\",\\\"fixed\\\":{\\\"buy\\\":10}}\"}");
		groupConfs.put("BAD-13", "{\"spreadConf\":\"{\\\"type\\\":\\\"fixed\\\",\\\"fixed\\\":{\\\"buy\\\":10}}\"}");

		long historicalTs = 1798137899990L; // 2026-12-25 02:44:59.990 CST
		Map<Object, Object> latestPrices = new HashMap<>();
		latestPrices.put("XAUUSD", "{\"priceData\":{\"buy\":3636.64,\"sell\":3636.86,\"id\":" + historicalTs + "}}");
		latestPrices.put("BTC", "{\"priceData\":{\"buy\":50000,\"sell\":50010,\"id\":" + historicalTs + "}}");
		latestPrices.put("BAD", "{\"priceData\":{\"buy\":1.2,\"sell\":1.1,\"id\":" + historicalTs + "}}");

		when(bladeHash.entries(RedisKey.MARKET_SYMBOL_CONF)).thenReturn(symbolConfs);
		when(bladeHash.entries(RedisKey.TRADE_GROUP_SYMBOL_CONF)).thenReturn(groupConfs);
		when(bladeHash.entries(RedisKey.MARKET_LATEST_PRICE)).thenReturn(latestPrices);
		when(stringHash.keys(ClosingQuoteWarmupJob.DISPLAY_CLOSING_QUOTES_KEY)).thenReturn(Set.of("XAUUSD-1"));
		when(stringHash.putIfAbsent(eq(ClosingQuoteWarmupJob.DISPLAY_CLOSING_QUOTES_KEY), eq("XAUUSD-13"), anyString()))
			.thenReturn(true);

		ClosingQuoteWarmupJob job = new ClosingQuoteWarmupJob();
		Field redisField = ClosingQuoteWarmupJob.class.getDeclaredField("bladeRedis");
		redisField.setAccessible(true);
		redisField.set(job, bladeRedis);

		int warmed = job.warmupOnce();
		assertEquals(1, warmed);

		ArgumentCaptor<String> valueCaptor = ArgumentCaptor.forClass(String.class);
		verify(stringHash).putIfAbsent(eq(ClosingQuoteWarmupJob.DISPLAY_CLOSING_QUOTES_KEY), eq("XAUUSD-13"), valueCaptor.capture());
		JSONObject written = JSON.parseObject(valueCaptor.getValue());
		assertEquals(historicalTs, written.getLongValue("id"));
		assertEquals(ClosingQuoteWarmupJob.computeSessionStartMs(historicalTs), written.getLongValue("sessionStart"));
		assertEquals("3636.64", written.getString("buy"));
		assertEquals("3636.656", written.getString("sell"));

		verify(stringHash, never()).putIfAbsent(eq(ClosingQuoteWarmupJob.DISPLAY_CLOSING_QUOTES_KEY), eq("XAUUSD-1"), anyString());
		verify(stringHash, never()).putIfAbsent(eq(ClosingQuoteWarmupJob.DISPLAY_CLOSING_QUOTES_KEY), eq("BTC-13"), anyString());
		verify(stringHash, never()).putIfAbsent(eq(ClosingQuoteWarmupJob.DISPLAY_CLOSING_QUOTES_KEY), eq("BAD-13"), anyString());
		verify(bladeHash, never()).put(eq(RedisKey.MARKET_SPREAD_PRICE), anyString(), anyString());
	}
}
