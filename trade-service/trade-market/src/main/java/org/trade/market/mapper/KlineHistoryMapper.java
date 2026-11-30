package org.trade.market.mapper;
import org.apache.ibatis.annotations.Param;
import org.trade.market.history.HistoryProgress;
public interface KlineHistoryMapper {
    void initialize(@Param("symbol") String symbol, @Param("identity") String identity,
                    @Param("start") long start, @Param("anchor") long anchor, @Param("calendarZone") String calendarZone);
    HistoryProgress progress(@Param("symbol") String symbol);
    int advance(@Param("symbol") String symbol, @Param("identity") String identity,
                @Param("forward") boolean forward, @Param("expected") long expected, @Param("next") long next);
}
