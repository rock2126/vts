package org.trade.market.util;

import org.trade.market.vo.SaveKlineVO;
import java.math.BigDecimal;
import java.util.List;

/** 已接收报价的分钟 OHLC；开盘取本分钟首笔，不用前一根收盘制造价格。 */
public final class MinuteBars {
    private MinuteBars() { }

    public static SaveKlineVO aggregate(long minute, List<?> prices) {
        if (prices == null || prices.isEmpty()) throw new IllegalArgumentException("EMPTY_MINUTE");
        BigDecimal open = new BigDecimal(prices.get(0).toString());
        BigDecimal high = open, low = open, close = open;
        for (Object value : prices) {
            close = new BigDecimal(value.toString());
            if (close.signum() <= 0) throw new IllegalArgumentException("INVALID_PRICE");
            high = high.max(close);
            low = low.min(close);
        }
        SaveKlineVO bar = new SaveKlineVO(minute, open, high, low, close);
        validate(bar);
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
