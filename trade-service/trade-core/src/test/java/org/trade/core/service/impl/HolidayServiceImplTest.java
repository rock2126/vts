package org.trade.core.service.impl;

import com.alibaba.fastjson2.JSON;
import org.junit.jupiter.api.Test;
import org.springblade.common.constant.RedisKey;
import org.springblade.core.redis.cache.BladeRedis;
import org.springframework.data.redis.core.HashOperations;
import org.trade.core.entity.HolidayEntity;
import org.trade.core.vo.SymbolHolidayStatusVO;

import java.lang.reflect.Field;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.LinkedHashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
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

	@Test
	void holidayMapperXmlSplitsSymbolTokensAndAvoidsMalformedRepeatYearFormat() throws Exception {
		java.nio.file.Path mapperPath = java.nio.file.Path.of("src/main/java/org/trade/core/mapper/HolidayMapper.xml");
		String xml = java.nio.file.Files.readString(mapperPath);
		assertFalse(xml.contains("vsp.symbol = h.symbols"));
		assertFalse(xml.contains("'), ' %H:%i:%s'"));
		assertTrue(xml.contains("vsp.symbol = h.symbol_path_str"));
		assertTrue(xml.contains("TRIM(substring_index("));
	}

	@Test
	void symbolHolidayStatusCoversCryptoChristmasMergeNewYearAndCrossYear() throws Exception {
		ZoneId zone = ZoneId.of("GMT+8");
		BladeRedis bladeRedis = mock(BladeRedis.class);
		@SuppressWarnings("unchecked")
		HashOperations<String, Object, Object> hashOps = mock(HashOperations.class);
		when(bladeRedis.getHashOps()).thenReturn(hashOps);

		// 1) Crypto: empty holidays
		when(hashOps.entries(RedisKey.TRADE_SYMBOL_HOLIDAY + ":BTC")).thenReturn(Map.of());

		// 2) GER40: Christmas Eve + Christmas Day + Cross-year NYE + far-future Good Friday
		HolidayEntity eve = holiday(2025, 12, 24, 5, 0, 2025, 12, 25, 6, 10, true);
		HolidayEntity xmas = holiday(2025, 12, 25, 6, 10, 2025, 12, 26, 6, 10, true);
		HolidayEntity nyGer = holiday(2025, 12, 31, 8, 30, 2026, 1, 2, 8, 30, true);
		HolidayEntity easter = holiday(2027, 3, 26, 6, 10, 2027, 3, 29, 6, 10, false);

		Map<Object, Object> gerEntries = new LinkedHashMap<>();
		gerEntries.put("32", JSON.toJSONString(eve));
		gerEntries.put("15", JSON.toJSONString(xmas));
		gerEntries.put("18", JSON.toJSONString(nyGer));
		gerEntries.put("10", JSON.toJSONString(easter));
		when(hashOps.entries(RedisKey.TRADE_SYMBOL_HOLIDAY + ":GER40")).thenReturn(gerEntries);

		// 3) EURUSD: Christmas Day + New Year's Day (2026-01-01 repeating in 2027)
		HolidayEntity nyFx = holiday(2026, 1, 1, 7, 10, 2026, 1, 2, 7, 10, true);
		Map<Object, Object> fxEntries = new LinkedHashMap<>();
		fxEntries.put("15", JSON.toJSONString(xmas));
		fxEntries.put("17", JSON.toJSONString(nyFx));
		when(hashOps.entries(RedisKey.TRADE_SYMBOL_HOLIDAY + ":EURUSD")).thenReturn(fxEntries);

		HolidayServiceImpl service = new HolidayServiceImpl();
		Field field = HolidayServiceImpl.class.getDeclaredField("bladeRedis");
		field.setAccessible(true);
		field.set(service, bladeRedis);

		// BTC: open, no windows
		SymbolHolidayStatusVO btc = service.symbolHolidayStatus("BTC", LocalDateTime.of(2026, 12, 25, 17, 57, 0));
		assertFalse(btc.getIsHoliday());
		assertNull(btc.getEndTime());
		assertTrue(btc.getWindows().isEmpty());

		// GER40 on Christmas Day 2026-12-25 17:57 CST -> already past Eve (ended 06:10), active Xmas is [12-25 06:10, 12-26 06:10), horizon includes 2026-12-31~2027-01-02 (excludes 2027-03-26)
		SymbolHolidayStatusVO gerXmas = service.symbolHolidayStatus("GER40", LocalDateTime.of(2026, 12, 25, 17, 57, 0));
		assertTrue(gerXmas.getIsHoliday());
		long expectedEveStart = LocalDateTime.of(2026, 12, 24, 5, 0, 0).atZone(zone).toInstant().toEpochMilli();
		long expectedXmasStart = LocalDateTime.of(2026, 12, 25, 6, 10, 0).atZone(zone).toInstant().toEpochMilli();
		long expectedXmasEnd = LocalDateTime.of(2026, 12, 26, 6, 10, 0).atZone(zone).toInstant().toEpochMilli();
		long expectedGerNyStart = LocalDateTime.of(2026, 12, 31, 8, 30, 0).atZone(zone).toInstant().toEpochMilli();
		long expectedGerNyEnd = LocalDateTime.of(2027, 1, 2, 8, 30, 0).atZone(zone).toInstant().toEpochMilli();
		assertEquals(expectedXmasEnd, gerXmas.getEndTime());
		assertEquals(2, gerXmas.getWindows().size());
		assertEquals(expectedXmasStart, gerXmas.getWindows().get(0).getStartTime());
		assertEquals(expectedXmasEnd, gerXmas.getWindows().get(0).getEndTime());
		assertEquals(expectedGerNyStart, gerXmas.getWindows().get(1).getStartTime());
		assertEquals(expectedGerNyEnd, gerXmas.getWindows().get(1).getEndTime());

		// GER40 on Christmas Eve 2026-12-24 12:00 CST -> contiguous Eve + Xmas merge into [12-24 05:00, 12-26 06:10)
		SymbolHolidayStatusVO gerEve = service.symbolHolidayStatus("GER40", LocalDateTime.of(2026, 12, 24, 12, 0, 0));
		assertTrue(gerEve.getIsHoliday());
		assertEquals(expectedXmasEnd, gerEve.getEndTime());
		assertEquals(expectedEveStart, gerEve.getWindows().get(0).getStartTime());
		assertEquals(expectedXmasEnd, gerEve.getWindows().get(0).getEndTime());

		// EURUSD on 2026-12-25 17:57 CST -> includes 2027-01-01 New Year window
		SymbolHolidayStatusVO fxXmas = service.symbolHolidayStatus("EURUSD", LocalDateTime.of(2026, 12, 25, 17, 57, 0));
		assertTrue(fxXmas.getIsHoliday());
		assertEquals(expectedXmasEnd, fxXmas.getEndTime());
		assertEquals(2, fxXmas.getWindows().size());
		assertEquals(LocalDateTime.of(2027, 1, 1, 7, 10, 0).atZone(zone).toInstant().toEpochMilli(),
			fxXmas.getWindows().get(1).getStartTime());
		assertEquals(LocalDateTime.of(2027, 1, 2, 7, 10, 0).atZone(zone).toInstant().toEpochMilli(),
			fxXmas.getWindows().get(1).getEndTime());

		// GER40 on 2026-12-31 09:00 CST -> cross-year window active
		SymbolHolidayStatusVO gerNye = service.symbolHolidayStatus("GER40", LocalDateTime.of(2026, 12, 31, 9, 0, 0));
		assertTrue(gerNye.getIsHoliday());
		assertEquals(expectedGerNyEnd, gerNye.getEndTime());

		// GER40 on 2026-12-26 06:15 CST -> outside Christmas, endTime=null, upcoming NYE window still returned
		SymbolHolidayStatusVO gerAfterXmas = service.symbolHolidayStatus("GER40", LocalDateTime.of(2026, 12, 26, 6, 15, 0));
		assertFalse(gerAfterXmas.getIsHoliday());
		assertNull(gerAfterXmas.getEndTime());
		assertEquals(1, gerAfterXmas.getWindows().size());
		assertEquals(expectedGerNyStart, gerAfterXmas.getWindows().get(0).getStartTime());
	}

	private static HolidayEntity holiday(int sy, int sm, int sd, int sh, int smin,
										 int ey, int em, int ed, int eh, int emin, boolean repeatYear) {
		HolidayEntity entity = new HolidayEntity();
		entity.setStartTime(LocalDateTime.of(sy, sm, sd, sh, smin, 0));
		entity.setEndTime(LocalDateTime.of(ey, em, ed, eh, emin, 0));
		entity.setRepeatYear(repeatYear);
		return entity;
	}
}
