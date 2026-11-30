-- 先运行只读预检。若存在重复业务键，必须核对保留的行情版本；本迁移不自动删除历史。
SELECT symbol,kline_type,kline_time,COUNT(*) AS duplicate_count
FROM market_symbol_kline GROUP BY symbol,kline_type,kline_time HAVING COUNT(*) > 1;

-- 一次性增量迁移；存在重复时 ALTER 会失败，应停止发布并先核实数据。
ALTER TABLE market_symbol_kline ADD UNIQUE KEY uk_symbol_type_time(symbol,kline_type,kline_time);

CREATE TABLE IF NOT EXISTS market_kline_write_lock (
    symbol VARCHAR(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL,
    PRIMARY KEY(symbol)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS market_kline_archive_receipt (
    symbol VARCHAR(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL,
    file_hour BIGINT NOT NULL COMMENT '归档小时 UTC 毫秒',
    file_size BIGINT NOT NULL,
    modified_time BIGINT NOT NULL,
    closed_until BIGINT NOT NULL COMMENT '已处理的文件内分钟右边界，不代表供应商历史覆盖',
    checked_at BIGINT NOT NULL,
    PRIMARY KEY(symbol,file_hour)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS market_kline_rebuild_progress (
    symbol VARCHAR(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL,
    backward_cursor BIGINT NOT NULL COMMENT '本地M1反向重建游标，不含该时刻',
    forward_cursor BIGINT NOT NULL COMMENT '本地M1正向重建游标，含该时刻',
    next_recheck BIGINT NOT NULL COMMENT '下一次全历史重查最早UTC毫秒',
    PRIMARY KEY(symbol)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
