package org.trade.market.repair;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.apache.ibatis.builder.xml.XMLMapperBuilder;
import org.apache.ibatis.mapping.Environment;
import org.apache.ibatis.session.Configuration;
import org.apache.ibatis.session.SqlSessionFactoryBuilder;
import org.mybatis.spring.SqlSessionTemplate;
import org.mybatis.spring.transaction.SpringManagedTransactionFactory;
import org.springframework.jdbc.datasource.DriverManagerDataSource;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springblade.core.redis.cache.BladeRedis;
import org.springblade.core.redis.lock.RedisLockClient;
import org.springframework.data.redis.core.HashOperations;
import org.trade.market.entity.SymbolKlineEntity;
import org.trade.market.mapper.SymbolKlineMapper;
import org.trade.market.service.impl.KlineWriter;
import org.trade.market.vo.SaveKlineVO;
import org.trade.market.vo.SymbolNewTickerVO;
import java.math.BigDecimal;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/** 使用真实 MyBatis XML 和 H2 MySQL 模式验证写入、重算与事务，不能替代目标 MySQL 验收。 */
class KlineWriterTest {
    private JdbcTemplate jdbc;
    private SymbolKlineMapper mapper;
    private BladeRedis redis;
    private RedisLockClient locks;
    private HashOperations<String, Object, Object> hash;
    private DataSourceTransactionManager transactions;
    private KlineWriter writer;
    private org.trade.market.mapper.KlineRebuildMapper progress;

    @BeforeEach void setup() throws Exception {
        var dataSource = new DriverManagerDataSource("jdbc:h2:mem:" + UUID.randomUUID() + ";MODE=MySQL;DB_CLOSE_DELAY=-1", "sa", "");
        jdbc = new JdbcTemplate(dataSource);
        jdbc.execute("CREATE TABLE market_symbol_kline(id BIGINT AUTO_INCREMENT PRIMARY KEY, symbol VARCHAR(64), kline_type VARCHAR(32), kline_time BIGINT, `open` DECIMAL(24,8), high DECIMAL(24,8), low DECIMAL(24,8), `close` DECIMAL(24,8), first_tick_ms BIGINT,last_tick_ms BIGINT,local_derived TINYINT DEFAULT 0, UNIQUE(symbol,kline_type,kline_time))");
        jdbc.execute("CREATE TABLE market_kline_write_lock(symbol VARCHAR(64) PRIMARY KEY)");
        jdbc.execute("CREATE TABLE market_kline_rebuild_progress(symbol VARCHAR(64) PRIMARY KEY, backward_cursor BIGINT, forward_cursor BIGINT, next_recheck BIGINT)");
        jdbc.execute("ALTER TABLE market_symbol_kline ADD COLUMN history_source_identity VARCHAR(64)");
        jdbc.execute("ALTER TABLE market_symbol_kline ADD COLUMN history_covered_until BIGINT");
        jdbc.execute("CREATE TABLE market_kline_history_progress(symbol VARCHAR(64) PRIMARY KEY, source_identity VARCHAR(64), calendar_zone VARCHAR(64), start_time BIGINT, anchor BIGINT, backward_cursor BIGINT, forward_cursor BIGINT)");
        Configuration configuration = new Configuration(new Environment("test", new SpringManagedTransactionFactory(), dataSource));
        String resource = "org/trade/market/mapper/SymbolKlineMapper.xml";
        try (var input = getClass().getClassLoader().getResourceAsStream(resource)) {
            assertNotNull(input);
            new XMLMapperBuilder(input, configuration, resource, configuration.getSqlFragments()).parse();
        }
        String progressResource = "org/trade/market/mapper/KlineRebuildMapper.xml";
        try (var input = getClass().getClassLoader().getResourceAsStream(progressResource)) {
            new XMLMapperBuilder(input, configuration, progressResource, configuration.getSqlFragments()).parse();
        }
        var template = new SqlSessionTemplate(new SqlSessionFactoryBuilder().build(configuration));
        mapper = template.getMapper(SymbolKlineMapper.class);
        progress = template.getMapper(org.trade.market.mapper.KlineRebuildMapper.class);
        transactions = new DataSourceTransactionManager(dataSource);
        redis = mock(BladeRedis.class);
        hash = mock(HashOperations.class);
        when(redis.getHashOps()).thenReturn(hash);
        locks = mock(RedisLockClient.class);
        when(locks.tryLock(anyString(), any(), anyLong(), anyLong(), any())).thenReturn(true);
        writer = new KlineWriter(mapper, redis, transactions, locks);
    }

