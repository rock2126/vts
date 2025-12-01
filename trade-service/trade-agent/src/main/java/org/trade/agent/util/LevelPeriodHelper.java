package org.trade.agent.util;

import org.trade.agent.enums.EvaluationPeriodEnum;
import org.trade.agent.enums.StatisticPeriodEnum;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.temporal.TemporalAdjusters;
import java.util.ArrayList;
import java.util.List;

import static org.trade.agent.util.TimeUtils.*;

public class LevelPeriodHelper {
	public static List<LevelPeriod> getActivePeriods() {
		List<LevelPeriod> periods = new ArrayList<>();
		LocalDate today = LocalDate.now();
		// 每日处理
		periods.add(new LevelPeriod(
			EvaluationPeriodEnum.CUMULATIVE,
			getYesterdayStart(),
			getYesterdayEnd(),
			true
		));

		// 自然月处理
		if (isNaturalMonth(today)) {
			periods.add(new LevelPeriod(
				EvaluationPeriodEnum.MONTHLY,
				getLastMonthStart(),
				getLastMonthEnd(),
				true
			));
		}

		// 自然季度处理
		if (isNaturalQuarter(today)) {
			periods.add(new LevelPeriod(
				EvaluationPeriodEnum.QUARTERLY,
				getLastQuarterStart(),
				getLastQuarterEnd(),
				true
			));
		}

		// 每半年处理
		if (isNaturalHalfYear(today)) {
			periods.add(new LevelPeriod(
				EvaluationPeriodEnum.SEMIANNUALLY,
				getLastHalfYearStart(),
				getLastHalfYearEnd(),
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

	// 半年时间计算实现
	public static LocalDateTime getLastHalfYearStart() {
		LocalDate now = LocalDate.now();
		int month = now.getMonthValue();
		LocalDate startOfHalfYear;

		if (month <= 6) {
			// 上半年
			startOfHalfYear = LocalDate.of(now.getYear() - 1, 7, 1);
		} else {
			// 下半年
			startOfHalfYear = LocalDate.of(now.getYear(), 1, 1);
		}

		return startOfHalfYear.atStartOfDay();
	}

	public static LocalDateTime getLastHalfYearEnd() {
		LocalDate now = LocalDate.now();
		int month = now.getMonthValue();
		LocalDate endOfHalfYear;

		if (month <= 6) {
			// 上半年
			endOfHalfYear = LocalDate.of(now.getYear(), 6, 30);
		} else {
			// 下半年
			endOfHalfYear = LocalDate.of(now.getYear(), 12, 31);
		}

		return endOfHalfYear.atTime(23, 59, 59);
	}


	// 检查是否是自然半年（示例）
	private static boolean isNaturalHalfYear(LocalDate date) {
		return date.getMonthValue() == 1 || date.getMonthValue() == 7;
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

	public static LocalDateTime getLastQuarterStart() {
		LocalDate now = LocalDate.now();
		int currentQuarter = (now.getMonthValue() - 1) / 3;
		YearMonth quarterStart = YearMonth.from(now)
			.minusMonths(3 * (currentQuarter + 1));
		return quarterStart.atDay(1).atStartOfDay();
	}

	public static LocalDateTime getLastQuarterEnd() {
		LocalDate now = LocalDate.now();
		int currentQuarter = (now.getMonthValue() - 1) / 3;
		YearMonth quarterEnd = YearMonth.from(now)
			.minusMonths(3 * currentQuarter)
			.minusMonths(1);
		return quarterEnd.atEndOfMonth().atTime(23, 59, 59);
	}



}
