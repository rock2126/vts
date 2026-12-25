package org.trade.core.service.impl;

import com.alibaba.fastjson2.JSON;
import org.junit.jupiter.api.Test;
import org.springblade.common.constant.RedisKey;
import org.springblade.core.redis.cache.BladeRedis;
import org.springframework.data.redis.core.HashOperations;
import org.trade.core.entity.HolidayEntity;

import java.lang.reflect.Field;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class HolidayServiceImplTest {

	@Test
	void symbolIsHolidayStopsAtFirstMatchingHolidayInsteadOfOverwritingResult() throws Exception {
		BladeRedis bladeRedis = mock(BladeRedis.class);
		@SuppressWarnings("unchecked")
		HashOperations<String, Object, Object> hashOps = mock(HashOperations.class);
		when(bladeRedis.getHashOps()).thenReturn(hashOps);

		HolidayEntity matched = new HolidayEntity();
		matched.setStartTime(LocalDateTime.of(2026, 12, 25, 0, 0, 0));
		matched.setEndTime(LocalDateTime.of(2026, 12, 26, 0, 0, 0));
		matched.setRepeatYear(false);

		HolidayEntity nonMatched = new HolidayEntity();
		nonMatched.setStartTime(LocalDateTime.of(2026, 1, 1, 0, 0, 0));
		nonMatched.setEndTime(LocalDateTime.of(2026, 1, 2, 0, 0, 0));
		nonMatched.setRepeatYear(false);

		Map<Object, Object> entries = new LinkedHashMap<>();
		entries.put("1", JSON.toJSONString(matched));
		entries.put("2", JSON.toJSONString(nonMatched));
		when(hashOps.entries(RedisKey.TRADE_SYMBOL_HOLIDAY + ":XAUUSD")).thenReturn(entries);

		HolidayServiceImpl service = new HolidayServiceImpl();
		Field field = HolidayServiceImpl.class.getDeclaredField("bladeRedis");
		field.setAccessible(true);
		field.set(service, bladeRedis);

		assertFalse(service.symbolIsHoliday("XAUUSD", LocalDateTime.of(2026, 12, 25, 12, 0, 0)));
		assertTrue(service.symbolIsHoliday("XAUUSD", LocalDateTime.of(2026, 6, 1, 12, 0, 0)));
	}

	@Test
	void symbolIsHolidayHandlesRepeatYearAndNullEntriesSafely() throws Exception {
		BladeRedis bladeRedis = mock(BladeRedis.class);
		@SuppressWarnings("unchecked")
		HashOperations<String, Object, Object> hashOps = mock(HashOperations.class);
		when(bladeRedis.getHashOps()).thenReturn(hashOps);

		HolidayEntity repeating = new HolidayEntity();
		repeating.setStartTime(LocalDateTime.of(2024, 5, 1, 0, 0, 0));
		repeating.setEndTime(LocalDateTime.of(2024, 5, 2, 0, 0, 0));
		repeating.setRepeatYear(true);

		Map<Object, Object> entries = new LinkedHashMap<>();
		entries.put("broken", "{}");
		entries.put("repeat", JSON.toJSONString(repeating));
		when(hashOps.entries(RedisKey.TRADE_SYMBOL_HOLIDAY + ":EURUSD")).thenReturn(entries);

		HolidayServiceImpl service = new HolidayServiceImpl();
		Field field = HolidayServiceImpl.class.getDeclaredField("bladeRedis");
		field.setAccessible(true);
		field.set(service, bladeRedis);

		assertFalse(service.symbolIsHoliday("EURUSD", LocalDateTime.of(2026, 5, 1, 10, 0, 0)));
	}

	@Test
	void symbolIsHolidayHandlesInclusiveStartBoundaryAndCrossYearRepeat() throws Exception {
		BladeRedis bladeRedis = mock(BladeRedis.class);
		@SuppressWarnings("unchecked")
		HashOperations<String, Object, Object> hashOps = mock(HashOperations.class);
		when(bladeRedis.getHashOps()).thenReturn(hashOps);

		HolidayEntity crossYear = new HolidayEntity();
		crossYear.setStartTime(LocalDateTime.of(2024, 12, 31, 20, 0, 0));
		crossYear.setEndTime(LocalDateTime.of(2025, 1, 2, 8, 0, 0));
		crossYear.setRepeatYear(true);

		Map<Object, Object> entries = new LinkedHashMap<>();
		entries.put("ny", JSON.toJSONString(crossYear));
		when(hashOps.entries(RedisKey.TRADE_SYMBOL_HOLIDAY + ":XAUUSD")).thenReturn(entries);

		HolidayServiceImpl service = new HolidayServiceImpl();
		Field field = HolidayServiceImpl.class.getDeclaredField("bladeRedis");
		field.setAccessible(true);
		field.set(service, bladeRedis);

		assertFalse(service.symbolIsHoliday("XAUUSD", LocalDateTime.of(2026, 12, 31, 20, 0, 0)));
		assertFalse(service.symbolIsHoliday("XAUUSD", LocalDateTime.of(2027, 1, 1, 12, 0, 0)));
		assertTrue(service.symbolIsHoliday("XAUUSD", LocalDateTime.of(2027, 1, 2, 8, 0, 0)));
	}
}