    @Test void outOfOrderBackfillUsesEarliestOpenAndLatestCloseAndIsIdempotent() {
        writer.write("EURUSD", List.of(bar(0, "10"), bar(120_000, "30")), false);
        writer.write("EURUSD", List.of(bar(60_000, "20")), true);
        writer.write("EURUSD", List.of(bar(60_000, "20")), true);
        SymbolKlineEntity five = mapper.latestBar("EURUSD", "5min");
        assertPrice("10", five.getOpen()); assertPrice("30", five.getClose());
        assertPrice("30", five.getHigh()); assertPrice("10", five.getLow());
        assertEquals(3, jdbc.queryForObject("SELECT COUNT(*) FROM market_symbol_kline WHERE kline_type='1min'", Integer.class));
    }

    @Test void correctedMinuteCanShrinkHighAndExpandLowBackToCorrectValues() {
        writer.write("EURUSD", List.of(bar(0, "10"), bar(60_000, "999"), bar(120_000, "30")), false);
        writer.write("EURUSD", List.of(bar(60_000, "20")), false);
        assertPrice("30", mapper.latestBar("EURUSD", "5min").getHigh());
        assertPrice("30", mapper.latestBar("EURUSD", "1day").getHigh());
    }

    @Test void archivalGapFillPreservesExistingAuthoritativeMinute() {
        writer.write("EURUSD", List.of(bar(0, "42")), false);
        writer.write("EURUSD", List.of(bar(0, "5")), true);
        assertPrice("42", mapper.latestBar("EURUSD", "1min").getClose());
    }

    @Test void historicalRepairPublishesLatestDayTicker() {
        writer.write("EURUSD", List.of(bar(86_400_000, "50")), false);
        writer.write("EURUSD", List.of(bar(0, "10")), true);
        var ticker = org.mockito.ArgumentCaptor.forClass(SymbolNewTickerVO.class);
        verify(hash, times(2)).put(anyString(), eq("EURUSD"), ticker.capture());
        assertEquals(86_400_000L, ticker.getValue().getTime());
        assertPrice("50", ticker.getValue().getClose());
    }

    @Test void failedAggregationRollsBackMinuteAndDoesNotInvalidateCache() {
        SymbolKlineMapper failing = spy(mapper);
        doThrow(new IllegalStateException("aggregate failed")).when(failing).aggregateBars(anyString(), anyString(), anyLong(), anyLong());
        KlineWriter subject = new KlineWriter(failing, redis, transactions, locks);
        assertThrows(IllegalStateException.class, () -> subject.write("EURUSD", List.of(bar(0, "10")), false));
        assertEquals(0, jdbc.queryForObject("SELECT COUNT(*) FROM market_symbol_kline", Integer.class));
        verify(redis, never()).del(anyString());
    }

    @Test void cacheFailurePropagatesAndReplayRepairsItWithoutDuplicatingBars() {
        when(redis.del(anyString())).thenThrow(new IllegalStateException("redis down")).thenReturn(true);
        assertThrows(IllegalStateException.class, () -> writer.write("EURUSD", List.of(bar(0, "10")), false));
        writer.write("EURUSD", List.of(bar(0, "10")), false);
        assertEquals(9, jdbc.queryForObject("SELECT COUNT(*) FROM market_symbol_kline", Integer.class));
    }

    @Test void unfinishedMinuteAndBusyWriterCannotWrite() throws Exception {
        long now = System.currentTimeMillis() / 60_000 * 60_000;
        assertThrows(IllegalArgumentException.class, () -> writer.write("EURUSD", List.of(bar(now, "10")), false));
        when(locks.tryLock(anyString(), any(), anyLong(), anyLong(), any())).thenReturn(false);
        assertThrows(IllegalStateException.class, () -> writer.write("EURUSD", List.of(bar(0, "10")), false));
        assertEquals(0, jdbc.queryForObject("SELECT COUNT(*) FROM market_symbol_kline", Integer.class));
    }

