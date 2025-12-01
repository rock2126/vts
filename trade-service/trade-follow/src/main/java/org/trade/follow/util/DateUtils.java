package org.trade.follow.util;

import org.apache.commons.lang.StringUtils;
import org.joda.time.DateTime;
import org.joda.time.PeriodType;

import java.time.*;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;


public class DateUtils {
	public final static String YYMMDDHHMMSS = "yyyyMMddHHmmss";
	public final static String PATTERN = "yyyy-MM-dd";
	public final static String TIMESTAMP = "yyyy-MM-dd HH:mm:ss";
	public final static String YY_MM_DD_HH_MM = "yyyy-MM-dd HH:mm";
	public final static String HH_MM_SS = "HH:mm:ss";
	public final static String HH_MM = "HH:mm";
	public final static String MM_DD_HH_MM = "MM月dd日 HH:mm分";
	public final static String YEAR_MONTH = "yyyy-MM";
	public static final String DATE_FORMAT_YYYYMMDD = "yyyy年MM月dd日";


	/**
	 * 计算两个LocalDateTime对象之间的小时数差。
	 *
	 * @param startTime 开始时间
	 * @param endTime   结束时间
	 * @return 两个时间点之间的小时数
	 */
	public static long calculateHoursBetween(LocalDateTime startTime, LocalDateTime endTime) {
		Duration duration = Duration.between(startTime, endTime);
		return duration.toHours() < 0 ? 0 : duration.toHours();
	}

	/**
	 * 计算两个LocalDateTime对象之间的秒数数差。
	 *
	 * @param startTime 开始时间
	 * @param endTime   结束时间
	 * @return 两个时间点之间的小时数
	 */
	public static long calculateSecondsBetween(LocalDateTime startTime, LocalDateTime endTime) {
		Duration duration = Duration.between(startTime, endTime);
		return duration.getSeconds() < 0 ? 0 : duration.getSeconds();
	}


	public static long calculateDaysBetween(LocalDateTime startTime, LocalDateTime endTime) {
		Duration duration = Duration.between(startTime, endTime);
		return duration.toDays() < 0 ? 0 : duration.toDays();
	}

	/**
	 * 将 Date 对象转换为 LocalDateTime。
	 *
	 * @param date 要转换的 Date 对象。
	 * @return 转换后的 LocalDateTime 对象。
	 */
	public static LocalDateTime convertDateToLocalDateTime(Date date) {
		if (date == null) {
			throw new IllegalArgumentException("Date must not be null");
		}

		// 将Date转换为Instant
		return date.toInstant()
			.atZone(ZoneId.systemDefault()) // 使用系统默认时区
			.toLocalDateTime();            // 转换为LocalDateTime
	}

}
