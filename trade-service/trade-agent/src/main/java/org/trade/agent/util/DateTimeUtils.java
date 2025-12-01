package org.trade.agent.util;

import org.trade.agent.enums.StatisticPeriodEnum;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Calendar;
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
		Calendar calendar = Calendar.getInstance();
		if (statisticPeriod.equals(StatisticPeriodEnum.REAL_TIME)) {
			// 实时，设置为订单时间并加五秒
			calendar.setTime(orderTime);
			calendar.add(Calendar.SECOND, 5);
			return calendar.getTime();
		} else if (statisticPeriod.equals(StatisticPeriodEnum.DAY)) {
			// 按天，设置为自然天结束时间
			calendar.setTime(orderTime);
			calendar.add(Calendar.DAY_OF_MONTH, 1); // 加一天
			calendar.set(Calendar.HOUR_OF_DAY, 0);
			calendar.set(Calendar.MINUTE, 0);
			calendar.set(Calendar.SECOND, 0);
			calendar.set(Calendar.MILLISECOND, 0);
			return calendar.getTime();
		} else if (statisticPeriod.equals(StatisticPeriodEnum.WEEK)) {
			// 按周，设置为自然周结束时间（下一个星期日）
			calendar.setTime(orderTime);
			calendar.set(Calendar.DAY_OF_WEEK, Calendar.SUNDAY); // 设置为本周日
			calendar.add(Calendar.WEEK_OF_YEAR, 1); // 加一周
			calendar.add(Calendar.DAY_OF_YEAR, 1); // 加一天
			calendar.set(Calendar.HOUR_OF_DAY, 0);
			calendar.set(Calendar.MINUTE, 0);
			calendar.set(Calendar.SECOND, 0);
			calendar.set(Calendar.MILLISECOND, 0);
			return calendar.getTime();
		} else if (statisticPeriod.equals(StatisticPeriodEnum.MONTH)) {
			// 按月，设置为自然月结束时间
			calendar.setTime(orderTime);
			calendar.set(Calendar.DAY_OF_MONTH, 1); // 设置为本月的第一天
			calendar.add(Calendar.MONTH, 1); // 加一个月
			calendar.add(Calendar.DAY_OF_YEAR, 1); // 加一天
			calendar.set(Calendar.HOUR_OF_DAY, 0);
			calendar.set(Calendar.MINUTE, 0);
			calendar.set(Calendar.SECOND, 0);
			calendar.set(Calendar.MILLISECOND, 0);
			calendar.add(Calendar.DAY_OF_MONTH, -1); // 减去一天，得到上个月的最后一天
			return calendar.getTime();
		} else if (statisticPeriod.equals(StatisticPeriodEnum.QUARTER)) {
			calendar.setTime(orderTime); // 设置为订单时间
            // 获取当前月份
			int month = calendar.get(Calendar.MONTH);
            // 计算下一个季度结束月份
			int quarterEndMonth;
			if (month >= Calendar.OCTOBER) {
				quarterEndMonth = Calendar.DECEMBER; // 下一个季度为第一季度
			} else if (month >= Calendar.JULY) {
				quarterEndMonth = Calendar.SEPTEMBER; // 下一个季度为第四季度
			} else if (month >= Calendar.APRIL) {
				quarterEndMonth = Calendar.JUNE; // 下一个季度为第三季度
			} else {
				quarterEndMonth = Calendar.MARCH; // 下一个季度为第二季度
			}
            // 设置为下一个季度结束月份的最后一天
			calendar.set(Calendar.MONTH, quarterEndMonth);
			calendar.set(Calendar.DAY_OF_MONTH, 1); // 设置为下个月的第一天
			calendar.add(Calendar.MONTH, 1); // 加一个月
			calendar.add(Calendar.DAY_OF_MONTH, 0);
           // 设置时间为零点
			calendar.set(Calendar.HOUR_OF_DAY, 0);
			calendar.set(Calendar.MINUTE, 0);
			calendar.set(Calendar.SECOND, 0);
			calendar.set(Calendar.MILLISECOND, 0);
			return calendar.getTime(); // 返回下个自然季度的结束时间
		}
		return null;
	}


}
