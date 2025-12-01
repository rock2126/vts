package org.trade.operation.util;

import org.apache.commons.lang3.StringUtils;
import org.springframework.util.Assert;

import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Calendar;
import java.util.Date;
import java.util.Map;

/**
 * Created by lwb on 2024/8/9.
 */
public class DateUtil {

	/**
	 * 获取 开始时间的 0.0.0 和结束时间的 23.59.59
	 *
	 * @param startTime
	 * @param endTime
	 * @param map
	 */
	public static void formatDate(String startTime, String endTime, Map map) {
		SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
		Date startDate = null;
		Date endDate = null;
		try {
			if (StringUtils.isNotEmpty(startTime)) {
				startDate = simpleDateFormat.parse(startTime + " 00:00:00");
			}
			if (StringUtils.isNotEmpty(endTime)) {
				endDate = simpleDateFormat.parse(endTime + " 23:59:59");
			}
		} catch (Exception e) {
			Assert.isTrue(false, "日期格式化错误。");
		}
		map.put("startDate", startDate);
		map.put("endDate", endDate);
	}

	/**
	 * 获取格式化时间
	 *
	 * @param format
	 * @return
	 */
	public static String getNowFormat(String format) {
		SimpleDateFormat simpleDateFormat = new SimpleDateFormat(format);
		String rstr = simpleDateFormat.format(new Date());
		return rstr;
	}

	/**
	 * 格式化日期
	 *
	 * @param format
	 * @param dateStr
	 * @return
	 */
	public static Date getDate(String format, String dateStr) {
		try {
			SimpleDateFormat simpleDateFormat = new SimpleDateFormat(format);
			Date date = simpleDateFormat.parse(dateStr);
			return date;
		} catch (Exception e) {
			return null;
		}
	}

	public static String getCurrentDayStartTime() {
		// 获取当前日期
		LocalDate today = LocalDate.now();
		// 获取开始时间（当前日期的00:00:00）
		LocalDateTime startOfDay = today.atStartOfDay();
		// 获取结束时间（当前日期的23:59:59）
		LocalDateTime endOfDay = today.atTime(23, 59, 59);
		// 定义时间格式
		DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
		// 格式化为字符串
		String startTime = startOfDay.format(formatter);
		String endTime = endOfDay.format(formatter);
		return startTime;
	}

	public static String getCurrentDayEndTime() {
		// 获取当前日期
		LocalDate today = LocalDate.now();
		// 获取开始时间（当前日期的00:00:00）
		LocalDateTime startOfDay = today.atStartOfDay();
		// 获取结束时间（当前日期的23:59:59）
		LocalDateTime endOfDay = today.atTime(23, 59, 59);
		// 定义时间格式
		DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
		// 格式化为字符串
		String startTime = startOfDay.format(formatter);
		String endTime = endOfDay.format(formatter);
		return endTime;
	}


	public static boolean isMoreThanMinutesAgo(Date createTime, Integer time) {
		// 获取当前时间
		Date currentTime = new Date();
		// 将当前时间减去30分钟
		Calendar calendar = Calendar.getInstance();
		calendar.setTime(currentTime);
		calendar.add(Calendar.MINUTE, -time);
		Date thirtyMinutesAgo = calendar.getTime();
		// 判断创建时间是否早于30分钟前的时间
		return createTime.before(thirtyMinutesAgo);
	}

	public static Date offsetMinute(Date date, int minutes) {
		if (date == null) {
			date = new Date(); // 默认当前时间
		}
		Calendar calendar = Calendar.getInstance();
		calendar.setTime(date);
		calendar.add(Calendar.MINUTE, -minutes); // 分钟偏移
		return calendar.getTime();
	}
}