    @Test void forwardAndBackwardRebuildResumeFromIndependentPersistentCursors() {
        writer.write("EURUSD", List.of(bar(0, "10"), bar(60_000, "20"), bar(120_000, "30")), false);
        jdbc.update("DELETE FROM market_symbol_kline WHERE kline_type <> '1min'");
        progress.initialize("EURUSD", 60_000);
        var repair = new KlineRebuildRepair(progress, writer, true);
        repair.runDirection("EURUSD", false, 180_000);
        assertEquals(0L, progress.cursor("EURUSD", false));
        assertEquals(60_000L, progress.cursor("EURUSD", true));
        new KlineRebuildRepair(progress, writer, true).runDirection("EURUSD", true, 180_000);
        assertEquals(180_000L, progress.cursor("EURUSD", true));
        assertPrice("30", mapper.latestBar("EURUSD", "5min").getClose());
        progress.initialize("EURUSD", 999_000);
        assertEquals(180_000L, progress.cursor("EURUSD", true));
    }

    @Test void failedRebuildDoesNotAdvanceEitherDirection() {
        writer.write("EURUSD", List.of(bar(0, "10"), bar(120_000, "30")), false);
        progress.initialize("EURUSD", 60_000);
        KlineWriter failed = mock(KlineWriter.class);
        doThrow(new IllegalStateException("failed")).when(failed).write(anyString(), anyList(), eq(true));
        var repair = new KlineRebuildRepair(progress, failed, true);
        repair.runDirection("EURUSD", true, 180_000);
        repair.runDirection("EURUSD", false, 180_000);
        assertEquals(60_000L, progress.cursor("EURUSD", true));
        assertEquals(60_000L, progress.cursor("EURUSD", false));
    }

    @Test void legacyOpenOutsideRangeIsRepairedBeforeCursorAdvances() {
        jdbc.update("INSERT INTO market_symbol_kline(symbol,kline_type,kline_time,`open`,high,low,`close`) VALUES('EURUSD','1min',0,100,12,10,11)");
        progress.initialize("EURUSD", 60_000);
        new KlineRebuildRepair(progress, writer, true).runDirection("EURUSD", false, 180_000);
        assertEquals(0L, progress.cursor("EURUSD", false));
        assertPrice("100", mapper.latestBar("EURUSD", "1min").getHigh());
        assertPrice("100", mapper.latestBar("EURUSD", "5min").getHigh());
    }

    @Test void archiveCanReplaceAnInvalidExistingMinuteWithActualPrices() {
        jdbc.update("INSERT INTO market_symbol_kline(symbol,kline_type,kline_time,`open`,high,low,`close`) VALUES('EURUSD','1min',0,100,12,10,11)");
        writer.write("EURUSD", List.of(bar(0, "10")), true);
        assertPrice("10", mapper.latestBar("EURUSD", "1min").getOpen());
    }

    private org.trade.market.mapper.KlineHistoryMapper history;
    private org.trade.market.history.Mt5HistoryProperties.Route historyRoute() throws Exception {
        var ds = jdbc.getDataSource();
        Configuration configuration = new Configuration(new Environment("history", new SpringManagedTransactionFactory(), ds));
        String resource = "org/trade/market/mapper/KlineHistoryMapper.xml";
        try (var input = getClass().getClassLoader().getResourceAsStream(resource)) {
            new XMLMapperBuilder(input, configuration, resource, configuration.getSqlFragments()).parse();
        }
        history = new SqlSessionTemplate(new SqlSessionFactoryBuilder().build(configuration)).getMapper(org.trade.market.mapper.KlineHistoryMapper.class);
        var props = new org.trade.market.history.Mt5HistoryProperties();
        var route = new org.trade.market.history.Mt5HistoryProperties.Route();
        route.setSymbol("EURUSD");route.setQuoteSourceCode("test");route.setSourceSymbol("EURUSD");
        route.setTimestampZone("UTC");route.setCalendarZone("UTC");route.setFrom("1970-01-01T00:00:00Z");
        props.setRoutes(List.of(route));writer.configureHistory(props, history);
        history.initialize("EURUSD", "source", 0, 180000, "UTC");
        return route;
    }

