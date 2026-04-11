-- ================================================================
-- VTS 交易品种时间配置 DST 切换脚本（夏令时 / 冬令时 通用）
-- 覆盖全部 36 个品种 (29 个 DST 联动 + 7 个静态/参考)
--
-- 使用方法:
--   1. 修改下方 @dst_mode 值: 'summer' 或 'winter'
--   2. 执行:
--      docker exec -i vts-mysql mysql -uroot -proot bladex \
--        < deploy/sql/forex_trading_hours_dst_fix.sql
--
-- 切换时间表 (GMT+8):
--   夏令时 EDT (UTC-4): 每年 3 月第二个周日 → 11 月第一个周日
--     2026-03-08 → 2026-11-01   2027-03-14 → 2027-11-07
--   冬令时 EST (UTC-5): 每年 11 月第一个周日 → 次年 3 月第二个周日
--
-- ────────────── 品种清单 (全 36 个) ──────────────
--
-- ★ DST 联动 — Group A (25 个, 360/295 ↔ 420/355)
--   classify=30 外汇 (20 个):
--     1826086614856679426  EURUSD
--     1826155171351150593  EURJPY
--     1826157145509380097  USDHKD
--     1826158186019733505  USDJPY
--     1848202215108427778  GBPUSD
--     1848203572343259138  USDCHF
--     1848205182507204609  AUDUSD
--     1848240263338704898  NZDUSD
--     1848241829919637505  USDCAD
--     1848243191604625409  EURCHF
--     1848244283079966721  EURGBP
--     1848245392796336130  EURAUD
--     1848246493629169666  GBPJPY
--     1848247517404250113  GBPCHF
--     1848248759828398081  GBPAUD
--     1848249787328020482  AUDJPY
--     1848250648477351937  AUDNZD
--     1848251545341181954  NZDJPY
--     1848252489248325634  CADJPY
--     1848254623993872385  USDCNH
--   classify=20 商品 (1 个, 纽约时区):
--     1848266957059571714  USOIL
--   classify=40 指数 (4 个, 纽约时区联动):
--     1848256041576349697  NAS100
--     1848257273103695874  US30
--     1848258587187527681  US500
--     1848259874255847425  JPN225
--
-- ★ DST 联动 — Group B (2 个, 300/360 ↔ 360/420, 贵金属晚5分钟)
--   classify=20 贵金属:
--     1826091811821633538  XAUUSD
--     1848266007100047361  XAGUSD
--
-- ★ DST 联动 — Group C (2 个, 欧洲/英国夏令时, 独立 @eu_dst_mode 开关)
--   注意: 欧洲DST切换日期与美国不同！
--     夏令时 CEST/BST: 每年 3月最后一个周日 → 10月最后一个周日
--       2026-03-29 → 2026-10-25   2027-03-28 → 2027-10-31
--     冬令时 CET/GMT: 每年 10月最后一个周日 → 次年 3月最后一个周日
--   classify=40 指数/商品:
--     1848264644198711297  GER30   (德国DAX, 欧洲CEST/CET, break 240/450 ↔ 180/390)
--     1848268005589434370  UKOIL   (布伦特原油, 英国BST/GMT, break 295/495 ↔ 235/435)
--
-- ◆ 静态 (无DST, 不在此脚本切换):
--   classify=40 指数 (2 个):
--     1848263587624173570  CHA50   (中国A50, 北京时间固定, 无DST)
--     1826141122609594369  HK50    (恒生指数, 香港时间固定, 无DST)
--   classify=10 加密货币 (5 个, 7x24 全天, 无需DST切换):
--     1826137317474091010  BTC
--     1848272793458753538  ETH
--     1848273837223886850  LTC
--     1848278121499901954  DOGE
--     1826147262265344001  SOL
-- ──────────────────────────────────────────────────
--
-- 时间对照表 (GMT+8 分钟值):
--   +----------------------+--------------------------+--------------------------+
--   | (@dst_mode)          | 夏令时 EDT (UTC-4)        | 冬令时 EST (UTC-5)        |
--   +----------------------+--------------------------+--------------------------+
--   | [A] 周一开盘          | 06:00 (360)              | 07:00 (420)              |
--   | [A] 日间休市          | 04:55-06:00 (295-360)    | 05:55-07:00 (355-420)    |
--   | [A] 周六收盘          | 04:55 (295)              | 05:55 (355)              |
--   +----------------------+--------------------------+--------------------------+
--   | [B] XAU/XAG 周一开盘  | 06:00 (360)              | 07:00 (420)              |
--   | [B] XAU/XAG 日间休市  | 05:00-06:00 (300-360)    | 06:00-07:00 (360-420)    |
--   | [B] XAU/XAG 周六收盘  | 05:00 (300)              | 06:00 (360)              |
--   +----------------------+--------------------------+--------------------------+
--   | (@eu_dst_mode)       | 夏令时 CEST/BST (UTC+2/+1)| 冬令时 CET/GMT (UTC+1/+0) |
--   +----------------------+--------------------------+--------------------------+
--   | [C] GER30 周一开盘    | 06:30 (390)              | 07:30 (450)              |
--   | [C] GER30 日间休市    | 03:00-06:30 (180-390)    | 04:00-07:30 (240-450)    |
--   | [C] GER30 周六收盘    | 03:00 (180)              | 04:00 (240)              |
--   +----------------------+--------------------------+--------------------------+
--   | [C] UKOIL 周一开盘    | 07:15 (435)              | 08:15 (495)              |
--   | [C] UKOIL 日间休市    | 03:55-07:15 (235-435)    | 04:55-08:15 (295-495)    |
--   | [C] UKOIL 周六收盘    | 03:55 (235)              | 04:55 (295)              |
--   +----------------------+--------------------------+--------------------------+
-- ================================================================

