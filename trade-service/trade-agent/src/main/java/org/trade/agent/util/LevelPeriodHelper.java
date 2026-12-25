package org.trade.agent.util;

import org.trade.agent.enums.EvaluationPeriodEnum;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.temporal.TemporalAdjusters;
import java.util.ArrayList;
import java.util.List;

import static org.trade.agent.util.TimeUtils.isNaturalMonth;
import static org.trade.agent.util.TimeUtils.isNaturalQuarter;

public class LevelPeriodHelper {

	public static List<LevelPeriod> getActivePeriods() {
		return getActivePeriods(LocalDate.now());
	}

	public static List<LevelPeriod> getActivePeriods(LocalDate today) {
		List<LevelPeriod> periods = new ArrayList<>();
		// 累计每日评估
		periods.add(new LevelPeriod(
			EvaluationPeriodEnum.CUMULATIVE,
			today.minusDays(1).atStartOfDay(),
			today.minusDays(1).atTime(23, 59, 59),
			true
		));

		// 自然月处理（每月 1 日）
		if (isNaturalMonth(today)) {
			periods.add(new LevelPeriod(
				EvaluationPeriodEnum.MONTHLY,
				getLastMonthStart(today),
				getLastMonthEnd(today),
				true
			));
		}

		// 自然季度处理（1/4/7/10 月 1 日）
		if (isNaturalQuarter(today)) {
			periods.add(new LevelPeriod(
				EvaluationPeriodEnum.QUARTERLY,
				getLastQuarterStart(today),
				getLastQuarterEnd(today),
				true
			));
		}

		// 每半年处理（仅 1 月 1 日与 7 月 1 日）
		if (isNaturalHalfYear(today)) {
			periods.add(new LevelPeriod(
				EvaluationPeriodEnum.SEMIANNUALLY,
				getLastHalfYearStart(today),
				getLastHalfYearEnd(today),
				true
			));
		}

		return periods;
	}

	public static LocalDateTime getLastHalfYearStart() {
		return getLastHalfYearStart(LocalDate.now());
	}

	public static LocalDateTime getLastHalfYearStart(LocalDate now) {
		LocalDate startOfHalfYear = now.getMonthValue() <= 6
			? LocalDate.of(now.getYear() - 1, 7, 1)
			: LocalDate.of(now.getYear(), 1, 1);
		return startOfHalfYear.atStartOfDay();
	}

	public static LocalDateTime getLastHalfYearEnd() {
		return getLastHalfYearEnd(LocalDate.now());
	}

	public static LocalDateTime getLastHalfYearEnd(LocalDate now) {
		LocalDate endOfHalfYear = now.getMonthValue() <= 6
			? LocalDate.of(now.getYear() - 1, 12, 31)
			: LocalDate.of(now.getYear(), 6, 30);
		return endOfHalfYear.atTime(23, 59, 59);
	}

	public static boolean isNaturalHalfYear(LocalDate date) {
		return (date.getMonthValue() == 1 || date.getMonthValue() == 7) && date.getDayOfMonth() == 1;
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
		return getLastMonthStart(LocalDate.now());
	}

	public static LocalDateTime getLastMonthStart(LocalDate now) {
		return now.minusMonths(1).with(TemporalAdjusters.firstDayOfMonth()).atStartOfDay();
	}

	public static LocalDateTime getLastMonthEnd() {
		return getLastMonthEnd(LocalDate.now());
	}

	public static LocalDateTime getLastMonthEnd(LocalDate now) {
		return now.minusMonths(1).with(TemporalAdjusters.lastDayOfMonth()).atTime(23, 59, 59);
	}

	public static LocalDateTime getLastQuarterStart() {
		return getLastQuarterStart(LocalDate.now());
	}

	public static LocalDateTime getLastQuarterStart(LocalDate now) {
		int currentQuarterStartMonth = ((now.getMonthValue() - 1) / 3) * 3 + 1;
		YearMonth lastQuarterStart = YearMonth.of(now.getYear(), currentQuarterStartMonth).minusMonths(3);
		return lastQuarterStart.atDay(1).atStartOfDay();
	}

	public static LocalDateTime getLastQuarterEnd() {
		return getLastQuarterEnd(LocalDate.now());
	}

	public static LocalDateTime getLastQuarterEnd(LocalDate now) {
		int currentQuarterStartMonth = ((now.getMonthValue() - 1) / 3) * 3 + 1;
		YearMonth lastQuarterEnd = YearMonth.of(now.getYear(), currentQuarterStartMonth).minusMonths(1);
		return lastQuarterEnd.atEndOfMonth().atTime(23, 59, 59);
	}

}
