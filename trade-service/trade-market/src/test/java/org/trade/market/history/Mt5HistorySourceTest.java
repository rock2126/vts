package org.trade.market.history;

import org.junit.jupiter.api.*;
import org.trade.market.conf.StaticCacheInfo;
import org.trade.market.entity.QuoteSourceEntity;
import org.trade.market.enums.*;
import org.trade.market.mt5.mt5.Bar;
import java.time.*;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;

class Mt5HistorySourceTest {
    @Test void newYorkCloseUsesUsDstEvenWhenEuropeanDatesDiffer() {
        String zone = "Broker/NewYorkClose";
        for (String time : List.of("2026-03-15T21:00:00Z","2026-10-28T21:00:00Z","2026-12-01T22:00:00Z")) {
            long start = Instant.parse(time).toEpochMilli();
            assertEquals(start, HistoryCalendar.bucket(start+1000,"1day",zone).start());
        }
    }
    static Mt5HistoryProperties.Route route() {
        var r = new Mt5HistoryProperties.Route(); r.setSymbol("TEST"); r.setQuoteSourceCode("history-test");
        r.setSourceSymbol("EURUSD.a"); r.setFrom("2026-01-01T00:00:00Z");
        r.setTimestampZone("UTC"); r.setCalendarZone("Europe/Helsinki"); return r;
    }
    static Bar bar(LocalDateTime time) {
        Bar b = new Bar(); b.Time=time; b.OpenPrice=100; b.HighPrice=110; b.LowPrice=90; b.ClosePrice=105; return b;
    }
    @BeforeEach void setup() {
        var quoteSource = new QuoteSourceEntity(); quoteSource.setQuoteSourceType(QuoteSourceType.MT5); quoteSource.setStatus(UsableStatus.ENABLE);
        quoteSource.setConfInfo("{\"host\":\"localhost\",\"port\":443,\"login\":1,\"password\":\"test-only\"}");
        StaticCacheInfo.quoteSourceConfigMap.put("history-test",quoteSource);
    }
    @AfterEach void clean() { StaticCacheInfo.quoteSourceConfigMap.remove("history-test"); }

    @Test void discoversOnlyResolvedMt51MappingsAndUsesFixedTwoYearStart() {
        var props=new Mt5HistoryProperties();props.setEnabled(true);props.setQuoteSourceCode("mt51");
        props.setFrom("2024-11-30T00:00:00Z");props.setTimestampZone("UTC");props.setCalendarZone("Europe/Helsinki");
        StaticCacheInfo.quoteSourceSymbolsMap.put("mt51",List.of("EURUSD.a"));
        StaticCacheInfo.subscribeSymbolMap.put("mt51-EURUSD.a",List.of("EURUSD"));
        StaticCacheInfo.subscribeSymbolMap.put("mt51-MISSING",List.of("MISSING"));
        try {
            assertEquals(1,props.resolvedRoutes().size());
            assertEquals("EURUSD.a",props.route("EURUSD").getSourceSymbol());
            assertEquals("2024-11-30T00:00:00Z",props.route("EURUSD").getFrom());
        } finally {
            StaticCacheInfo.quoteSourceSymbolsMap.remove("mt51");
            StaticCacheInfo.subscribeSymbolMap.remove("mt51-EURUSD.a");StaticCacheInfo.subscribeSymbolMap.remove("mt51-MISSING");
        }
    }

    @Test void slicesTwoDayResponsesToExactHalfOpenWindowAndSorts() throws Exception {
        List<LocalDate> dates=new ArrayList<>();
        var source=new Mt5HistorySource() {
            protected List<Bar> readDay(long l,String p,String h,int port,String s,LocalDate d,int timeout) {
                assertEquals("EURUSD.a",s); dates.add(d);
                return List.of(bar(d.atTime(23,59)),bar(d.atStartOfDay()));
            }
        };
        long from=Instant.parse("2026-01-02T23:59:00Z").toEpochMilli();
        var result=source.fetch(route(),from,from+120000,1000);
        assertEquals(2,dates.size()); assertEquals(2,result.bars().size());
        assertEquals(from,result.bars().get(0).getTimestamp());
        assertEquals(from+60000,result.bars().get(1).getTimestamp());
    }
    @Test void fallBackOutsideRequestedWindowCannotBlockOtherHoursOfTheDay() throws Exception {
        var route = route();
        route.setTimestampZone("Europe/Helsinki");
        var source = new Mt5HistorySource() {
            protected List<Bar> readDay(long l, String p, String h, int port, String s, LocalDate d, int timeout) {
                return List.of(bar(d.atTime(3, 30)), bar(d.atTime(7, 0)));
            }
        };
        long morning = Instant.parse("2026-10-25T05:00:00Z").toEpochMilli();
        assertEquals(1, source.fetch(route, morning, morning + 60_000, 1000).bars().size());
        for (String overlap : List.of("2026-10-25T00:30:00Z", "2026-10-25T01:30:00Z")) {
            long start = Instant.parse(overlap).toEpochMilli();
            assertThrows(IllegalArgumentException.class, () -> source.fetch(route, start, start + 60_000, 1000));
        }
    }