SET NAMES utf8mb4;

-- ================================================================
-- ★ 需要修改的地方: 设置模式 (两个独立变量)
-- ================================================================
-- [A+B] 美国 DST (外汇/贵金属/美国指数)
--   'summer' = 夏令时 EDT (3月第二个周日 ~ 11月第一个周日)
--   'winter' = 冬令时 EST (11月第一个周日 ~ 次年3月第二个周日)
SET @dst_mode = 'summer';

-- [C] 欧洲/英国 DST (GER30 / UKOIL) - 注意切换日期与美国不同!
--   'summer' = 夏令时 CEST/BST (3月最后一个周日 ~ 10月最后一个周日)
--   'winter' = 冬令时 CET/GMT  (10月最后一个周日 ~ 次年3月最后一个周日)
SET @eu_dst_mode = 'summer';

-- ----------------------------------------------------------------
-- 配置 A: 外汇/商品/指数 (Group A)
-- 夏: Mon 06:00(360), break 04:55-06:00(295-360), Sat close 04:55(295)
-- ----------------------------------------------------------------
SET @summer_forex = '{"MONDAY":{"isAlone":false,"trade":[{"start":360,"end":1440}],"price":[{"start":360,"end":1440}]},"TUESDAY":{"isAlone":false,"trade":[{"start":0,"end":295},{"start":360,"end":1440}],"price":[{"start":0,"end":295},{"start":360,"end":1440}]},"WEDNESDAY":{"isAlone":false,"trade":[{"start":0,"end":295},{"start":360,"end":1440}],"price":[{"start":0,"end":295},{"start":360,"end":1440}]},"THURSDAY":{"isAlone":false,"trade":[{"start":0,"end":295},{"start":360,"end":1440}],"price":[{"start":0,"end":295},{"start":360,"end":1440}]},"FRIDAY":{"isAlone":false,"trade":[{"start":0,"end":295},{"start":360,"end":1440}],"price":[{"start":0,"end":295},{"start":360,"end":1440}]},"SATURDAY":{"isAlone":false,"trade":[{"start":0,"end":295}],"price":[{"start":0,"end":295}]},"SUNDAY":{"isAlone":false,"trade":[{"start":0,"end":0}],"price":[{"start":0,"end":0}]}}';
-- 冬: Mon 07:00(420), break 05:55-07:00(355-420), Sat close 05:55(355)
SET @winter_forex = '{"MONDAY":{"isAlone":false,"trade":[{"start":420,"end":1440}],"price":[{"start":420,"end":1440}]},"TUESDAY":{"isAlone":false,"trade":[{"start":0,"end":355},{"start":420,"end":1440}],"price":[{"start":0,"end":355},{"start":420,"end":1440}]},"WEDNESDAY":{"isAlone":false,"trade":[{"start":0,"end":355},{"start":420,"end":1440}],"price":[{"start":0,"end":355},{"start":420,"end":1440}]},"THURSDAY":{"isAlone":false,"trade":[{"start":0,"end":355},{"start":420,"end":1440}],"price":[{"start":0,"end":355},{"start":420,"end":1440}]},"FRIDAY":{"isAlone":false,"trade":[{"start":0,"end":355},{"start":420,"end":1440}],"price":[{"start":0,"end":355},{"start":420,"end":1440}]},"SATURDAY":{"isAlone":false,"trade":[{"start":0,"end":355}],"price":[{"start":0,"end":355}]},"SUNDAY":{"isAlone":false,"trade":[{"start":0,"end":0}],"price":[{"start":0,"end":0}]}}';

