package org.trade.agent.util;

import org.trade.agent.enums.StatisticPeriodEnum;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.temporal.TemporalAdjusters;
import java.util.ArrayList;
import java.util.List;

import static org.trade.agent.util.TimeUtils.*;

public class InstantPeriodHelper {
	public static List<TimePeriod> getActivePeriods() {
		List<TimePeriod> periods = new ArrayList<>();
		LocalDate today = LocalDate.now();

		// 实时处理
		periods.add(new TimePeriod(
			StatisticPeriodEnum.REAL_TIME,
			getYesterdayStart(),
			getTodayEnd(),
			true
		));

		return periods;
	}

	// 时间计算实现（示例）
	private static LocalDateTime getYesterdayStart() {
		return LocalDate.now().minusDays(1).atStartOfDay();
	}

	private static LocalDateTime getTodayEnd() {
		return LocalDate.now().minusDays(0).atTime(23,59,59);
	}



}
