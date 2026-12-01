package org.trade.market.service.impl;

import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import java.sql.SQLException;
import java.util.concurrent.ThreadLocalRandom;
import org.springblade.core.redis.cache.BladeRedis;
import org.springblade.common.constant.RedisKey;
import org.trade.market.conf.RedisConfig;
import org.trade.market.entity.SymbolKlineEntity;
import org.trade.market.enums.KlineTypeEnum;
import org.trade.market.mapper.SymbolKlineMapper;
import org.trade.market.util.MinuteBars;
import org.trade.market.utils.KlineUtil;
import org.trade.market.vo.SaveKlineVO;
import java.util.*;
import java.util.concurrent.TimeUnit;
import org.springblade.core.redis.lock.RedisLockClient;
import org.springblade.core.redis.lock.LockType;
import org.trade.market.vo.SymbolNewTickerVO;
import org.trade.market.history.*;
import org.trade.market.mapper.KlineHistoryMapper;
import org.springframework.beans.factory.annotation.Autowired;

/** 实时和补缺共用的写入口：同品种行锁、整批事务、从有序子柱重算。 */
@lombok.extern.slf4j.Slf4j
@Service
public class KlineWriter {
    private final SymbolKlineMapper mapper;
    private final BladeRedis redis;
    private final TransactionTemplate transaction;
    private final RedisLockClient locks;

    public KlineWriter(SymbolKlineMapper mapper, BladeRedis redis, PlatformTransactionManager manager, RedisLockClient locks) {
        this.locks = locks;
        this.mapper = mapper;
        this.redis = redis;
        this.transaction = new TransactionTemplate(manager);
        // 同品种由数据库锁行串行化。其他品种无需持有本事务扫描时的间隙锁。
        this.transaction.setIsolationLevel(TransactionDefinition.ISOLATION_READ_COMMITTED);
    }

    private Mt5HistoryProperties historyProperties;
    private KlineHistoryMapper historyMapper;

    @Autowired
    public void configureHistory(Mt5HistoryProperties properties, KlineHistoryMapper mapper) {
        this.historyProperties = properties;
        this.historyMapper = mapper;
    }

    public String calendarZone(String symbol, String type) {
        var progress = historyMapper == null ? null : historyMapper.progress(symbol);
        if (progress != null) return progress.getCalendarZone();
        return "1week".equals(type) || "1mon".equals(type) ? "+08:00" : "UTC";
    }

    public long bucketStart(String symbol, long time, String type) {
        return HistoryCalendar.bucket(time, type, calendarZone(symbol, type)).start();
    }

    /**
     * 写入已收盘 M1 并重建受影响周期；归档补缺保留已有合法 M1。
     * @param symbol 平台品种
     * @param bars 时间为 UTC 毫秒的分钟柱，最多 500 根
     * @param onlyMissing true 时补缺失或非法分钟，仍重算其派生周期
     */
    public void write(String symbol, List<SaveKlineVO> bars, boolean onlyMissing) {
        if (symbol == null || symbol.isBlank() || bars.size() > 500) throw new IllegalArgumentException("INVALID_KLINE_BATCH");
        long closedEnd = System.currentTimeMillis() / 60_000 * 60_000;
        for (SaveKlineVO bar : bars) {
            MinuteBars.validate(bar);
            if (bar.getTimestamp() >= closedEnd) throw new IllegalArgumentException("MINUTE_NOT_CLOSED");
        }
        withLock(symbol, () -> persist(symbol, bars, onlyMissing, false));
    }

    public void mergeTicks(String symbol, SaveKlineVO ticks) {
        MinuteBars.validate(ticks);
        if (ticks.getTimestamp() >= System.currentTimeMillis() / 60_000 * 60_000)
            throw new IllegalArgumentException("MINUTE_NOT_CLOSED");
        withLock(symbol, () -> persist(symbol, List.of(ticks), false, true));
    }