-- ----------------------------------------------------------------
-- 配置 B: XAUUSD/XAGUSD (贵金属) — 休市比外汇晚 5 分钟
-- 夏(EDT): Mon 06:00(360), break 05:00-06:00(300-360), Sat close 05:00(300)
-- ----------------------------------------------------------------
SET @summer_xau = '{"MONDAY":{"isAlone":false,"trade":[{"start":360,"end":1440}],"price":[{"start":360,"end":1440}]},"TUESDAY":{"isAlone":false,"trade":[{"start":0,"end":300},{"start":360,"end":1440}],"price":[{"start":0,"end":300},{"start":360,"end":1440}]},"WEDNESDAY":{"isAlone":false,"trade":[{"start":0,"end":300},{"start":360,"end":1440}],"price":[{"start":0,"end":300},{"start":360,"end":1440}]},"THURSDAY":{"isAlone":false,"trade":[{"start":0,"end":300},{"start":360,"end":1440}],"price":[{"start":0,"end":300},{"start":360,"end":1440}]},"FRIDAY":{"isAlone":false,"trade":[{"start":0,"end":300},{"start":360,"end":1440}],"price":[{"start":0,"end":300},{"start":360,"end":1440}]},"SATURDAY":{"isAlone":false,"trade":[{"start":0,"end":300}],"price":[{"start":0,"end":300}]},"SUNDAY":{"isAlone":false,"trade":[{"start":0,"end":0}],"price":[{"start":0,"end":0}]}}';
-- 冬: Mon 07:00(420), break 06:00-07:00(360-420), Sat close 06:00(360)
SET @winter_xau = '{"MONDAY":{"isAlone":false,"trade":[{"start":420,"end":1440}],"price":[{"start":420,"end":1440}]},"TUESDAY":{"isAlone":false,"trade":[{"start":0,"end":360},{"start":420,"end":1440}],"price":[{"start":0,"end":360},{"start":420,"end":1440}]},"WEDNESDAY":{"isAlone":false,"trade":[{"start":0,"end":360},{"start":420,"end":1440}],"price":[{"start":0,"end":360},{"start":420,"end":1440}]},"THURSDAY":{"isAlone":false,"trade":[{"start":0,"end":360},{"start":420,"end":1440}],"price":[{"start":0,"end":360},{"start":420,"end":1440}]},"FRIDAY":{"isAlone":false,"trade":[{"start":0,"end":360},{"start":420,"end":1440}],"price":[{"start":0,"end":360},{"start":420,"end":1440}]},"SATURDAY":{"isAlone":false,"trade":[{"start":0,"end":360}],"price":[{"start":0,"end":360}]},"SUNDAY":{"isAlone":false,"trade":[{"start":0,"end":0}],"price":[{"start":0,"end":0}]}}';

