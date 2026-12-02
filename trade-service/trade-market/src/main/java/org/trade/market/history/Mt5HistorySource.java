package org.trade.market.history;

import org.trade.market.utils.BrokerZone;

import com.alibaba.fastjson.JSON;
import org.springframework.stereotype.Component;
import org.trade.market.conf.StaticCacheInfo;
import org.trade.market.enums.QuoteSourceType;
import org.trade.market.enums.UsableStatus;
import org.trade.market.mt5.mt5.Bar;
import org.trade.market.mt5.mt5.HistoryDayReader;
import org.trade.market.util.MinuteBars;
import org.trade.market.vo.SaveKlineVO;
import java.math.BigDecimal;
import java.time.*;
import java.util.*;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

/** quote-source-mt5 native day reads adapted to bounded UTC half-open windows. */
@Component
public class Mt5HistorySource {
    private final HistoryDayReader reader = new HistoryDayReader();

    @jakarta.annotation.PreDestroy
    public void close() { reader.close(); }

    public record Result(long from, long to, String sourceIdentity, List<SaveKlineVO> bars) {}

    public String identity(Mt5HistoryProperties.Route route) {
        return identity(route, configuration(route));
    }

    private String identity(Mt5HistoryProperties.Route route, com.alibaba.fastjson.JSONObject conf) {
        try {
            // Credentials stay in the existing quoteSource. Password rotation does not reset history.
            String value = route.identity() + "|" + conf.getString("host") + "|" + conf.getInteger("port") + "|" + conf.getLong("login");
            return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(value.getBytes(StandardCharsets.UTF_8)));
        } catch (java.security.NoSuchAlgorithmException impossible) { throw new IllegalStateException(impossible); }
    }

    private com.alibaba.fastjson.JSONObject configuration(Mt5HistoryProperties.Route route) {
        var quoteSource = StaticCacheInfo.quoteSourceConfigMap.get(route.getQuoteSourceCode());
        if (quoteSource == null || quoteSource.getQuoteSourceType() != QuoteSourceType.MT5 || quoteSource.getStatus() != UsableStatus.ENABLE)
            throw new IllegalStateException("MT5_HISTORY_SOURCE_UNAVAILABLE");
        var conf = JSON.parseObject(quoteSource.getConfInfo());
        if (conf == null || conf.getString("host") == null || conf.getInteger("port") == null
                || conf.getLong("login") == null || conf.getString("password") == null)
            throw new IllegalStateException("MT5_HISTORY_SOURCE_CONFIG_INVALID");
        return conf;
    }

    public Result fetch(Mt5HistoryProperties.Route route, long from, long to, int timeoutMillis) throws Exception {
        if (from < 0 || from % 60_000 != 0 || to % 60_000 != 0 || to <= from || to - from > 500 * 60_000L
                || to > System.currentTimeMillis() / 60_000 * 60_000)
            throw new IllegalArgumentException("INVALID_HISTORY_WINDOW");
        var conf = configuration(route);
        String identity = identity(route, conf);
        ZoneId zone = BrokerZone.resolve(route.getTimestampZone());
        LocalDate first = Instant.ofEpochMilli(from).atZone(zone).toLocalDate();
        LocalDate last = Instant.ofEpochMilli(to - 1).atZone(zone).toLocalDate();
        TreeMap<Long, SaveKlineVO> result = new TreeMap<>();
        for (LocalDate date = first; !date.isAfter(last); date = date.plusDays(1)) {
            List<Bar> bars = readDay(conf.getLongValue("login"), conf.getString("password"), conf.getString("host"),
                conf.getIntValue("port"), route.getSourceSymbol(), date, timeoutMillis);
            for (SaveKlineVO bar : normalize(bars, date, zone, from, to)) {
                long time = bar.getTimestamp();
                if (time >= from && time < to && result.putIfAbsent(time, bar) != null)
                    throw new IllegalArgumentException("DUPLICATE_HISTORY_MINUTE");
            }
        }
        if (!identity.equals(identity(route))) throw new IllegalStateException("HISTORY_SOURCE_CHANGED");
        return new Result(from, to, identity, List.copyOf(result.values()));
    }

    protected List<Bar> readDay(long login, String password, String host, int port, String symbol,
                                LocalDate date, int timeoutMillis) throws Exception {
        return reader.readDay(login, password, host, port, symbol, date, timeoutMillis);
    }

    static List<SaveKlineVO> normalize(List<Bar> bars, LocalDate date, ZoneId zone) {
        return normalize(bars, date, zone, Long.MIN_VALUE, Long.MAX_VALUE);
    }

    private static List<SaveKlineVO> normalize(List<Bar> bars, LocalDate date, ZoneId zone, long from, long to) {
        if (bars == null || bars.size() > 1500) throw new IllegalArgumentException("INVALID_HISTORY_DAY");
        List<SaveKlineVO> result = new ArrayList<>();
        Set<Long> seen = new HashSet<>();
        for (Bar bar : bars) {
            if (bar.Time == null || !date.equals(bar.Time.toLocalDate()) || bar.Time.getSecond() != 0 || bar.Time.getNano() != 0)
                throw new IllegalArgumentException("HISTORY_DATE_MISMATCH");
            var offsets = zone.getRules().getValidOffsets(bar.Time);
            // LocalDateTime cannot distinguish repeated DST minutes. Stop instead of guessing an offset.
            if (offsets.size() == 2 && offsets.stream().noneMatch(offset -> {
                long candidate = bar.Time.toInstant(offset).toEpochMilli();
                return candidate >= from && candidate < to;
            })) continue;
            if (offsets.size() != 1) throw new IllegalArgumentException("AMBIGUOUS_HISTORY_TIMESTAMP");
            long time = bar.Time.toInstant(offsets.get(0)).toEpochMilli();
            if (time < from || time >= to) continue;
            if (!seen.add(time)) throw new IllegalArgumentException("DUPLICATE_HISTORY_MINUTE");
            SaveKlineVO value = new SaveKlineVO(time, BigDecimal.valueOf(bar.OpenPrice), BigDecimal.valueOf(bar.HighPrice),
                BigDecimal.valueOf(bar.LowPrice), BigDecimal.valueOf(bar.ClosePrice));
            MinuteBars.validate(value);
            result.add(value);
        }
        return result;
    }
}