    private void persist(String symbol, List<SaveKlineVO> bars, boolean onlyMissing, boolean mergeTicks) {
        writeTransaction(() -> {
            mapper.ensureWriteLock(symbol);
            mapper.lockSymbol(symbol);
            var coverage = historyMapper == null ? null : historyMapper.progress(symbol);
            Set<Long> validMinutes = onlyMissing && !bars.isEmpty()
                ? new HashSet<>(mapper.validMinuteTimes(symbol, bars.stream().map(SaveKlineVO::getTimestamp).toList()))
                : Collections.emptySet();
            List<SaveKlineVO> changed = new ArrayList<>();
            for (SaveKlineVO bar : bars) {
                // Historical source owns confirmed minutes; late local ticks cannot replace them.
                if (coverage != null && bar.getTimestamp() >= coverage.getBackwardCursor()
                        && bar.getTimestamp() < coverage.getForwardCursor()) continue;
                if (mergeTicks) {
                    mapper.mergeTicks(symbol, bar);
                } else if (!onlyMissing) {
                    mapper.upsertBar(symbol, KlineTypeEnum.MIN1.getCode(), bar, false);
                } else if (validMinutes.add(bar.getTimestamp()) && mapper.repairInvalidMinute(symbol, bar) == 0) {
                    // 合法分钟只参与父柱重算，避免对同一主键页反复执行空更新。
                    mapper.upsertBar(symbol, KlineTypeEnum.MIN1.getCode(), bar, true);
                }
                changed.add(bar);
            }
            for (KlineTypeEnum period : KlineTypeEnum.values()) {
                if (period == KlineTypeEnum.MIN1) continue;
                Set<HistoryCalendar.Bucket> buckets = new LinkedHashSet<>();
                for (SaveKlineVO bar : changed) {
                    long start = KlineUtil.convertKlineTypeTime(bar.getTimestamp(), period.getCode());
                    buckets.add(coverage == null
                        ? new HistoryCalendar.Bucket(start, KlineUtil.nextKlineTypeTime(start, period.getCode()))
                        : HistoryCalendar.bucket(bar.getTimestamp(), period.getCode(), coverage.getCalendarZone()));
                }
                boolean dailySource = coverage != null && (period == KlineTypeEnum.WEEK1 || period == KlineTypeEnum.MON1);
                String child = dailySource ? "1day" : "1min";
                for (var bucket : buckets) {
                    long start = bucket.start();
                    // 完全确认的历史桶不可被本地重算覆盖；未覆盖的实时区间继续更新。
                    if (coverage != null && start >= coverage.getBackwardCursor()
                            && bucket.end() <= coverage.getForwardCursor()) continue;
                    SymbolKlineEntity aggregate = coverage == null
                        ? mapper.aggregateBars(symbol, child, start, bucket.end())
                        : mapper.aggregateLiveBars(symbol, child, start, bucket.end(), coverage,
                            HistoryCalendar.bucket(coverage.getForwardCursor(), "1day", coverage.getCalendarZone()).start());
                    if (aggregate != null && aggregate.getOpen() != null) {
                        boolean complete = coverage == null && aggregate.getValidMinutes() != null
                            && aggregate.getValidMinutes() == (bucket.end() - start) / 60_000;
                        mapper.upsertLocalParent(symbol, period.getCode(), new SaveKlineVO(start, aggregate.getOpen(),
                            aggregate.getHigh(), aggregate.getLow(), aggregate.getClose()), !onlyMissing && bucket.end() >= System.currentTimeMillis() / 60_000 * 60_000, complete);
                        if (coverage != null) mapper.clearHistoryParent(symbol, period.getCode(), start);
                    }
                }
            }
        });
        invalidate(symbol);
    }