-- ----------------------------------------------------------------
-- 配置 C: GER30 (德国DAX) — 欧洲夏/冬令时, 偏移 60 分钟
-- 夏(CEST UTC+2): Mon 06:30(390), break 03:00-06:30(180-390), Sat close 03:00(180)
-- ----------------------------------------------------------------
SET @summer_ger30 = '{"MONDAY":{"isAlone":false,"trade":[{"start":390,"end":1440}],"price":[{"start":390,"end":1440}]},"TUESDAY":{"isAlone":false,"trade":[{"start":0,"end":180},{"start":390,"end":1440}],"price":[{"start":0,"end":180},{"start":390,"end":1440}]},"WEDNESDAY":{"isAlone":false,"trade":[{"start":0,"end":180},{"start":390,"end":1440}],"price":[{"start":0,"end":180},{"start":390,"end":1440}]},"THURSDAY":{"isAlone":false,"trade":[{"start":0,"end":180},{"start":390,"end":1440}],"price":[{"start":0,"end":180},{"start":390,"end":1440}]},"FRIDAY":{"isAlone":false,"trade":[{"start":0,"end":180},{"start":390,"end":1440}],"price":[{"start":0,"end":180},{"start":390,"end":1440}]},"SATURDAY":{"isAlone":false,"trade":[{"start":0,"end":180}],"price":[{"start":0,"end":180}]},"SUNDAY":{"isAlone":false,"trade":[{"start":0,"end":0}],"price":[{"start":0,"end":0}]}}';
-- 冬(CET UTC+1): Mon 07:30(450), break 04:00-07:30(240-450), Sat close 04:00(240)
SET @winter_ger30 = '{"MONDAY":{"isAlone":false,"trade":[{"start":450,"end":1440}],"price":[{"start":450,"end":1440}]},"TUESDAY":{"isAlone":false,"trade":[{"start":0,"end":240},{"start":450,"end":1440}],"price":[{"start":0,"end":240},{"start":450,"end":1440}]},"WEDNESDAY":{"isAlone":false,"trade":[{"start":0,"end":240},{"start":450,"end":1440}],"price":[{"start":0,"end":240},{"start":450,"end":1440}]},"THURSDAY":{"isAlone":false,"trade":[{"start":0,"end":240},{"start":450,"end":1440}],"price":[{"start":0,"end":240},{"start":450,"end":1440}]},"FRIDAY":{"isAlone":false,"trade":[{"start":0,"end":240},{"start":450,"end":1440}],"price":[{"start":0,"end":240},{"start":450,"end":1440}]},"SATURDAY":{"isAlone":false,"trade":[{"start":0,"end":240}],"price":[{"start":0,"end":240}]},"SUNDAY":{"isAlone":false,"trade":[{"start":0,"end":0}],"price":[{"start":0,"end":0}]}}';

