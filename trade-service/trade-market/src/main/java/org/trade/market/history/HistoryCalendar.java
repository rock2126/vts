package org.trade.market.history;

import org.trade.market.utils.BrokerZone;

import org.trade.market.utils.KlineUtil;
import java.time.*;
import java.time.temporal.TemporalAdjusters;

/** UTC storage, venue-local boundaries. Calendar days may have 23 or 25 hours. */
public final class HistoryCalendar {
    public record Bucket(long start, long end) {}
    private HistoryCalendar() {}
    public static Bucket bucket(long time, String type, String timezone) {
        ZoneId zone = BrokerZone.resolve(timezone);
        ZonedDateTime source = Instant.ofEpochMilli(time).atZone(zone);
        LocalDate date = source.toLocalDate();
        LocalDate first;
        LocalDate next;
        switch (type) {
            case "1day": first = date; next = date.plusDays(1); break;
            case "1week": first = date.with(TemporalAdjusters.previousOrSame(KlineUtil.WEEK_START)); next = first.plusWeeks(1); break;
            case "1mon": first = date.withDayOfMonth(1); next = first.plusMonths(1); break;
            case "60min": case "4hour": {
                int hours = "60min".equals(type) ? 1 : 4;
                LocalDateTime local = date.atStartOfDay().plusHours(source.getHour() / hours * hours);
                ZonedDateTime start = ZonedDateTime.ofLocal(local, zone, source.getOffset());
                var offsets = zone.getRules().getValidOffsets(local);
                ZonedDateTime end = hours == 1 && offsets.size() == 2 && start.getOffset().equals(offsets.get(0))
                    ? ZonedDateTime.ofLocal(local, zone, offsets.get(1))
                    : ZonedDateTime.ofLocal(local.plusHours(hours), zone, start.getOffset());
                return new Bucket(start.toInstant().toEpochMilli(), end.toInstant().toEpochMilli());
            }
            default: {
                long start = KlineUtil.convertKlineTypeTime(time, type);
                return new Bucket(start, KlineUtil.nextKlineTypeTime(start, type));
            }
        }
        return new Bucket(first.atStartOfDay(zone).toInstant().toEpochMilli(), next.atStartOfDay(zone).toInstant().toEpochMilli());
    }
}
