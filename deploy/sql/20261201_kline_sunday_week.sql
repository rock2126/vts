-- trade-market 停止写入时执行。时间戳为 UTC 毫秒，周界按品种交易日历计算。
SET @w1_previous_zone = @@session.time_zone;
SET time_zone = '+00:00';
SET @w1_now = UNIX_TIMESTAMP(UTC_TIMESTAMP()) DIV 60 * 60000;
DROP TEMPORARY TABLE IF EXISTS w1_routes, w1_bounds, w1_prices, w1_old, w1_guard;
CREATE TEMPORARY TABLE w1_guard (ok INT NOT NULL CHECK (ok = 1));
CREATE TEMPORARY TABLE w1_bounds (
    symbol VARCHAR(64) COLLATE utf8mb4_bin NOT NULL,
    week_start BIGINT NOT NULL, week_end BIGINT NOT NULL, confirmed_until BIGINT,
    PRIMARY KEY(symbol,week_start), CHECK (week_end > week_start)
);
START TRANSACTION;
CREATE TEMPORARY TABLE w1_routes AS
SELECT s.*, p.source_identity, p.backward_cursor, p.forward_cursor,
       CASE WHEN p.calendar_zone='Broker/NewYorkClose' THEN 'America/New_York'
            WHEN p.calendar_zone IN ('UTC','Z','GMT') THEN '+00:00'
            ELSE COALESCE(p.calendar_zone,'+08:00') END AS zone,
       IF(p.calendar_zone='Broker/NewYorkClose',7,0) AS shift_hours
FROM (SELECT symbol, MIN(kline_time) AS first_ms, MAX(kline_time) AS last_ms
      FROM market_symbol_kline WHERE kline_type IN ('1week','1min') GROUP BY symbol) s
LEFT JOIN market_kline_history_progress p ON p.symbol=s.symbol;
-- 命名时区缺失时在归档前报错，防止 CONVERT_TZ 返回 NULL 后跳过品种。
INSERT INTO w1_guard SELECT COUNT(*)=0 FROM w1_routes
WHERE CONVERT_TZ('2026-01-01 00:00:00','+00:00',zone) IS NULL;

INSERT INTO w1_bounds(symbol,week_start,week_end,confirmed_until)
WITH RECURSIVE local_dates AS (
    SELECT symbol,zone,shift_hours,backward_cursor,forward_cursor,
        DATE(CONVERT_TZ(FROM_UNIXTIME(first_ms/1000),'+00:00',zone) + INTERVAL shift_hours HOUR) AS first_day,
        DATE(CONVERT_TZ(FROM_UNIXTIME(last_ms/1000),'+00:00',zone) + INTERVAL shift_hours HOUR) AS last_day
    FROM w1_routes
), weeks(symbol,zone,shift_hours,backward_cursor,forward_cursor,sunday,last_day) AS (
    SELECT symbol,zone,shift_hours,backward_cursor,forward_cursor, DATE_SUB(first_day,INTERVAL (DAYOFWEEK(first_day)-1) DAY), last_day FROM local_dates
    UNION ALL
    SELECT symbol,zone,shift_hours,backward_cursor,forward_cursor, sunday + INTERVAL 7 DAY, last_day FROM weeks WHERE sunday + INTERVAL 7 DAY <= last_day
), boundaries AS (
    SELECT symbol,backward_cursor,forward_cursor,
        TIMESTAMPDIFF(SECOND,'1970-01-01',CONVERT_TZ(CAST(sunday AS DATETIME) - INTERVAL shift_hours HOUR,zone,'+00:00'))*1000 AS begin_ms,
        TIMESTAMPDIFF(SECOND,'1970-01-01',CONVERT_TZ(CAST(sunday + INTERVAL 7 DAY AS DATETIME) - INTERVAL shift_hours HOUR,zone,'+00:00'))*1000 AS end_ms
    FROM weeks
)
SELECT /*+ SET_VAR(cte_max_recursion_depth=65535) */ symbol,begin_ms,end_ms,
    CASE WHEN begin_ms>=backward_cursor AND begin_ms<forward_cursor AND (end_ms<=forward_cursor OR end_ms>@w1_now)
         THEN LEAST(end_ms,forward_cursor,@w1_now) END
FROM boundaries;

-- 同一来源已确认的周只取已确认 M1。其余周可用覆盖区间外的本地分钟，保留为未确认。
CREATE TEMPORARY TABLE w1_prices AS
SELECT b.symbol,b.week_start,b.confirmed_until,
       MIN(m.kline_time) AS first_ms,MAX(m.kline_time) AS last_ms,MAX(m.high) AS high,MIN(m.low) AS low
