package org.trade.agent.util;

import org.trade.agent.enums.EvaluationPeriodEnum;
import org.trade.agent.vo.EvaluationPeriodVO;

import java.time.LocalDateTime;

public class EvaluationPeriodCalculator {

	public static EvaluationPeriodVO calculateTimeRange(EvaluationPeriodEnum periodType) {
		EvaluationPeriodVO evaluationPeriodVO = new EvaluationPeriodVO();
		LocalDateTime now = LocalDateTime.now();
		switch (periodType) {
			case MONTHLY:
				calculateMonthly(now, evaluationPeriodVO);
				break;
			case SEMIANNUALLY:
				calculateSemiannually(now, evaluationPeriodVO);
				break;
			case QUARTERLY:
				calculateQuarterly(now, evaluationPeriodVO);
				break;
			case CUMULATIVE:
				// 累计不需要计算
				calculateCumlative(now, evaluationPeriodVO);
				break;
			default:
				throw new IllegalArgumentException("无效的统计周期类型。");
		}
		return evaluationPeriodVO;
	}

	private static void calculateCumlative(LocalDateTime now, EvaluationPeriodVO evaluationPeriodVO) {
		evaluationPeriodVO.setDaysUntilNext(1l);
	}

	private static void calculateMonthly(LocalDateTime now, EvaluationPeriodVO evaluationPeriodVO) {
		LocalDateTime startOfMonth = now.withDayOfMonth(1).withHour(0).withMinute(0).withSecond(0);
		LocalDateTime nextMonth = now.plusMonths(1);
		LocalDateTime startOfNextMonth = nextMonth.withDayOfMonth(1).withHour(0).withMinute(0).withSecond(0);
		evaluationPeriodVO.setCurrentStartTime(startOfMonth);
		evaluationPeriodVO.setCurrentEndTime(now);
		evaluationPeriodVO.setNextStartTime(startOfNextMonth);
		evaluationPeriodVO.setNextEndTime(startOfNextMonth.plusMonths(1).minusSeconds(1));
		evaluationPeriodVO.setDaysUntilNext(java.time.Duration.between(now, startOfNextMonth).toDays());
	}

	private static void calculateSemiannually(LocalDateTime now, EvaluationPeriodVO evaluationPeriodVO) {
		LocalDateTime startOfYear = now.withDayOfYear(1).withHour(0).withMinute(0).withSecond(0);
		LocalDateTime startOfNextHalfYear = (now.getMonthValue() <= 6) ? startOfYear.plusMonths(6) : startOfYear.plusYears(1);
		LocalDateTime startOfCurrentHalfYear = (now.getMonthValue() <= 6) ? startOfYear : startOfYear.plusMonths(6);
		evaluationPeriodVO.setCurrentStartTime(startOfCurrentHalfYear);
		evaluationPeriodVO.setCurrentEndTime(now);
		evaluationPeriodVO.setNextStartTime(startOfNextHalfYear);
		evaluationPeriodVO.setNextEndTime(startOfNextHalfYear.plusMonths(6).minusSeconds(1));
		evaluationPeriodVO.setDaysUntilNext(java.time.Duration.between(now, startOfNextHalfYear).toDays());
	}

	private static void calculateQuarterly(LocalDateTime now, EvaluationPeriodVO evaluationPeriodVO) {
		LocalDateTime startOfQuarter = LocalDateTime.of(now.getYear(), (now.getMonthValue() - 1) / 3 * 3 + 1, 1, 0, 0, 0);
		LocalDateTime startOfNextQuarter = startOfQuarter.plusMonths(3);
		evaluationPeriodVO.setCurrentStartTime(startOfQuarter);
		evaluationPeriodVO.setCurrentEndTime(now);
		evaluationPeriodVO.setNextStartTime(startOfNextQuarter);
		evaluationPeriodVO.setNextEndTime(startOfNextQuarter.plusMonths(3).minusSeconds(1));
		evaluationPeriodVO.setDaysUntilNext(java.time.Duration.between(now, startOfNextQuarter).toDays());
	}
}
