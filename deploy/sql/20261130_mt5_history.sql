-- Prerequisite: 20261130_kline_repair.sql (business key and symbol write lock).
-- This table is separate from local M1 scan progress; do not import those cursors.
CREATE TABLE IF NOT EXISTS market_kline_history_progress (
    symbol VARCHAR(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL PRIMARY KEY,
    source_identity CHAR(64) CHARACTER SET ascii COLLATE ascii_bin NOT NULL,
    calendar_zone VARCHAR(64) CHARACTER SET ascii COLLATE ascii_bin NOT NULL,
    start_time BIGINT NOT NULL,
    anchor BIGINT NOT NULL COMMENT '同一初始化锚点 A，UTC毫秒',
    backward_cursor BIGINT NOT NULL COMMENT '已确认窗口下界 B，含',
    forward_cursor BIGINT NOT NULL COMMENT '已确认窗口上界 F，不含'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 来源字段也是实时聚合隔离已确认历史的必要结构，即使采集开关关闭也要执行。
SET @kline_ddl = IF(EXISTS(SELECT 1 FROM information_schema.columns WHERE table_schema=DATABASE()
    AND table_name='market_symbol_kline' AND column_name='history_source_identity'), 'SELECT 1',
    'ALTER TABLE market_symbol_kline ADD COLUMN history_source_identity CHAR(64) CHARACTER SET ascii COLLATE ascii_bin NULL');
PREPARE kline_patch FROM @kline_ddl; EXECUTE kline_patch; DEALLOCATE PREPARE kline_patch;
SET @kline_ddl = IF(EXISTS(SELECT 1 FROM information_schema.columns WHERE table_schema=DATABASE()
    AND table_name='market_symbol_kline' AND column_name='history_covered_until'), 'SELECT 1',
    'ALTER TABLE market_symbol_kline ADD COLUMN history_covered_until BIGINT NULL COMMENT ''派生柱已确认的来源范围右边界，UTC毫秒''');
PREPARE kline_patch FROM @kline_ddl; EXECUTE kline_patch; DEALLOCATE PREPARE kline_patch;