    @Test void externalWindowsPreserveParentUntilCoveredThenRecomputeOrderedOhlc() throws Exception {
        var route=historyRoute();
        jdbc.update("INSERT INTO market_symbol_kline(symbol,kline_type,kline_time,`open`,high,low,`close`) VALUES('EURUSD','1min',180000,999,999,999,999)");
        jdbc.update("INSERT INTO market_symbol_kline(symbol,kline_type,kline_time,`open`,high,low,`close`) VALUES('EURUSD','5min',0,90,200,80,150)");
        writer.writeHistory(route,new org.trade.market.history.Mt5HistorySource.Result(120000,180000,"source",List.of(bar(120000,"100"))),false);
        assertPrice("200",mapper.latestBar("EURUSD","5min").getHigh());
        assertEquals(120000,history.progress("EURUSD").getBackwardCursor());
        writer.writeHistory(route,new org.trade.market.history.Mt5HistorySource.Result(0,120000,"source",List.of(bar(0,"90"),bar(60000,"200"))),false);
        writer.writeHistory(route,new org.trade.market.history.Mt5HistorySource.Result(180000,300000,"source",List.of(bar(240000,"150"))),true);
        var result=mapper.latestBar("EURUSD","5min");
        assertPrice("90",result.getOpen());assertPrice("200",result.getHigh());assertPrice("150",result.getClose());
        assertEquals(300000,history.progress("EURUSD").getForwardCursor());
        assertEquals(180000,history.progress("EURUSD").getAnchor());
        // A temporary missing subscription must not let the local writer take ownership again.
        writer.configureHistory(new org.trade.market.history.Mt5HistoryProperties(),history);
        writer.write("EURUSD",List.of(bar(240000,"999")),false);
        assertPrice("150",mapper.latestBar("EURUSD","1min").getClose());
        assertPrice("150",mapper.latestBar("EURUSD","5min").getClose());
    }

    @Test void externalAggregateFailureRollsBackBothMinuteAndCursorAndReplayIsSafe() throws Exception {
        var route=historyRoute();
        writer.writeHistory(route,new org.trade.market.history.Mt5HistorySource.Result(0,180000,"source",List.of()),false);
        var result=new org.trade.market.history.Mt5HistorySource.Result(180000,300000,"source",List.of(bar(240000,"15")));
        var failing=spy(mapper);
        doThrow(new IllegalStateException("db failure")).when(failing).aggregateHistoryBars(anyString(),anyString(),anyString(),anyLong(),anyLong());
        var subject=new KlineWriter(failing,redis,transactions,locks);
        subject.configureHistory(new org.trade.market.history.Mt5HistoryProperties(),history);
        assertThrows(IllegalStateException.class,()->subject.writeHistory(route,result,true));
        assertEquals(180000,history.progress("EURUSD").getForwardCursor());
        assertEquals(0,jdbc.queryForObject("SELECT COUNT(*) FROM market_symbol_kline",Integer.class));
        writer.writeHistory(route,result,true);
        assertEquals(300000,history.progress("EURUSD").getForwardCursor());
        assertThrows(IllegalStateException.class,()->writer.writeHistory(route,result,true));
        history.initialize("EURUSD","other",0,999000,"UTC");
        assertEquals(180000,history.progress("EURUSD").getAnchor());
        assertEquals("source",history.progress("EURUSD").getSourceIdentity());
    }

    @Test void externalCacheFailureKeepsCommittedProgressAndIdleRefreshRetries() throws Exception {
        var route=historyRoute();
        when(redis.del(anyString())).thenThrow(new IllegalStateException("redis unavailable")).thenReturn(true);
        writer.writeHistory(route,new org.trade.market.history.Mt5HistorySource.Result(120000,180000,"source",List.of(bar(120000,"10"))),false);
        assertEquals(120000,history.progress("EURUSD").getBackwardCursor());
        writer.refreshHistoryCaches("EURUSD");
        assertPrice("10",mapper.latestBar("EURUSD","1min").getClose());
    }

