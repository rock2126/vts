package org.trade.agent;

import org.junit.jupiter.api.Test;
import org.trade.agent.context.BaseRecordVO;
import org.trade.agent.entity.LevelConfigEntity;
import org.trade.agent.entity.UsersEntity;
import org.trade.agent.enums.EvaluationPeriodEnum;
import org.trade.agent.enums.StatisticPeriodEnum;
import org.trade.agent.mapper.LevelConfigMapper;
import org.trade.agent.mapper.TradeRecordsMapper;
import org.trade.agent.mapper.UsersMapper;
import org.trade.agent.service.IUsersService;
import org.trade.agent.service.impl.LevelConfigServiceImpl;
import org.trade.agent.util.DateTimeUtils;
import org.trade.agent.util.EvaluationPeriodCalculator;
import org.trade.agent.util.LevelPeriodHelper;
import org.trade.agent.vo.EvaluationPeriodVO;

import java.lang.reflect.Field;
import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.Date;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class PeriodAndLevelEvaluationTest {

	private static void setField(Object target, String name, Object val) throws Exception {
		Class<?> c = target.getClass();
		while (c != null) {
			try {
				Field f = c.getDeclaredField(name);
				f.setAccessible(true);
				f.set(target, val);
				return;
			} catch (NoSuchFieldException e) {
				c = c.getSuperclass();
			}
		}
		throw new NoSuchFieldException(name);
	}

	@Test
	void dateTimeUtilsComputesExactSettlementBoundariesIncludingSundayAndMonthEnd() throws Exception {
		SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
		Date fri = sdf.parse("2026-12-25 14:30:00");
		Date sun = sdf.parse("2026-12-27 14:00:00");
		Date mon = sdf.parse("2026-12-28 09:00:00");
		Date may31 = sdf.parse("2026-05-31 12:00:00");
		Date dec31 = sdf.parse("2026-12-31 23:59:59");

		assertEquals("2026-12-25 14:30:05", sdf.format(DateTimeUtils.getEstimatedSettlementTime(StatisticPeriodEnum.REAL_TIME, fri)));
		assertEquals("2026-12-26 00:00:00", sdf.format(DateTimeUtils.getEstimatedSettlementTime(StatisticPeriodEnum.DAY, fri)));
		assertEquals("2026-12-28 00:00:00", sdf.format(DateTimeUtils.getEstimatedSettlementTime(StatisticPeriodEnum.WEEK, sun)));
		assertEquals("2027-01-04 00:00:00", sdf.format(DateTimeUtils.getEstimatedSettlementTime(StatisticPeriodEnum.WEEK, mon)));
		assertEquals("2027-01-01 00:00:00", sdf.format(DateTimeUtils.getEstimatedSettlementTime(StatisticPeriodEnum.MONTH, fri)));
		assertEquals("2026-07-01 00:00:00", sdf.format(DateTimeUtils.getEstimatedSettlementTime(StatisticPeriodEnum.QUARTER, may31)));
		assertEquals("2027-01-01 00:00:00", sdf.format(DateTimeUtils.getEstimatedSettlementTime(StatisticPeriodEnum.QUARTER, dec31)));
	}

	@Test
	void evaluationPeriodCalculatorSupportsCumulativeWithoutFallthrough() {
		EvaluationPeriodVO vo = EvaluationPeriodCalculator.calculateTimeRange(EvaluationPeriodEnum.CUMULATIVE);
		assertNotNull(vo);
		assertEquals(1L, vo.getDaysUntilNext());
		assertNotNull(EvaluationPeriodCalculator.calculateTimeRange(EvaluationPeriodEnum.MONTHLY).getCurrentStartTime());
		assertNotNull(EvaluationPeriodCalculator.calculateTimeRange(EvaluationPeriodEnum.QUARTERLY).getCurrentStartTime());
		assertNotNull(EvaluationPeriodCalculator.calculateTimeRange(EvaluationPeriodEnum.SEMIANNUALLY).getCurrentStartTime());
	}

	@Test
	void levelPeriodHelperComputesAccurateHalfYearAndQuarterWindows() {
		// Q4 (2026-12-25): 上个半年 = 2026 H1, 上个季度 = 2026 Q3
		LocalDate dec25 = LocalDate.of(2026, 12, 25);
		assertEquals(LocalDateTime.of(2026, 1, 1, 0, 0, 0), LevelPeriodHelper.getLastHalfYearStart(dec25));
		assertEquals(LocalDateTime.of(2026, 6, 30, 23, 59, 59), LevelPeriodHelper.getLastHalfYearEnd(dec25));
		assertEquals(LocalDateTime.of(2026, 7, 1, 0, 0, 0), LevelPeriodHelper.getLastQuarterStart(dec25));
		assertEquals(LocalDateTime.of(2026, 9, 30, 23, 59, 59), LevelPeriodHelper.getLastQuarterEnd(dec25));

		// Q1 (2026-01-01): 上个半年 = 2025 H2, 上个季度 = 2025 Q4
		LocalDate jan1 = LocalDate.of(2026, 1, 1);
		assertEquals(LocalDateTime.of(2025, 7, 1, 0, 0, 0), LevelPeriodHelper.getLastHalfYearStart(jan1));
		assertEquals(LocalDateTime.of(2025, 12, 31, 23, 59, 59), LevelPeriodHelper.getLastHalfYearEnd(jan1));
		assertEquals(LocalDateTime.of(2025, 10, 1, 0, 0, 0), LevelPeriodHelper.getLastQuarterStart(jan1));
		assertEquals(LocalDateTime.of(2025, 12, 31, 23, 59, 59), LevelPeriodHelper.getLastQuarterEnd(jan1));

		assertTrue(LevelPeriodHelper.isNaturalHalfYear(LocalDate.of(2026, 1, 1)));
		assertTrue(LevelPeriodHelper.isNaturalHalfYear(LocalDate.of(2026, 7, 1)));
		assertFalse(LevelPeriodHelper.isNaturalHalfYear(LocalDate.of(2026, 1, 2)));
		assertFalse(LevelPeriodHelper.isNaturalHalfYear(LocalDate.of(2026, 7, 15)));
	}

	@Test
	void levelPromotionDemotionUpdatesAgentUserLevelIdNotLevelConfigTable() throws Exception {
		LevelConfigServiceImpl svc = new LevelConfigServiceImpl();
		LevelConfigMapper levelMapper = mock(LevelConfigMapper.class);
		TradeRecordsMapper tradeMapper = mock(TradeRecordsMapper.class);
		IUsersService usersService = mock(IUsersService.class);
		UsersMapper usersMapper = mock(UsersMapper.class);
		when(usersService.getBaseMapper()).thenReturn(usersMapper);

		LevelConfigEntity lv1 = new LevelConfigEntity();
		lv1.setId(1L); lv1.setLevelIndex(1); lv1.setLevelName("Bronze");
		lv1.setTradeVolume(new BigDecimal("10")); lv1.setEvaluationPeriod(EvaluationPeriodEnum.CUMULATIVE);
		LevelConfigEntity lv2 = new LevelConfigEntity();
		lv2.setId(2L); lv2.setLevelIndex(2); lv2.setLevelName("Silver");
		lv2.setTradeVolume(new BigDecimal("50")); lv2.setEvaluationPeriod(EvaluationPeriodEnum.CUMULATIVE);

		when(levelMapper.selectList(any())).thenReturn(Arrays.asList(lv1, lv2));

		UsersEntity agent = new UsersEntity();
		agent.setId(99L); agent.setLevelId(1L); agent.setLevelName("Bronze");
		when(usersMapper.selectList(any()))
			.thenReturn(Collections.singletonList(agent))
			.thenReturn(Collections.emptyList())
			.thenReturn(Collections.emptyList());

		BaseRecordVO stats = new BaseRecordVO();
		stats.setTradeVolume(new BigDecimal("80"));
		stats.setTradeNumber(5);
		stats.setNetValue(new BigDecimal("5000"));
		when(tradeMapper.selectTradeRecordsCount(any(), any(), any())).thenReturn(stats);

		setField(svc, "baseMapper", levelMapper);
		setField(svc, "agentTradeRecordMapper", tradeMapper);
		setField(svc, "usersService", usersService);

		assertTrue(svc.levelPromotionDemotion());
		assertEquals(2L, agent.getLevelId());
		assertEquals("Silver", agent.getLevelName());
		verify(usersService, times(1)).updateById(agent);
		verify(levelMapper, never()).updateById(any(LevelConfigEntity.class));
	}
}
