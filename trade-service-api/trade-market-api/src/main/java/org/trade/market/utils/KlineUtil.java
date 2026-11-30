package org.trade.market.utils;

import org.trade.market.enums.KlineTypeEnum;
import java.time.*;
import java.time.temporal.TemporalAdjusters;

/** 所有 K 线边界均为 UTC，区间为 [start, next)。 */
public class KlineUtil {
    public static long convertKlineTypeTime(long time, String type) {
        if (KlineTypeEnum.WEEK1.getCode().equals(type)) return getFirstDayOfWeekTimestamp(time, DayOfWeek.MONDAY);
        if (KlineTypeEnum.MON1.getCode().equals(type)) return Instant.ofEpochMilli(time).atZone(ZoneOffset.UTC)
            .withDayOfMonth(1).toLocalDate().atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli();
        long duration = fixedDuration(type);
        return Math.floorDiv(time, duration) * duration;
    }

    /** 以给定柱的起点计算右边界，月长由该月份决定。 */
    public static long nextKlineTypeTime(long start, String type) {
        if (KlineTypeEnum.MON1.getCode().equals(type)) return Instant.ofEpochMilli(start).atZone(ZoneOffset.UTC)
            .plusMonths(1).toInstant().toEpochMilli();
        return Math.addExact(start, fixedDuration(type));
    }

    /** 兼容旧调用；月周期使用当前 UTC 月，历史柱应使用 nextKlineTypeTime。 */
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
        return Instant.ofEpochMilli(timestamp).atZone(ZoneOffset.UTC).toLocalDate()
            .with(TemporalAdjusters.previousOrSame(firstDay)).atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli();
    }
}
