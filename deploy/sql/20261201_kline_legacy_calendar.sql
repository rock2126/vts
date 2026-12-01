-- 升级已有环境：停止trade-market写入后依次执行三份K线迁移，再启动服务。
-- 无历史接管计划的品种，周/月恢复旧UTC+8边界；已有历史计划保留其核验交易时区。
-- 错位UTC桶完整归档，不直接改时间戳冒充重建，也不覆盖原有合法UTC+8桶。
-- 从现有M1重建缺失周/月；没有M1的旧桶仅归档保留，不伪造分钟或声称完整覆盖。
-- 可重复执行。事务中的DELETE只删除已经逐行核对并归档的UTC错位桶。
CREATE TABLE IF NOT EXISTS market_kline_calendar_archive (
    id BIGINT NOT NULL PRIMARY KEY, symbol VARCHAR(64) NOT NULL, kline_type VARCHAR(32) NOT NULL,
    kline_time BIGINT NOT NULL, `open` DECIMAL(24,8), high DECIMAL(24,8), low DECIMAL(24,8), `close` DECIMAL(24,8),
    history_source_identity CHAR(64), history_covered_until BIGINT,
    archived_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
SET @previous_calendar_session_zone=@@session.time_zone;
SET time_zone='+00:00';
START TRANSACTION;
INSERT IGNORE INTO market_kline_calendar_archive
    (id,symbol,kline_type,kline_time,`open`,high,low,`close`,history_source_identity,history_covered_until)
SELECT k.id,k.symbol,k.kline_type,k.kline_time,k.`open`,k.high,k.low,k.`close`,k.history_source_identity,k.history_covered_until
FROM market_symbol_kline k LEFT JOIN market_kline_history_progress p ON p.symbol=k.symbol
WHERE p.symbol IS NULL AND k.kline_type IN ('1week','1mon') AND MOD(k.kline_time,86400000)=0;
DELETE k FROM market_symbol_kline k JOIN market_kline_calendar_archive a
  ON a.id=k.id AND a.symbol=k.symbol AND a.kline_type=k.kline_type AND a.kline_time=k.kline_time
  AND a.`open` <=> k.`open` AND a.high <=> k.high AND a.low <=> k.low AND a.`close` <=> k.`close`
LEFT JOIN market_kline_history_progress p ON p.symbol=k.symbol
WHERE p.symbol IS NULL AND k.kline_type IN ('1week','1mon') AND MOD(k.kline_time,86400000)=0;
INSERT INTO market_symbol_kline(symbol,kline_type,kline_time,`open`,high,low,`close`)
SELECT grouped.symbol,'1week',grouped.bucket,first_bar.`open`,grouped.high,grouped.low,last_bar.`close`
FROM (
    SELECT k.symbol,UNIX_TIMESTAMP(DATE_SUB(DATE(FROM_UNIXTIME((k.kline_time+28800000)/1000)),INTERVAL WEEKDAY(FROM_UNIXTIME((k.kline_time+28800000)/1000)) DAY))*1000-28800000 AS bucket,
           MIN(k.kline_time) AS first_time,MAX(k.kline_time) AS last_time,MAX(k.high) AS high,MIN(k.low) AS low
    FROM market_symbol_kline k LEFT JOIN market_kline_history_progress p ON p.symbol=k.symbol
    WHERE p.symbol IS NULL AND k.kline_type='1min' AND k.kline_time < UNIX_TIMESTAMP(UTC_TIMESTAMP()) DIV 60*60000
    GROUP BY k.symbol,bucket
) grouped
JOIN market_symbol_kline first_bar ON first_bar.symbol=grouped.symbol AND first_bar.kline_type='1min' AND first_bar.kline_time=grouped.first_time
JOIN market_symbol_kline last_bar ON last_bar.symbol=grouped.symbol AND last_bar.kline_type='1min' AND last_bar.kline_time=grouped.last_time
ON DUPLICATE KEY UPDATE id=market_symbol_kline.id;
INSERT INTO market_symbol_kline(symbol,kline_type,kline_time,`open`,high,low,`close`)
SELECT grouped.symbol,'1mon',grouped.bucket,first_bar.`open`,grouped.high,grouped.low,last_bar.`close`
FROM (
    SELECT k.symbol,UNIX_TIMESTAMP(DATE_FORMAT(FROM_UNIXTIME((k.kline_time+28800000)/1000),'%Y-%m-01'))*1000-28800000 AS bucket,
           MIN(k.kline_time) AS first_time,MAX(k.kline_time) AS last_time,MAX(k.high) AS high,MIN(k.low) AS low
    FROM market_symbol_kline k LEFT JOIN market_kline_history_progress p ON p.symbol=k.symbol
    WHERE p.symbol IS NULL AND k.kline_type='1min' AND k.kline_time < UNIX_TIMESTAMP(UTC_TIMESTAMP()) DIV 60*60000
    GROUP BY k.symbol,bucket
) grouped
JOIN market_symbol_kline first_bar ON first_bar.symbol=grouped.symbol AND first_bar.kline_type='1min' AND first_bar.kline_time=grouped.first_time
JOIN market_symbol_kline last_bar ON last_bar.symbol=grouped.symbol AND last_bar.kline_type='1min' AND last_bar.kline_time=grouped.last_time
ON DUPLICATE KEY UPDATE id=market_symbol_kline.id;
COMMIT;
SET time_zone=@previous_calendar_session_zone;