    @Test void weeksAndMonthsUseRepairedDailyBarsAndNeverAggregateM1Directly() throws Exception {
        var route=historyRoute();
        long day=86400000L, weekStart=3*day, weekEnd=10*day;
        jdbc.update("UPDATE market_kline_history_progress SET backward_cursor=0,forward_cursor=? WHERE symbol='EURUSD'",weekEnd-60000);
        seedHistoryMinute(weekStart,"10");
        seedHistoryMinute(weekStart+day,"20");
        // A same-source daily bar with an incomplete coverage marker is still not eligible.
        jdbc.update("INSERT INTO market_symbol_kline(symbol,kline_type,kline_time,`open`,high,low,`close`,history_source_identity,history_covered_until) VALUES('EURUSD','1day',?,999,999,999,999,'source',?)",weekStart,weekStart+60000);
        var observed=spy(mapper);var subject=new KlineWriter(observed,redis,transactions,locks);
        subject.configureHistory(new org.trade.market.history.Mt5HistoryProperties(),history);
        subject.writeHistory(route,new org.trade.market.history.Mt5HistorySource.Result(weekEnd-60000,weekEnd,"source",List.of(bar(weekEnd-60000,"30"))),true);
        var week=mapper.latestBar("EURUSD","1week");
        assertPrice("10",week.getOpen());assertPrice("30",week.getHigh());assertPrice("10",week.getLow());assertPrice("30",week.getClose());
        verify(observed).aggregateHistoryBars("EURUSD","1day","source",weekStart,weekEnd);
        verify(observed,never()).aggregateHistoryBars("EURUSD","1min","source",weekStart,weekEnd);
        assertTrue(mapper.historyDayReady("EURUSD","source",weekStart,weekStart+day));
        // Only two additional nonempty days exist in this confirmed sparse month.
        long monthEnd=31*day;
        jdbc.update("UPDATE market_kline_history_progress SET forward_cursor=? WHERE symbol='EURUSD'",monthEnd-60000);
        seedHistoryMinute(0,"5");
        subject.writeHistory(route,new org.trade.market.history.Mt5HistorySource.Result(monthEnd-60000,monthEnd,"source",List.of(bar(monthEnd-60000,"40"))),true);
        var month=mapper.latestBar("EURUSD","1mon");
        assertPrice("5",month.getOpen());assertPrice("40",month.getHigh());assertPrice("40",month.getClose());
        verify(observed).aggregateHistoryBars("EURUSD","1day","source",0,monthEnd);
        verify(observed,never()).aggregateHistoryBars("EURUSD","1min","source",0,monthEnd);
    }

    @Test void failedDailyDependencyPreservesWeekAndRollsBackNewMinuteAndProgress() throws Exception {
        var route=historyRoute();long day=86400000L, weekStart=3*day, weekEnd=10*day;
        jdbc.update("UPDATE market_kline_history_progress SET backward_cursor=0,forward_cursor=? WHERE symbol='EURUSD'",weekEnd-60000);
        seedHistoryMinute(weekStart,"10");
        jdbc.update("INSERT INTO market_symbol_kline(symbol,kline_type,kline_time,`open`,high,low,`close`) VALUES('EURUSD','1week',?,90,200,80,150)",weekStart);
        var failing=spy(mapper);
        doThrow(new IllegalStateException("D1 failed")).when(failing).aggregateHistoryBars("EURUSD","1min","source",weekStart,weekStart+day);
        var subject=new KlineWriter(failing,redis,transactions,locks);
        subject.configureHistory(new org.trade.market.history.Mt5HistoryProperties(),history);
        var window=new org.trade.market.history.Mt5HistorySource.Result(weekEnd-60000,weekEnd,"source",List.of(bar(weekEnd-60000,"30")));
        assertThrows(IllegalStateException.class,()->subject.writeHistory(route,window,true));
        assertEquals(weekEnd-60000,history.progress("EURUSD").getForwardCursor());
        assertEquals(0,jdbc.queryForObject("SELECT COUNT(*) FROM market_symbol_kline WHERE kline_type='1min' AND kline_time=?",Integer.class,weekEnd-60000));
        assertPrice("200",mapper.latestBar("EURUSD","1week").getHigh());
        writer.writeHistory(route,window,true);
        assertPrice("30",mapper.latestBar("EURUSD","1week").getClose());
    }