FROM w1_bounds b JOIN w1_routes r ON r.symbol=b.symbol
JOIN market_symbol_kline m ON m.symbol=b.symbol AND m.kline_type='1min'
    AND m.kline_time>=b.week_start AND m.kline_time<LEAST(COALESCE(b.confirmed_until,b.week_end),@w1_now)
WHERE m.history_source_identity=r.source_identity OR (b.confirmed_until IS NULL AND
    (r.source_identity IS NULL OR m.kline_time<r.backward_cursor OR m.kline_time>=r.forward_cursor))
GROUP BY b.symbol,b.week_start,b.confirmed_until;

CREATE TEMPORARY TABLE w1_old AS
SELECT k.id FROM market_symbol_kline k LEFT JOIN w1_bounds b ON b.symbol=k.symbol AND b.week_start=k.kline_time
LEFT JOIN w1_prices v ON v.symbol=b.symbol AND v.week_start=b.week_start
WHERE k.kline_type='1week' AND (b.symbol IS NULL OR (b.confirmed_until IS NOT NULL AND v.symbol IS NULL));
INSERT INTO market_kline_calendar_archive(id,symbol,kline_type,kline_time,`open`,high,low,`close`,history_source_identity,history_covered_until)
SELECT k.id,k.symbol,k.kline_type,k.kline_time,k.`open`,k.high,k.low,k.`close`,k.history_source_identity,k.history_covered_until
FROM w1_old o JOIN market_symbol_kline k ON k.id=o.id
ON DUPLICATE KEY UPDATE id=market_kline_calendar_archive.id;
INSERT INTO w1_guard SELECT COUNT(*)=0 FROM w1_old o JOIN market_symbol_kline k ON k.id=o.id
LEFT JOIN market_kline_calendar_archive a ON a.id=k.id AND BINARY a.symbol=BINARY k.symbol AND a.kline_type=k.kline_type
    AND a.kline_time=k.kline_time AND a.`open`<=>k.`open` AND a.high<=>k.high AND a.low<=>k.low
    AND a.`close`<=>k.`close` AND a.history_source_identity<=>k.history_source_identity AND a.history_covered_until<=>k.history_covered_until
WHERE a.id IS NULL;
DELETE k FROM market_symbol_kline k JOIN w1_old o ON o.id=k.id;

INSERT INTO market_symbol_kline(symbol,kline_type,kline_time,`open`,high,low,`close`,history_source_identity,history_covered_until,local_derived)
SELECT v.symbol,'1week',v.week_start,f.`open`,v.high,v.low,l.`close`,IF(v.confirmed_until IS NULL,NULL,r.source_identity),
       v.confirmed_until,IF(v.confirmed_until IS NULL,1,0)
FROM w1_prices v JOIN w1_routes r ON r.symbol=v.symbol
JOIN market_symbol_kline f ON f.symbol=v.symbol AND f.kline_type='1min' AND f.kline_time=v.first_ms
JOIN market_symbol_kline l ON l.symbol=v.symbol AND l.kline_type='1min' AND l.kline_time=v.last_ms
-- 稀疏本地分钟不足以替换已有的合法原生周线，完整来源范围可重新定稿。
ON DUPLICATE KEY UPDATE
    `open`=IF(v.confirmed_until IS NOT NULL OR market_symbol_kline.local_derived=1,f.`open`,market_symbol_kline.`open`),
    high=IF(v.confirmed_until IS NOT NULL OR market_symbol_kline.local_derived=1,v.high,market_symbol_kline.high),
    low=IF(v.confirmed_until IS NOT NULL OR market_symbol_kline.local_derived=1,v.low,market_symbol_kline.low),
    `close`=IF(v.confirmed_until IS NOT NULL OR market_symbol_kline.local_derived=1,l.`close`,market_symbol_kline.`close`),
    history_source_identity=IF(v.confirmed_until IS NOT NULL,r.source_identity,market_symbol_kline.history_source_identity),
    history_covered_until=COALESCE(v.confirmed_until,market_symbol_kline.history_covered_until),
    local_derived=IF(v.confirmed_until IS NOT NULL,0,market_symbol_kline.local_derived);
COMMIT;
DROP TEMPORARY TABLE w1_routes, w1_bounds, w1_prices, w1_old, w1_guard;
SET time_zone=@w1_previous_zone;
