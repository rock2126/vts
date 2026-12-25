package org.trade.market.mapper;

import org.apache.ibatis.annotations.Param;
import java.util.List;

/** 持久化归档回放回执；它表示已回放文件，不表示供应商历史连续覆盖。 */
public interface KlineArchiveMapper {
    /** 批量加载未到重查时间的回执，避免每轮逐文件查询数据库。 */
    List<Receipt> listReceipts(@Param("symbol") String symbol, @Param("recheckAfter") long recheckAfter);

    /** 文件未改变且未到重查时间时跳过；否则重新检查以修复库内新缺口。 */
    int isDone(@Param("symbol") String symbol, @Param("hour") long hour,
               @Param("size") long size, @Param("modified") long modified,
               @Param("closedUntil") long closedUntil, @Param("recheckAfter") long recheckAfter);

    /** 仅在 M1、派生周期和缓存处理全部成功后登记；宕机未登记可安全重放。 */
    int acknowledge(@Param("symbol") String symbol, @Param("hour") long hour,
                    @Param("size") long size, @Param("modified") long modified,
                    @Param("closedUntil") long closedUntil, @Param("checkedAt") long checkedAt);

    class Receipt {
        private long hour;
        private long size;
        private long modified;
        private long closedUntil;

        public Receipt() {}

        public Receipt(long hour, long size, long modified, long closedUntil) {
            this.hour = hour;
            this.size = size;
            this.modified = modified;
            this.closedUntil = closedUntil;
        }

        public long getHour() { return hour; }
        public void setHour(long hour) { this.hour = hour; }
        public long getSize() { return size; }
        public void setSize(long size) { this.size = size; }
        public long getModified() { return modified; }
        public void setModified(long modified) { this.modified = modified; }
        public long getClosedUntil() { return closedUntil; }
        public void setClosedUntil(long closedUntil) { this.closedUntil = closedUntil; }
    }
}
