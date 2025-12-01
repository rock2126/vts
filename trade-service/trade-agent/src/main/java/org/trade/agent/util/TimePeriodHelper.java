package org.trade.agent.util;

import org.trade.agent.enums.StatisticPeriodEnum;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.time.temporal.TemporalAdjusters;
import java.util.ArrayList;
import java.util.List;

import static org.trade.agent.util.TimeUtils.*;

public class TimePeriodHelper {
	public static List<TimePeriod> getActivePeriods() {
		List<TimePeriod> periods = new ArrayList<>();
		LocalDate today = LocalDate.now();


		// 每日处理（添加自然天判断）
		if (isNaturalDay(today)) {
			periods.add(new TimePeriod(
				StatisticPeriodEnum.DAY,
				getYesterdayStart(),
				getYesterdayEnd(),
				true
			));
		}

		// 自然周处理
		if (isNaturalWeek(today)) {
			periods.add(new TimePeriod(
				StatisticPeriodEnum.WEEK,
				getLastWeekStart(),
				getLastWeekEnd(),
				true
			));
		}

		// 自然月处理
		if (isNaturalMonth(today)) {
			periods.add(new TimePeriod(
				StatisticPeriodEnum.MONTH,
				getLastMonthStart(),
				getLastMonthEnd(),
				true
			));
		}

		// 自然季度处理
		if (isNaturalQuarter(today)) {
			periods.add(new TimePeriod(
				StatisticPeriodEnum.QUARTER,
				getLastQuarterStart(),
				getLastQuarterEnd(),
				true
			));
		}

		return periods;
	}

	// 时间计算实现（示例）
	private static LocalDateTime getYesterdayStart() {
		return LocalDate.now().minusDays(1).atStartOfDay();
	}

	private static LocalDateTime getYesterdayEnd() {
		return LocalDate.now().minusDays(1).atTime(23,59,59);
	}

	private static LocalDateTime getTodayEnd() {
		return LocalDate.now().minusDays(0).atTime(23,59,59);
	}


	public static LocalDateTime getLastWeekStart() {
		return LocalDate.now()
			.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
			.minusWeeks(1)
			.atStartOfDay();
	}

	public static LocalDateTime getLastWeekEnd() {
		return getLastWeekStart().toLocalDate().plusDays(6).atTime(23, 59, 59);
	}

	public static LocalDateTime getLastMonthStart() {
		LocalDate firstDay = LocalDate.now()
			.minusMonths(1)
			.with(TemporalAdjusters.firstDayOfMonth());
		return firstDay.atStartOfDay();
	}

	public static LocalDateTime getLastMonthEnd() {
		LocalDate lastDay = LocalDate.now()
			.minusMonths(1)
			.with(TemporalAdjusters.lastDayOfMonth());
		return lastDay.atTime(23, 59, 59);
	}

//	public static void main(String[] args) {
//		LocalDateTime lastQuarterStart = getLastQuarterStart();
//		LocalDateTime lastQuarterEnd = getLastQuarterEnd();
//		DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
//		System.out.println("上个季度的起始时间: " + lastQuarterStart.format(formatter));
//		System.out.println("上个季度的结束时间: " + lastQuarterEnd.format(formatter));
//	}

	public static LocalDateTime getLastQuarterStart() {
		LocalDate now = LocalDate.now();
		int currentYear = now.getYear();
		int currentMonth = now.getMonthValue();
		int currentQuarter = (currentMonth - 1) / 3;
		int year;
		int startMonth;
		if (currentQuarter == 0) {
			// 去年第四季度（10月）
			year = currentYear - 1;
			startMonth = 10;
		} else {
			// 今年前三个季度
			year = currentYear;
			startMonth = (currentQuarter - 1) * 3 + 1;
		}
		return YearMonth.of(year, startMonth)
			.atDay(1)
			.atStartOfDay();
	}

	public static LocalDateTime getLastQuarterEnd() {
		LocalDate now = LocalDate.now();
		int currentYear = now.getYear();
		int currentMonth = now.getMonthValue();
		int currentQuarter = (currentMonth - 1) / 3;
		int year;
		int endMonth;
		if (currentQuarter == 0) {
			// 去年第四季度（12月）
			year = currentYear - 1;
			endMonth = 12;
		} else {
			// 今年前三个季度
			year = currentYear;
			endMonth = currentQuarter * 3;
		}
		return YearMonth.of(year, endMonth)
			.atEndOfMonth()
			.atTime(23, 59, 59);
	}
	// 新增自然天判断方法
	private static boolean isNaturalDay(LocalDate today) {
		LocalDateTime now = LocalDateTime.now();
		// 当前时间是否已超过今天的00:00:00（即进入新一天）
		return now.isAfter(today.atStartOfDay());
	}
}
