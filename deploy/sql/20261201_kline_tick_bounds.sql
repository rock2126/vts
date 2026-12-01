-- 为实时分钟保存首末报价时间；旧父柱默认保留原始 OHLC。
SET @kline_ddl = IF(EXISTS(SELECT 1 FROM information_schema.columns WHERE table_schema=DATABASE()
    AND table_name='market_symbol_kline' AND column_name='first_tick_ms'), 'SELECT 1',
    'ALTER TABLE market_symbol_kline ADD COLUMN first_tick_ms BIGINT NULL');
PREPARE kline_patch FROM @kline_ddl; EXECUTE kline_patch; DEALLOCATE PREPARE kline_patch;
SET @kline_ddl = IF(EXISTS(SELECT 1 FROM information_schema.columns WHERE table_schema=DATABASE()
    AND table_name='market_symbol_kline' AND column_name='last_tick_ms'), 'SELECT 1',
    'ALTER TABLE market_symbol_kline ADD COLUMN last_tick_ms BIGINT NULL');
PREPARE kline_patch FROM @kline_ddl; EXECUTE kline_patch; DEALLOCATE PREPARE kline_patch;
SET @kline_ddl = IF(EXISTS(SELECT 1 FROM information_schema.columns WHERE table_schema=DATABASE()
    AND table_name='market_symbol_kline' AND column_name='local_derived'), 'SELECT 1',
    'ALTER TABLE market_symbol_kline ADD COLUMN local_derived TINYINT NOT NULL DEFAULT 0');
PREPARE kline_patch FROM @kline_ddl; EXECUTE kline_patch; DEALLOCATE PREPARE kline_patch;
