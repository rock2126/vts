package org.trade.market.utils;

import org.trade.market.enums.KlineTypeEnum;
import java.time.*;
import java.time.temporal.TemporalAdjusters;

/** 时间戳存储为UTC；默认周/月保持UTC+8，其余固定周期保持原UTC边界。 */
public class KlineUtil {
    public static final DayOfWeek WEEK_START = DayOfWeek.SUNDAY;
    private static final ZoneId LEGACY_CALENDAR = ZoneOffset.ofHours(8);
    public static long convertKlineTypeTime(long time, String type) {
        if (KlineTypeEnum.WEEK1.getCode().equals(type)) return getFirstDayOfWeekTimestamp(time, WEEK_START);
        if (KlineTypeEnum.MON1.getCode().equals(type)) return Instant.ofEpochMilli(time).atZone(LEGACY_CALENDAR)
            .withDayOfMonth(1).toLocalDate().atStartOfDay(LEGACY_CALENDAR).toInstant().toEpochMilli();
        long duration = fixedDuration(type);
        return Math.floorDiv(time, duration) * duration;
    }

    /** 以给定柱的起点计算右边界，月长由该月份决定。 */
    public static long nextKlineTypeTime(long start, String type) {
        if (KlineTypeEnum.MON1.getCode().equals(type)) return Instant.ofEpochMilli(start).atZone(LEGACY_CALENDAR)
            .plusMonths(1).toInstant().toEpochMilli();
        return Math.addExact(start, fixedDuration(type));
    }

    /** 兼容旧调用；月周期使用当前 UTC+8 月，历史柱应使用 nextKlineTypeTime。 */
    public static long klineTypeDifference(String type) {
        long start = convertKlineTypeTime(System.currentTimeMillis(), type);
        return nextKlineTypeTime(start, type) - start;
    }

    private static long fixedDuration(String type) {
        for (KlineTypeEnum period : KlineTypeEnum.values()) {
            if (!period.getCode().equals(type)) continue;
            return switch (period) {
                case MIN1 -> 60_000L;
                case MIN5 -> 300_000L;
                case MIN15 -> 900_000L;
                case MIN30 -> 1_800_000L;
                case MIN60 -> 3_600_000L;
                case HOUR4 -> 14_400_000L;
                case DAY1 -> 86_400_000L;
                case WEEK1 -> 604_800_000L;
                default -> throw new IllegalArgumentException("VARIABLE_KLINE_PERIOD");
            };
        }
        throw new IllegalArgumentException("UNKNOWN_KLINE_PERIOD");
    }

    public static long getFirstDayOfWeekTimestamp(long timestamp, DayOfWeek firstDay) {
        return Instant.ofEpochMilli(timestamp).atZone(LEGACY_CALENDAR).toLocalDate()
            .with(TemporalAdjusters.previousOrSame(firstDay)).atStartOfDay(LEGACY_CALENDAR).toInstant().toEpochMilli();
    }
}
