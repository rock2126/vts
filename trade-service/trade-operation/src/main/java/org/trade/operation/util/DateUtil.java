package org.trade.operation.util;

import org.apache.commons.lang3.StringUtils;
import org.springframework.util.Assert;

import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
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


	public static void formatDateStr(String startTime, String endTime, Map map) {
		map.put("startDate", startTime);
		map.put("endDate", endTime);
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

	public static String getCurrentMonth() {
		// 获取当前日期
		LocalDate currentDate = LocalDate.now();
		// 定义格式化器
		DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM");
		// 格式化当前日期
		String currentMonth = currentDate.format(formatter);
		return currentMonth;
	}


	public static String getCurrentDate() {
		// 获取当前日期
		LocalDate currentDate = LocalDate.now();
		// 定义格式化器
		DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
		// 格式化当前日期
		String currentDates = currentDate.format(formatter);
		return currentDates;
	}

	public static String getLashMonth(String currentMonth){
		DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM");
		// 解析输入的年月，添加日部分为 01
		LocalDate date = LocalDate.parse(currentMonth + "-01", DateTimeFormatter.ofPattern("yyyy-MM-dd"));
		// 获取上个月
		LocalDate lastMonth = date.minusMonths(1);
		// 格式化为 yyyy-MM 形式
		String lastMonthFormatted = lastMonth.format(DateTimeFormatter.ofPattern("yyyy-MM"));
		return lastMonthFormatted;
	}
}
