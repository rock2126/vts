package org.trade.market.mapper;

import org.apache.ibatis.annotations.Param;
import org.trade.market.entity.SymbolKlineEntity;
import java.util.List;

/** 本地 M1 的派生周期重建进度，独立于供应商历史采集覆盖。 */
public interface KlineRebuildMapper {
    List<String> symbols(@Param("after") String after);
    void initialize(@Param("symbol") String symbol, @Param("anchor") long anchor);
    Long cursor(@Param("symbol") String symbol, @Param("forward") boolean forward);
    List<SymbolKlineEntity> minutes(@Param("symbol") String symbol, @Param("cursor") long cursor,
                                    @Param("end") long end, @Param("forward") boolean forward);
    int advance(@Param("symbol") String symbol, @Param("forward") boolean forward,
                @Param("expected") long expected, @Param("next") long next);
    /** 历史扫描完成后每天重查一轮，以发现随后导入/删除的本地数据。 */
    int restartHistory(@Param("symbol") String symbol, @Param("expected") long expected,
                       @Param("anchor") long anchor, @Param("now") long now, @Param("recheckAt") long recheckAt);
}