    /** A successful empty response also advances the window; failures roll back M1, parents and cursors. */
    public void writeHistory(Mt5HistoryProperties.Route route, Mt5HistorySource.Result result, boolean forward) {
        route.validate();
        long closedEnd = System.currentTimeMillis() / 60_000 * 60_000;
        if (historyMapper == null || result.from() < route.start() || result.from() % 60_000 != 0
                || result.to() % 60_000 != 0 || result.to() <= result.from()
                || result.to() - result.from() > 500 * 60_000L || result.to() > closedEnd || result.bars().size() > 500)
            throw new IllegalArgumentException("INVALID_HISTORY_WINDOW");
        Set<Long> seen = new HashSet<>();
        for (var bar : result.bars()) {
            MinuteBars.validate(bar);
            if (bar.getTimestamp() < result.from() || bar.getTimestamp() >= result.to() || !seen.add(bar.getTimestamp()))
                throw new IllegalArgumentException("INVALID_HISTORY_MINUTE");
        }
        withLock(route.getSymbol(), () -> {
            writeTransaction(() -> {
                mapper.ensureWriteLock(route.getSymbol());
                mapper.lockSymbol(route.getSymbol());
                long expected = forward ? result.from() : result.to();
                long next = forward ? result.to() : result.from();
                if (historyMapper.advance(route.getSymbol(), result.sourceIdentity(), forward, expected, next) != 1)
                    throw new IllegalStateException("HISTORY_PROGRESS_CAS_FAILED");
                for (var bar : result.bars()) {
                    mapper.upsertBar(route.getSymbol(), "1min", bar, false);
                    if (mapper.markHistoryMinute(route.getSymbol(), bar.getTimestamp(), result.sourceIdentity()) != 1)
                        throw new IllegalStateException("HISTORY_MINUTE_MARK_FAILED");
                }
                HistoryProgress coverage = historyMapper.progress(route.getSymbol());
                if (!route.getCalendarZone().equals(coverage.getCalendarZone()))
                    throw new IllegalStateException("HISTORY_CALENDAR_CHANGED");
                rebuildCovered(route, result.from(), result.to(), coverage, closedEnd);
            });
            try { invalidate(route.getSymbol()); }
            catch (RuntimeException cacheFailure) {
                log.warn("MT5历史批次已提交，缓存等待下轮重试 symbol={}", route.getSymbol());
            }
        });
    }

    private void rebuildCovered(Mt5HistoryProperties.Route route, long from, long to,
                                HistoryProgress coverage, long closedEnd) {
        for (KlineTypeEnum period : KlineTypeEnum.values()) {
            if (period == KlineTypeEnum.MIN1) continue;
            Set<HistoryCalendar.Bucket> buckets = new LinkedHashSet<>();
            for (long time = from; time < to; time += 60_000)
                buckets.add(HistoryCalendar.bucket(time, period.getCode(), route.getCalendarZone()));
            for (var bucket : buckets) {
                long requiredEnd = Math.min(bucket.end(), closedEnd);
                if (bucket.start() < coverage.getBackwardCursor() || requiredEnd > coverage.getForwardCursor()) continue;
                boolean dailySource = period == KlineTypeEnum.WEEK1 || period == KlineTypeEnum.MON1;
                if (dailySource) {
                    // Every nonempty day must be rebuilt from confirmed M1 before a week/month can use it.
                    for (long dayStart = bucket.start(); dayStart < requiredEnd;) {
                        var day = HistoryCalendar.bucket(dayStart, "1day", route.getCalendarZone());
                        long dayEnd = Math.min(day.end(), requiredEnd);
                        if (!mapper.historyDayReady(route.getSymbol(), coverage.getSourceIdentity(), dayStart, dayEnd)) {
                            saveHistoryAggregate(route, "1day", "1min", coverage.getSourceIdentity(), dayStart, dayEnd);
                            if (!mapper.historyDayReady(route.getSymbol(), coverage.getSourceIdentity(), dayStart, dayEnd))
                                throw new IllegalStateException("HISTORY_D1_NOT_READY");
                        }
                        dayStart = day.end();
                    }
                }
                saveHistoryAggregate(route, period.getCode(), dailySource ? "1day" : "1min",
                    coverage.getSourceIdentity(), bucket.start(), requiredEnd);
            }
        }
    }