-- ----------------------------------------------------------------
-- 配置 C: UKOIL (布伦特原油) — 英国夏/冬令时, 偏移 60 分钟
-- 夏(BST UTC+1): Mon 07:15(435), break 03:55-07:15(235-435), Sat close 03:55(235)
-- ----------------------------------------------------------------
SET @summer_ukoil = '{"MONDAY":{"isAlone":false,"trade":[{"start":435,"end":1440}],"price":[{"start":435,"end":1440}]},"TUESDAY":{"isAlone":false,"trade":[{"start":0,"end":235},{"start":435,"end":1440}],"price":[{"start":0,"end":235},{"start":435,"end":1440}]},"WEDNESDAY":{"isAlone":false,"trade":[{"start":0,"end":235},{"start":435,"end":1440}],"price":[{"start":0,"end":235},{"start":435,"end":1440}]},"THURSDAY":{"isAlone":false,"trade":[{"start":0,"end":235},{"start":435,"end":1440}],"price":[{"start":0,"end":235},{"start":435,"end":1440}]},"FRIDAY":{"isAlone":false,"trade":[{"start":0,"end":235},{"start":435,"end":1440}],"price":[{"start":0,"end":235},{"start":435,"end":1440}]},"SATURDAY":{"isAlone":false,"trade":[{"start":0,"end":235}],"price":[{"start":0,"end":235}]},"SUNDAY":{"isAlone":false,"trade":[{"start":0,"end":0}],"price":[{"start":0,"end":0}]}}';
-- 冬(GMT UTC+0): Mon 08:15(495), break 04:55-08:15(295-495), Sat close 04:55(295)
SET @winter_ukoil = '{"MONDAY":{"isAlone":false,"trade":[{"start":495,"end":1440}],"price":[{"start":495,"end":1440}]},"TUESDAY":{"isAlone":false,"trade":[{"start":0,"end":295},{"start":495,"end":1440}],"price":[{"start":0,"end":295},{"start":495,"end":1440}]},"WEDNESDAY":{"isAlone":false,"trade":[{"start":0,"end":295},{"start":495,"end":1440}],"price":[{"start":0,"end":295},{"start":495,"end":1440}]},"THURSDAY":{"isAlone":false,"trade":[{"start":0,"end":295},{"start":495,"end":1440}],"price":[{"start":0,"end":295},{"start":495,"end":1440}]},"FRIDAY":{"isAlone":false,"trade":[{"start":0,"end":295},{"start":495,"end":1440}],"price":[{"start":0,"end":295},{"start":495,"end":1440}]},"SATURDAY":{"isAlone":false,"trade":[{"start":0,"end":295}],"price":[{"start":0,"end":295}]},"SUNDAY":{"isAlone":false,"trade":[{"start":0,"end":0}],"price":[{"start":0,"end":0}]}}';

-- ================================================================
-- ★ 执行更新 (DST 联动品种)
-- ================================================================

-- Group A: 外汇(20) + USOIL(1) + 美国指数(4) = 25 个品种
UPDATE trade_symbol_conf
SET trade_time_conf = IF(@dst_mode = 'summer', @summer_forex, @winter_forex)
WHERE id IN (
    -- classify=30 外汇 (20 个)
    1826086614856679426,  -- EURUSD
    1826155171351150593,  -- EURJPY
    1826157145509380097,  -- USDHKD
    1826158186019733505,  -- USDJPY
    1848202215108427778,  -- GBPUSD
    1848203572343259138,  -- USDCHF
    1848205182507204609,  -- AUDUSD
    1848240263338704898,  -- NZDUSD
    1848241829919637505,  -- USDCAD
    1848243191604625409,  -- EURCHF
    1848244283079966721,  -- EURGBP
    1848245392796336130,  -- EURAUD
    1848246493629169666,  -- GBPJPY
    1848247517404250113,  -- GBPCHF
    1848248759828398081,  -- GBPAUD
    1848249787328020482,  -- AUDJPY
    1848250648477351937,  -- AUDNZD
    1848251545341181954,  -- NZDJPY
    1848252489248325634,  -- CADJPY
    1848254623993872385,  -- USDCNH
    -- classify=20 商品 (1 个, 纽约时区)
    1848266957059571714,  -- USOIL
    -- classify=40 指数 (4 个, 纽约时区联动)
    1848256041576349697,  -- NAS100
    1848257273103695874,  -- US30
    1848258587187527681,  -- US500
    1848259874255847425   -- JPN225
);
SELECT CONCAT('Group A 外汇/商品/指数 (', @dst_mode, '): ', ROW_COUNT(), ' 行已更新') AS result;

-- Group B: 贵金属 XAUUSD + XAGUSD (2 个品种)
UPDATE trade_symbol_conf
SET trade_time_conf = IF(@dst_mode = 'summer', @summer_xau, @winter_xau)
WHERE id IN (
    1826091811821633538,  -- XAUUSD
    1848266007100047361   -- XAGUSD
);
SELECT CONCAT('Group B 贵金属 XAU/XAG (', @dst_mode, '): ', ROW_COUNT(), ' 行已更新') AS result;

