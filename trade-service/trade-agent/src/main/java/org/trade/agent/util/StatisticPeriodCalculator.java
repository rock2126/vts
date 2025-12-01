//package org.trade.agent.util;
//
//import java.time.LocalDateTime;
//import java.time.format.DateTimeFormatter;
//
//public class StatisticPeriodCalculator {
//
//	public static void main(String[] args) {
//		LocalDateTime now = LocalDateTime.now();
//		int periodType = 0; // 0: 每月, 1: 每半年, 2: 每季度, 3: 累计
//
//		switch (periodType) {
//			case 0: // 每月
//				calculateMonthly(now);
//				break;
//			case 1: // 每半年
//				calculateSemiannually(now);
//				break;
//			case 2: // 每季度
//				calculateQuarterly(now);
//				break;
//			case 3: // 累计
//				System.out.println("累计，不需要计算周期。");
//				break;
//			default:
//				System.out.println("无效的统计周期类型。");
//		}
//	}
//
//	private static void calculateMonthly(LocalDateTime now) {
//		LocalDateTime startOfMonth = now.withDayOfMonth(1).withHour(0).withMinute(0).withSecond(0);
//		LocalDateTime nextMonth = now.plusMonths(1);
//		LocalDateTime startOfNextMonth = nextMonth.withDayOfMonth(1).withHour(0).withMinute(0).withSecond(0);
//
//		System.out.println("当前周期: " + startOfMonth.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")) + " 到 " +
//			now.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
//		System.out.println("下一个周期: " + startOfNextMonth.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")) + " 到 " +
//			startOfNextMonth.plusMonths(1).minusSeconds(1).format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
//		System.out.println("离下一个周期还有: " + java.time.Duration.between(now, startOfNextMonth).toDays() + " 天");
//	}
//
//	private static void calculateSemiannually(LocalDateTime now) {
//		LocalDateTime startOfYear = now.withDayOfYear(1).withHour(0).withMinute(0).withSecond(0);
//		LocalDateTime startOfNextHalfYear = (now.getMonthValue() <= 6) ? startOfYear.plusMonths(6) : startOfYear.plusYears(1);
//
//		LocalDateTime startOfCurrentHalfYear = (now.getMonthValue() <= 6) ? startOfYear : startOfYear.plusMonths(6);
//
//		System.out.println("当前周期: " + startOfCurrentHalfYear.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")) + " 到 " +
//			now.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
//		System.out.println("下一个周期: " + startOfNextHalfYear.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")) + " 到 " +
//			startOfNextHalfYear.plusMonths(6).minusSeconds(1).format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
//		System.out.println("离下一个周期还有: " + java.time.Duration.between(now, startOfNextHalfYear).toDays() + " 天");
//	}
//
//	private static void calculateQuarterly(LocalDateTime now) {
//		LocalDateTime startOfQuarter = LocalDateTime.of(now.getYear(), (now.getMonthValue() - 1) / 3 * 3 + 1, 1, 0, 0, 0);
//		LocalDateTime startOfNextQuarter = startOfQuarter.plusMonths(3);
//
//		System.out.println("当前周期: " + startOfQuarter.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")) + " 到 " +
//			now.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
//		System.out.println("下一个周期: " + startOfNextQuarter.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")) + " 到 " +
//			startOfNextQuarter.plusMonths(3).minusSeconds(1).format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
//		System.out.println("离下一个周期还有: " + java.time.Duration.between(now, startOfNextQuarter).toDays() + " 天");
//	}
//}