    private void saveHistoryAggregate(Mt5HistoryProperties.Route route, String type, String sourceType,
                                      String identity, long from, long to) {
        var aggregate = mapper.aggregateHistoryBars(route.getSymbol(), sourceType, identity, from, to);
        if (aggregate == null || aggregate.getOpen() == null) {
            // 仅在整个周期都已确认后移除该位置的旧派生柱。
            if (HistoryCalendar.bucket(from, type, route.getCalendarZone()).end() <= to)
                mapper.removeEmptyParent(route.getSymbol(), type, from);
            return;
        }
        mapper.upsertBar(route.getSymbol(), type, new SaveKlineVO(from, aggregate.getOpen(),
            aggregate.getHigh(), aggregate.getLow(), aggregate.getClose()), false);
        if (mapper.markHistoryParent(route.getSymbol(), type, from, identity, to) != 1)
            throw new IllegalStateException("HISTORY_PARENT_MARK_FAILED");
    }

    /** Also retried on an idle round after a post-commit cache failure. */
    public void refreshHistoryCaches(String symbol) { withLock(symbol, () -> invalidate(symbol)); }

    private void writeTransaction(Runnable work) {
        boolean nested = TransactionSynchronizationManager.isActualTransactionActive();
        for (int attempt = 1; ; attempt++) {
            try {
                transaction.executeWithoutResult(status -> work.run());
                return;
            } catch (RuntimeException failure) {
                // 1213 表示 InnoDB 已回滚整个事务；提交结果不明确时绝不重放。
                if (nested || attempt >= 3 || !isMysqlDeadlock(failure)) throw failure;
                log.warn("K线写入事务发生死锁，整批重试 attempt={}", attempt + 1);
                try {
                    Thread.sleep(ThreadLocalRandom.current().nextLong(10, 40) * attempt);
                } catch (InterruptedException interrupted) {
                    Thread.currentThread().interrupt();
                    throw new IllegalStateException("KLINE_WRITE_INTERRUPTED", interrupted);
                }
            }
        }
    }

    private static boolean isMysqlDeadlock(Throwable failure) {
        for (Throwable cause = failure; cause != null; cause = cause.getCause()) {
            if (cause instanceof SQLException sql && sql.getErrorCode() == 1213
                    && "40001".equals(sql.getSQLState())) return true;
        }
        return false;
    }

    private void withLock(String symbol, Runnable action) {
        String key = "market:kline:write:" + symbol;
        boolean acquired = false;
        try {
            acquired = locks.tryLock(key, LockType.REENTRANT, 5, -1, TimeUnit.SECONDS);
            if (!acquired) throw new IllegalStateException("KLINE_WRITE_BUSY");
            action.run();
        } catch (InterruptedException interrupted) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("KLINE_WRITE_INTERRUPTED", interrupted);
        } finally {
            if (acquired) locks.unLock(key, LockType.REENTRANT);
        }
    }

    private void invalidate(String symbol) {
        for (KlineTypeEnum period : KlineTypeEnum.values()) redis.del(RedisConfig.KLINE + ":" + symbol + ":" + period.getCode());
        SymbolKlineEntity day = mapper.latestBar(symbol, KlineTypeEnum.DAY1.getCode());
        if (day != null) {
            SymbolNewTickerVO ticker = new SymbolNewTickerVO();
            ticker.setSymbol(symbol); ticker.setTime(day.getKlineTime()); ticker.setOpen(day.getOpen());
            ticker.setHigh(day.getHigh()); ticker.setLow(day.getLow()); ticker.setClose(day.getClose());
            redis.getHashOps().put(RedisKey.MARKET_NEW_TICKER, symbol, ticker);
        }
    }
}
