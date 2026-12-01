package org.trade.market.util;

import org.trade.market.vo.SaveKlineVO;
import java.math.BigDecimal;
import java.util.List;

/** 已接收报价的分钟 OHLC；开盘取本分钟首笔，不用前一根收盘制造价格。 */
public final class MinuteBars {
    private MinuteBars() { }

    public static SaveKlineVO aggregate(long minute, List<?> prices) {
        if (prices == null || prices.isEmpty()) throw new IllegalArgumentException("EMPTY_MINUTE");
        BigDecimal open = null, high = null, low = null, close = null;
        Long first = null, last = null;
        boolean legacy = false;
        for (Object value : prices) {
            String entry = value.toString();
            int delimiter = entry.indexOf('|');
            Long time = delimiter < 0 ? null : Long.valueOf(entry.substring(0, delimiter));
            if (time != null && (time < minute || time - minute >= 60_000))
                throw new IllegalArgumentException("TICK_OUTSIDE_MINUTE");
            BigDecimal price = new BigDecimal(entry.substring(delimiter + 1));
            if (price.signum() <= 0) throw new IllegalArgumentException("INVALID_PRICE");
            if (open == null || (!legacy && time != null && first != null && time < first)) {
                open = price;
                first = time;
            }
            if (last == null || time == null || time >= last) {
                close = price;
                last = time;
            }
            legacy |= time == null;
            high = high == null ? price : high.max(price);
            low = low == null ? price : low.min(price);
        }
        SaveKlineVO bar = new SaveKlineVO(minute, open, high, low, close);
        validate(bar);
        bar.setFirstTick(first);
        bar.setLastTick(last);
        return bar;
    }

    public static void validate(SaveKlineVO bar) {
        if (bar == null || bar.getTimestamp() == null || bar.getTimestamp() < 0
            || bar.getTimestamp() % 60_000 != 0 || bar.getOpen() == null || bar.getHigh() == null
            || bar.getLow() == null || bar.getClose() == null || bar.getLow().signum() <= 0
            || bar.getHigh().compareTo(bar.getOpen().max(bar.getClose())) < 0
            || bar.getLow().compareTo(bar.getOpen().min(bar.getClose())) > 0) {
            throw new IllegalArgumentException("INVALID_MINUTE_BAR");
        }
    }
}