    @Test void pausedHistoryStillAggregatesUncoveredLiveMinutesWithoutChangingConfirmedHistory() throws Exception {
        var route = historyRoute();
        writer.writeHistory(route, new org.trade.market.history.Mt5HistorySource.Result(0,180000,"source",
            List.of(bar(0,"10"),bar(60000,"20"),bar(120000,"30"))), false);
        writer.configureHistory(new org.trade.market.history.Mt5HistoryProperties(), history);
        // Source confirmed this interval without the old local tick; it cannot pollute provisional parents.
        jdbc.update("INSERT INTO market_symbol_kline(symbol,kline_type,kline_time,`open`,high,low,`close`) VALUES('EURUSD','1min',90000,999,999,999,999)");
        writer.write("EURUSD",List.of(bar(120000,"888"),bar(180000,"40")),false);
        assertPrice("30",jdbc.queryForObject(
            "SELECT `close` FROM market_symbol_kline WHERE symbol='EURUSD' AND kline_type='1min' AND kline_time=120000",BigDecimal.class));
        assertPrice("40",mapper.latestBar("EURUSD","5min").getHigh());
        assertPrice("10",mapper.latestBar("EURUSD","5min").getOpen());
        assertPrice("40",mapper.latestBar("EURUSD","1day").getClose());
        assertPrice("40",mapper.latestBar("EURUSD","1week").getClose());
        assertNull(jdbc.queryForObject("SELECT history_source_identity FROM market_symbol_kline WHERE symbol='EURUSD' AND kline_type='1day'",String.class));
        assertEquals(180000,history.progress("EURUSD").getForwardCursor());
        // Once source catches up it can replace provisional parents and confirm them again.
        writer.writeHistory(route,new org.trade.market.history.Mt5HistorySource.Result(180000,300000,"source",List.of(bar(180000,"35"))),true);
        assertPrice("35",mapper.latestBar("EURUSD","5min").getClose());
        assertEquals("source",jdbc.queryForObject("SELECT history_source_identity FROM market_symbol_kline WHERE symbol='EURUSD' AND kline_type='5min'",String.class));
    }

    @Test void defaultWeekAndMonthKeepLegacyEightHourBoundaryAndUseMinuteEdges() {
        long first=java.time.Instant.parse("2026-11-28T15:59:00Z").toEpochMilli();
        long next=java.time.Instant.parse("2026-11-28T16:00:00Z").toEpochMilli();
        writer.write("EURUSD",List.of(bar(first,"10"),bar(next,"20")),false);
        assertEquals(next,mapper.latestBar("EURUSD","1week").getKlineTime());
        assertPrice("20",mapper.latestBar("EURUSD","1week").getOpen());
        long december=java.time.Instant.parse("2026-11-30T16:00:00Z").toEpochMilli();
        writer.write("EURUSD",List.of(bar(december,"30")),false);
        assertEquals(december,mapper.latestBar("EURUSD","1mon").getKlineTime());
        assertPrice("30",mapper.latestBar("EURUSD","1mon").getOpen());
        assertEquals(java.time.Instant.parse("2026-12-31T16:00:00Z").toEpochMilli(),
            org.trade.market.utils.KlineUtil.nextKlineTypeTime(december,"1mon"));
    }

    @Test void sparseArchivePreservesLegacyParentAndExtendsItsOwnProvisionalBars() {
        jdbc.update("INSERT INTO market_symbol_kline(symbol,kline_type,kline_time,`open`,high,low,`close`) VALUES('EURUSD','1day',0,80,180,70,120)");
        writer.write("EURUSD",List.of(bar(0,"100")),true);
        writer.write("EURUSD",List.of(bar(60000,"110")),true);
        var day = mapper.latestBar("EURUSD","1day");
        assertPrice("80",day.getOpen()); assertPrice("180",day.getHigh());
        assertPrice("70",day.getLow()); assertPrice("120",day.getClose());
        assertPrice("110",mapper.latestBar("EURUSD","5min").getClose());
    }

    @Test void allFiveDistinctMinutesCanRepairALegacyFiveMinuteBar() {
        jdbc.update("INSERT INTO market_symbol_kline(symbol,kline_type,kline_time,`open`,high,low,`close`) VALUES('EURUSD','5min',0,80,180,70,120)");
        writer.write("EURUSD",List.of(bar(0,"10"),bar(60000,"20"),bar(120000,"30"),bar(180000,"40")),true);
        assertPrice("180",mapper.latestBar("EURUSD","5min").getHigh());
        writer.write("EURUSD",List.of(bar(240000,"50")),true);
        assertPrice("10",mapper.latestBar("EURUSD","5min").getOpen());
        assertPrice("50",mapper.latestBar("EURUSD","5min").getHigh());
    }

