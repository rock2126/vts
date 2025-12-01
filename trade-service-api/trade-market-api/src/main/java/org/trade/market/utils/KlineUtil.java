package org.trade.market.utils;

import org.trade.market.enums.KlineTypeEnum;

import java.time.*;
import java.time.temporal.TemporalAdjusters;

/**
 * K线工具类型
 */
public class KlineUtil {

	/**
	 * 转换K线类型时间
	 * @param time
	 * @param klineType
	 * @return
	 */
	public static long convertKlineTypeTime(long time, String klineType) {
		long convertTime = 0;
		if (KlineTypeEnum.MIN1.getCode().equals(klineType)) convertTime = time - time % (60*1000);
		else if (KlineTypeEnum.MIN5.getCode().equals(klineType)) convertTime = time - time % (60*5*1000);
		else if (KlineTypeEnum.MIN15.getCode().equals(klineType)) convertTime = time - time % (60*15*1000);
		else if (KlineTypeEnum.MIN30.getCode().equals(klineType)) convertTime = time - time % (60*30*1000);
		else if (KlineTypeEnum.MIN60.getCode().equals(klineType)) convertTime = time - time % (60*60*1000);
		else if (KlineTypeEnum.HOUR4.getCode().equals(klineType)) convertTime = time - time % (60*60*4*1000);
		else if (KlineTypeEnum.DAY1.getCode().equals(klineType)) convertTime = time - time % (60*60*24*1000);
		else if (KlineTypeEnum.WEEK1.getCode().equals(klineType)) convertTime = getFirstDayOfWeekTimestamp(time, DayOfWeek.MONDAY);
		else if (KlineTypeEnum.MON1.getCode().equals(klineType)){
			// 使用时间戳构建Instant对象, 转换Instant对象到默认时区的LocalDateTime
			Instant instant = Instant.ofEpochMilli(time);
			LocalDateTime now = LocalDateTime.ofInstant(instant, ZoneOffset.of("+08:00"));
			LocalDateTime month = LocalDateTime.of(now.getYear(), now.getMonth(), 1, 0, 0, 0);
			convertTime = month.toEpochSecond(ZoneOffset.of("+08:00")) * 1000;
		}
		return convertTime;
	}

	/**
	 * K线类型时间差值
	 * @param klineType
	 * @return
	 */
	public static long klineTypeDifference(String klineType) {
		long convertTime = 0;
		if (KlineTypeEnum.MIN1.getCode().equals(klineType)) convertTime = 60*1000;
		else if (KlineTypeEnum.MIN5.getCode().equals(klineType)) convertTime = 60*5*1000;
		else if (KlineTypeEnum.MIN15.getCode().equals(klineType)) convertTime = 60*15*1000;
		else if (KlineTypeEnum.MIN30.getCode().equals(klineType)) convertTime = 60*30*1000;
		else if (KlineTypeEnum.MIN60.getCode().equals(klineType)) convertTime = 60*60*1000;
		else if (KlineTypeEnum.HOUR4.getCode().equals(klineType)) convertTime = 60*60*4*1000;
		else if (KlineTypeEnum.DAY1.getCode().equals(klineType)) convertTime = 60*60*24*1000;
		else if (KlineTypeEnum.WEEK1.getCode().equals(klineType)) convertTime = 60*60*24*7*1000;
		else if (KlineTypeEnum.MON1.getCode().equals(klineType)) {
			// 使用时间戳构建Instant对象, 转换Instant对象到默认时区的LocalDateTime
			LocalDateTime now = LocalDateTime.now();
			LocalDateTime nowMonth = LocalDateTime.of(now.getYear(), now.getMonth(), 1, 0, 0, 0);
			long nowMonTime = nowMonth.toEpochSecond(ZoneOffset.of("+08:00"));
			LocalDateTime lastMonth = LocalDateTime.of(now.getYear(), now.getMonth().getValue()-1, 1, 0, 0, 0);
			long lastMonTime = lastMonth.toEpochSecond(ZoneOffset.of("+08:00"));
			convertTime = (nowMonTime - lastMonTime) * 1000;
		}
		return convertTime;
	}

	/**
	 * 获取时间戳所在周的第一天的时间戳
	 * @param timestamp 输入时间戳（毫秒）
	 * @param firstDay 一周的第一天（DayOfWeek.MONDAY或DayOfWeek.SUNDAY等）
	 * @return 当天00:00:00的时间戳
	 */
	public static long getFirstDayOfWeekTimestamp(long timestamp, DayOfWeek firstDay) {
		return Instant.ofEpochMilli(timestamp)
			.atZone(ZoneId.systemDefault())
			.toLocalDate()
			.with(TemporalAdjusters.previousOrSame(firstDay))
			.atStartOfDay(ZoneId.systemDefault())
			.toInstant()
			.toEpochMilli();
	}
}
