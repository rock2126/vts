package org.trade.market.mapper;

import org.apache.ibatis.annotations.Param;

/** 持久化归档回放回执；它表示已回放文件，不表示供应商历史连续覆盖。 */
public interface KlineArchiveMapper {
    /** 文件未改变且未到重查时间时跳过；否则重新检查以修复库内新缺口。 */
    int isDone(@Param("symbol") String symbol, @Param("hour") long hour,
               @Param("size") long size, @Param("modified") long modified,
               @Param("closedUntil") long closedUntil, @Param("recheckAfter") long recheckAfter);

    /** 仅在 M1、派生周期和缓存处理全部成功后登记；宕机未登记可安全重放。 */
    int acknowledge(@Param("symbol") String symbol, @Param("hour") long hour,
                    @Param("size") long size, @Param("modified") long modified,
                    @Param("closedUntil") long closedUntil, @Param("checkedAt") long checkedAt);
}