    @Test void successfulEmptyDayIsDifferentFromFailure() throws Exception {
        var source=new Mt5HistorySource() {
            protected List<Bar> readDay(long l,String p,String h,int port,String s,LocalDate d,int timeout) { return List.of(); }
        };
        assertTrue(source.fetch(route(),route().start(),route().start()+60000,1000).bars().isEmpty());
        var failing=new Mt5HistorySource() {
            protected List<Bar> readDay(long l,String p,String h,int port,String s,LocalDate d,int timeout) throws Exception {
                throw new java.util.concurrent.TimeoutException();
            }
        };
        assertThrows(java.util.concurrent.TimeoutException.class,()->failing.fetch(route(),route().start(),route().start()+60000,1000));
    }
    @Test void rejectsWrongDateDuplicateInvalidOhlcAndAmbiguousDstMinutes() {
        LocalDate date=LocalDate.of(2026,1,1); Bar b=bar(date.atStartOfDay());
        assertThrows(IllegalArgumentException.class,()->Mt5HistorySource.normalize(List.of(b,b),date,ZoneOffset.UTC));
        assertThrows(IllegalArgumentException.class,()->Mt5HistorySource.normalize(List.of(b),date.plusDays(1),ZoneOffset.UTC));
        b.HighPrice=1;
        assertThrows(IllegalArgumentException.class,()->Mt5HistorySource.normalize(List.of(b),date,ZoneOffset.UTC));
        LocalDate fall=LocalDate.of(2026,10,25);
        assertThrows(IllegalArgumentException.class,()->Mt5HistorySource.normalize(List.of(bar(fall.atTime(3,30))),fall,ZoneId.of("Europe/Helsinki")));
    }
    @Test void normalizesRecentTenXDigitsMismatchAndIntraBarMixedPrices() {
        LocalDate date = LocalDate.of(2026, 12, 25);
        long now = Instant.parse("2026-12-25T10:55:00Z").toEpochMilli();
        java.math.BigDecimal ref = new java.math.BigDecimal("0.05036");

        Bar whole = new Bar();
        whole.Time = date.atTime(10, 50);
        whole.OpenPrice = 0.5034; whole.HighPrice = 0.5039; whole.LowPrice = 0.5033; whole.ClosePrice = 0.5037;
        var fixedWhole = Mt5HistorySource.normalize(List.of(whole), date, ZoneOffset.UTC, Long.MIN_VALUE, Long.MAX_VALUE, ref, now).get(0);
        assertEquals(0, fixedWhole.getOpen().compareTo(new java.math.BigDecimal("0.05034")));
        assertEquals(0, fixedWhole.getHigh().compareTo(new java.math.BigDecimal("0.05039")));
        assertEquals(0, fixedWhole.getLow().compareTo(new java.math.BigDecimal("0.05033")));
        assertEquals(0, fixedWhole.getClose().compareTo(new java.math.BigDecimal("0.05037")));

        // Mixed intra-bar (e.g., 2026-12-20 11:11 where open=0.0484, high=0.4835, close=0.4833)
        Bar mixed = new Bar();
        mixed.Time = date.atTime(10, 51);
        mixed.OpenPrice = 0.0484; mixed.HighPrice = 0.4835; mixed.LowPrice = 0.0484; mixed.ClosePrice = 0.4833;
        var fixedMixed = Mt5HistorySource.normalize(List.of(mixed), date, ZoneOffset.UTC, Long.MIN_VALUE, Long.MAX_VALUE, null, now).get(0);
        assertEquals(0, fixedMixed.getOpen().compareTo(new java.math.BigDecimal("0.0484")));
        assertEquals(0, fixedMixed.getHigh().compareTo(new java.math.BigDecimal("0.0484")));
        assertEquals(0, fixedMixed.getLow().compareTo(new java.math.BigDecimal("0.04833")));
        assertEquals(0, fixedMixed.getClose().compareTo(new java.math.BigDecimal("0.04833")));

        // Normal bar stays untouched
        Bar normal = new Bar();
        normal.Time = date.atTime(10, 52);
        normal.OpenPrice = 0.0503; normal.HighPrice = 0.0505; normal.LowPrice = 0.0502; normal.ClosePrice = 0.0504;
        var untouched = Mt5HistorySource.normalize(List.of(normal), date, ZoneOffset.UTC, Long.MIN_VALUE, Long.MAX_VALUE, ref, now).get(0);
        assertEquals(0, untouched.getClose().compareTo(new java.math.BigDecimal("0.0504")));

        // Old bar (>14 days) is not blindly scaled against today's live price
        LocalDate oldDate = LocalDate.of(2026, 1, 1);
        Bar oldBar = new Bar();
        oldBar.Time = oldDate.atTime(10, 0);
        oldBar.OpenPrice = 0.50; oldBar.HighPrice = 0.51; oldBar.LowPrice = 0.49; oldBar.ClosePrice = 0.505;
        var oldUntouched = Mt5HistorySource.normalize(List.of(oldBar), oldDate, ZoneOffset.UTC, Long.MIN_VALUE, Long.MAX_VALUE, ref, now).get(0);
        assertEquals(0, oldUntouched.getClose().compareTo(new java.math.BigDecimal("0.505")));
    }

    @Test void calendarUsesVenueDaysWeeksMonthsAndDst() {
        long time=Instant.parse("2026-01-04T23:00:00Z").toEpochMilli();
        assertEquals(Instant.parse("2026-01-03T22:00:00Z").toEpochMilli(),HistoryCalendar.bucket(time,"1week","Europe/Helsinki").start());
        assertEquals(Instant.parse("2025-12-31T22:00:00Z").toEpochMilli(),HistoryCalendar.bucket(time,"1mon","Europe/Helsinki").start());
        var spring=HistoryCalendar.bucket(Instant.parse("2026-03-29T12:00:00Z").toEpochMilli(),"1day","Europe/Helsinki");
        var fall=HistoryCalendar.bucket(Instant.parse("2026-10-25T12:00:00Z").toEpochMilli(),"1day","Europe/Helsinki");
        assertEquals(23*3600000L,spring.end()-spring.start()); assertEquals(25*3600000L,fall.end()-fall.start());
        assertThrows(IllegalArgumentException.class,()->{var r=route();r.setTimestampZone(null);r.validate();});
    }
}
