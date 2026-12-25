package org.trade.agent.util;

import org.trade.agent.enums.StatisticPeriodEnum;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.temporal.TemporalAdjusters;
import java.util.Date;

public class DateTimeUtils {

	public static String convertLocalDateTimeToString(LocalDateTime dateTime) {
		if (dateTime == null) {
			return null;
		}
		DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
		return dateTime.format(formatter);
	}

	public static Date getEstimatedSettlementTime(StatisticPeriodEnum statisticPeriod, Date orderTime) {
		if (statisticPeriod == null || orderTime == null) {
			return null;
		}
		ZoneId zone = ZoneId.systemDefault();
		LocalDateTime orderDateTime = LocalDateTime.ofInstant(orderTime.toInstant(), zone);
		LocalDate orderDate = orderDateTime.toLocalDate();
		LocalDateTime estimated;
		switch (statisticPeriod) {
			case REAL_TIME:
				estimated = orderDateTime.plusSeconds(5);
				break;
			case DAY:
				estimated = orderDate.plusDays(1).atStartOfDay();
				break;
			case WEEK:
				// 下一个自然周周一 00:00:00（周日平仓 -> 次日周一；周一平仓 -> 下周一）
				estimated = orderDate.with(TemporalAdjusters.next(DayOfWeek.MONDAY)).atStartOfDay();
				break;
			case MONTH:
				// 下一个自然月 1 日 00:00:00
				estimated = orderDate.plusMonths(1).withDayOfMonth(1).atStartOfDay();
				break;
			case QUARTER:
				// 下一个自然季度首月 1 日 00:00:00
				int quarterStartMonth = ((orderDate.getMonthValue() - 1) / 3) * 3 + 1;
				estimated = LocalDate.of(orderDate.getYear(), quarterStartMonth, 1).plusMonths(3).atStartOfDay();
				break;
			default:
				return null;
		}
		return Date.from(estimated.atZone(zone).toInstant());
	}

}