    @Test void lateAndRetriedTickFragmentsRespectOriginalFirstAndLastTimes() {
        var original = org.trade.market.util.MinuteBars.aggregate(60000, List.of("60200|100","60500|106","60300|110","60400|98"));
        var middle = org.trade.market.util.MinuteBars.aggregate(60000, List.of("60350|101"));
        writer.mergeTicks("EURUSD", original);
        writer.mergeTicks("EURUSD", middle);
        var row = mapper.latestBar("EURUSD","1min");
        assertPrice("100",row.getOpen()); assertPrice("110",row.getHigh());
        assertPrice("98",row.getLow()); assertPrice("106",row.getClose());
        writer.mergeTicks("EURUSD",org.trade.market.util.MinuteBars.aggregate(60000,List.of("60700|108","60100|97")));
        writer.mergeTicks("EURUSD",original);
        row = mapper.latestBar("EURUSD","1min");
        assertPrice("97",row.getOpen()); assertPrice("110",row.getHigh());
        assertPrice("97",row.getLow()); assertPrice("108",row.getClose());
        assertPrice("108",mapper.latestBar("EURUSD","5min").getClose());
    }

    @Test void archiveWrittenFirstStillAcceptsAnEarlierOpenAndLaterClose() {
        var archived = org.trade.market.util.MinuteBars.aggregate(60000,List.of("60200|105","60500|106"));
        writer.write("EURUSD",List.of(archived),true);
        writer.mergeTicks("EURUSD",org.trade.market.util.MinuteBars.aggregate(60000,List.of("60100|102","60700|108")));
        var row = mapper.latestBar("EURUSD","1min");
        assertPrice("102",row.getOpen()); assertPrice("108",row.getClose());
    }

    @Test void historyPagesExcludeLocallyRetainedMinutesInsideConfirmedGaps() throws Exception {
        externalWindowsPreserveParentUntilCoveredThenRecomputeOrderedOhlc();
        var query = new org.trade.market.vo.SymbolKlineSearchVO();
        query.setSymbol("EURUSD"); query.setKlineType("1min"); query.setSize(10);
        assertEquals(List.of("240000","120000","60000","0"),
            mapper.symbolKlineHistory(query).stream().map(s -> s.split(",")[0]).toList());
        writer.write("EURUSD",List.of(bar(300000,"210")),false);
        query.setBrokerConfirmed(true);
        assertEquals(List.of("240000","120000","60000","0"),
            mapper.symbolKlineHistory(query).stream().map(row -> row.split(",")[0]).toList());
        assertEquals(1,jdbc.queryForObject("SELECT COUNT(*) FROM market_symbol_kline WHERE kline_type='1min' AND kline_time=180000",Integer.class));
    }

    @Test void archiveRecheckDoesNotUpsertAnAlreadyValidMinute() {
        writer.write("EURUSD",List.of(bar(0,"11")),false);
        SymbolKlineMapper observed = spy(mapper);
        var subject = new KlineWriter(observed, redis, transactions, locks);
        subject.write("EURUSD",List.of(bar(0,"100")),true);
        verify(observed, never()).repairInvalidMinute(anyString(), any());
        verify(observed, never()).upsertBar(anyString(), eq("1min"), any(), anyBoolean());
        assertPrice("11",mapper.latestBar("EURUSD","5min").getClose());
    }

    @Test void deadlockReplaysWholeTransactionAndPublishesOnlyAfterCommit() {
        SymbolKlineMapper observed = spy(mapper);
        var deadlock = new org.springframework.dao.CannotAcquireLockException("deadlock",
            new java.sql.SQLException("transaction rolled back", "40001", 1213));
        doThrow(deadlock).doCallRealMethod().when(observed).aggregateBars(anyString(), anyString(), anyLong(), anyLong());
        var subject = new KlineWriter(observed, redis, transactions, locks);
        subject.write("EURUSD",List.of(bar(0,"15")),true);
        verify(observed, times(2)).lockSymbol("EURUSD");
        verify(observed, times(2)).upsertBar(eq("EURUSD"), eq("1min"), any(), eq(true));
        verify(hash, times(1)).put(anyString(), eq("EURUSD"), any());
        assertPrice("15",mapper.latestBar("EURUSD","5min").getClose());
    }

    private void seedHistoryMinute(long time,String price) {
        jdbc.update("INSERT INTO market_symbol_kline(symbol,kline_type,kline_time,`open`,high,low,`close`,history_source_identity) VALUES('EURUSD','1min',?,?,?,?,?,'source')",
            time,new BigDecimal(price),new BigDecimal(price),new BigDecimal(price),new BigDecimal(price));
    }

    private static SaveKlineVO bar(long time, String price) {
        BigDecimal value = new BigDecimal(price);
        return new SaveKlineVO(time, value, value, value, value);
    }

    private static void assertPrice(String expected, BigDecimal actual) {
        assertEquals(0, new BigDecimal(expected).compareTo(actual));
    }
}
