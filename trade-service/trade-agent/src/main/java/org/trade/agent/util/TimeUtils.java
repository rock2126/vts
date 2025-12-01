package org.trade.agent.util;

import java.time.LocalDate;

public class TimeUtils {

	// 判断当前时间是否为自然月
	public static boolean isNaturalMonth(LocalDate date) {
		return date.getDayOfMonth() == 1; // 自然月的第一天
	}

	// 判断当前时间是否为自然季度
	public static boolean isNaturalQuarter(LocalDate date) {
		return (date.getMonthValue() == 1 || date.getMonthValue() == 4 ||
			date.getMonthValue() == 7 || date.getMonthValue() == 10)
			&& date.getDayOfMonth() == 1; // 只在季度的第一天返回 true
	}

	// 判断当前时间是否为自然周
	public static boolean isNaturalWeek(LocalDate date) {
		return date.getDayOfWeek().getValue() == 1; // 自然周的第一天是周一
	}

}