-- Group C: GER30 + UKOIL (欧洲/英国DST, 注意 @eu_dst_mode 独立于 @dst_mode)
UPDATE trade_symbol_conf
SET trade_time_conf = IF(@eu_dst_mode = 'summer', @summer_ger30, @winter_ger30)
WHERE id = 1848264644198711297;  -- GER30
SELECT CONCAT('Group C GER30 (', @eu_dst_mode, '): ', ROW_COUNT(), ' 行已更新') AS result;

UPDATE trade_symbol_conf
SET trade_time_conf = IF(@eu_dst_mode = 'summer', @summer_ukoil, @winter_ukoil)
WHERE id = 1848268005589434370;  -- UKOIL
SELECT CONCAT('Group C UKOIL (', @eu_dst_mode, '): ', ROW_COUNT(), ' 行已更新') AS result;

-- ================================================================
-- ◆ 静态品种 (无DST, 不在此脚本更新)
-- ================================================================
-- classify=40 指数 (2 个, 所在市场无夏令时):
--   1848263587624173570  CHA50   (中国A50, 北京时间固定, 无DST)
--                                当前: mon=540(09:00), 09:00-16:30 + 17:00-24:00
--   1826141122609594369  HK50    (恒生指数, 香港时间固定, 无DST)
--                                当前: mon=555(09:15), 多时段
--
-- classify=10 加密货币 (5 个, 7x24 全天交易, 无需DST切换):
--   1826137317474091010  BTC    (全天 0-1440)
--   1848272793458753538  ETH    (全天 0-1440)
--   1848273837223886850  LTC    (全天 0-1440)
--   1848278121499901954  DOGE   (全天 0-1440)
--   1826147262265344001  SOL    (全天 0-1440)

-- ================================================================
-- 验证结果 (DST 联动 29 个品种)
-- ================================================================
SELECT
    ts.classify,
    ts.symbol,
    JSON_EXTRACT(tsc.trade_time_conf, '$.MONDAY.trade[0].start')   AS mon_open,
    JSON_EXTRACT(tsc.trade_time_conf, '$.TUESDAY.trade[0].end')    AS break_close,
    JSON_EXTRACT(tsc.trade_time_conf, '$.TUESDAY.trade[1].start')  AS break_reopen,
    JSON_EXTRACT(tsc.trade_time_conf, '$.SATURDAY.trade[0].end')   AS sat_close,
    JSON_EXTRACT(tsc.trade_time_conf, '$.SUNDAY.trade[0].end')     AS sun_close
FROM trade_symbols ts
JOIN trade_symbol_conf tsc ON ts.symbol_conf_id = tsc.id
WHERE tsc.id IN (
    -- Group A (25 个, @dst_mode)
    1826086614856679426, 1826155171351150593, 1826157145509380097,
    1826158186019733505, 1848202215108427778, 1848203572343259138,
    1848205182507204609, 1848240263338704898, 1848241829919637505,
    1848243191604625409, 1848244283079966721, 1848245392796336130,
    1848246493629169666, 1848247517404250113, 1848248759828398081,
    1848249787328020482, 1848250648477351937, 1848251545341181954,
    1848252489248325634, 1848254623993872385, 1848266957059571714,
    1848256041576349697, 1848257273103695874, 1848258587187527681,
    1848259874255847425,
    -- Group B (2 个, @dst_mode)
    1826091811821633538, 1848266007100047361,
    -- Group C (2 个, @eu_dst_mode)
    1848264644198711297, 1848268005589434370
)
ORDER BY ts.classify, ts.symbol;
-- [A] 美国夏令时: mon=360, break_close=295(A)/300(B), sat_close=295(A)/300(B)
-- [A] 美国冬令时: mon=420, break_close=355(A)/360(B), sat_close=355(A)/360(B)
-- [C] 欧洲夏令时: GER30 mon=390/break_close=180, UKOIL mon=435/break_close=235
-- [C] 欧洲冬令时: GER30 mon=450/break_close=240, UKOIL mon=495/break_close=295
