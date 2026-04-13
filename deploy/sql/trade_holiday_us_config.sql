-- ============================================================
-- VTS 美国主要节假日 trade_holiday 配置说明
-- ============================================================
-- 表：trade_holiday
-- 字段说明：
--   start_time   : 假期开始时间（GMT+8）
--   end_time     : 假期结束时间（GMT+8）
--   describe_info: 说明
--   symbols      : 受影响的交易品种，逗号分隔；支持路径通配符 *
--                  例：XAUUSD,XAGUSD 或 Forex/* (匹配 Forex 分组下全部品种)
--   status       : 1=启用 0=禁用
--   repeat_year  : 1=每年同月日重复  0=仅当年有效
--   is_deleted   : 0
--
-- 注意事项：
--   1. 时间均以 MT5 服务器时间 GMT+8 为准。
--   2. 全日休市：start_time 设为当日常规开市时间，end_time 设为次日常规开市时间。
--      美国夏令时常规开市：06:10（周一）/ 06:05（周二~周五）
--      美国冬令时常规开市：07:10（周一）/ 07:05（周二~周五）
--   3. 提前收市不在 holiday 表中配置，需在后台「交易时间」页面手动临时调整当日收市时间。
--   4. 可移动节假日（MLK Day / Memorial Day / Labor Day / Thanksgiving / Easter）
--      每年日期不同，repeat_year=0，每年需新增一条记录。
--   5. 圣诞节为固定日期（12月25日），repeat_year=1 可每年复用，无需每年新增。
--   6. 执行后需清除 Redis 假期缓存并重载：
--        docker exec -i vts-redis redis-cli -a blade KEYS "trade:holiday:*" \
--          | grep -v Warning \
--          | xargs -r docker exec -i vts-redis redis-cli -a blade DEL
--      或调用接口：POST /tradeCore/holiday/clearOrUpdate
-- ============================================================


-- ============================================================
-- 一、马丁路德金纪念日（Martin Luther King Jr. Day）
-- ============================================================
-- 规律：每年1月第3个周一
-- 受影响产品（依据 2026-01-15 官网公告）：
--   全日休市：美国股票（US Stocks）
--   提前收市（非 holiday 表，需手动调整）：
--     XAUUSD/XAGUSD → 翌日 03:30 收市
--     NAS100/US30/US500/JPN225 → 翌日 02:00 收市
--     UKOIL/USOIL → 翌日 03:15 收市
-- ============================================================

-- 2026-01-19（周一）
INSERT INTO trade_holiday (start_time, end_time, describe_info, symbols, status, repeat_year, is_deleted)
VALUES ('2026-01-19 22:30:00', '2026-01-20 22:30:00',
        '马丁路德金纪念日 2026 - 美国股票全日休市',
        'US.Stocks/*',
        '1', 0, 0);

-- 2027-01-18（周一）
INSERT INTO trade_holiday (start_time, end_time, describe_info, symbols, status, repeat_year, is_deleted)
VALUES ('2027-01-18 22:30:00', '2027-01-19 22:30:00',
        '马丁路德金纪念日 2027 - 美国股票全日休市',
        'US.Stocks/*',
        '1', 0, 0);


-- ============================================================
-- 二、美国阵亡将士纪念日（Memorial Day）
-- ============================================================
-- 规律：每年5月最后一个周一
-- 受影响产品（依据 2025-05-22 官网公告）：
--   全日休市：美国股票（US Stocks）
--   提前收市（非 holiday 表，需手动调整）：
--     XAUUSD/XAGUSD → 翌日 02:30 收市
--     NAS100/US30/US500/JPN225 → 翌日 01:00 收市
--     UKOIL/USOIL → 翌日 01:15 收市
-- ============================================================

-- 2026-05-25（周一）
INSERT INTO trade_holiday (start_time, end_time, describe_info, symbols, status, repeat_year, is_deleted)
VALUES ('2026-05-25 22:30:00', '2026-05-26 22:30:00',
        '阵亡将士纪念日 2026 - 美国股票全日休市',
        'US.Stocks/*',
        '1', 0, 0);

-- 2027-05-31（周一）
INSERT INTO trade_holiday (start_time, end_time, describe_info, symbols, status, repeat_year, is_deleted)
VALUES ('2027-05-31 22:30:00', '2027-06-01 22:30:00',
        '阵亡将士纪念日 2027 - 美国股票全日休市',
        'US.Stocks/*',
        '1', 0, 0);


-- ============================================================
-- 三、美国复活节（Good Friday）
-- ============================================================
-- 规律：复活节前一个周五（日期每年不同）
-- 受影响产品（依据 2026-04-01 官网公告）：
--   全日休市：XAUUSD, XAGUSD, USOIL, NAS100, US30, US500, GER30, 美国股票
--   提前收市（非 holiday 表）：
--     NAS100/US30/US500/CHA50 → 当日 21:15 收市
--   正常交易：外汇, UKOIL, 加密货币
-- ============================================================

-- 2026-04-03（周五）- 已过，仅供参考格式
-- INSERT INTO trade_holiday (start_time, end_time, describe_info, symbols, status, repeat_year, is_deleted)
-- VALUES ('2026-04-03 06:10:00', '2026-04-06 06:10:00',
--         '复活节 Good Friday 2026 - 全日休市品种',
--         'XAUUSD,XAGUSD,USOIL,NAS100,US30,US500,GER30,US.Stocks/*',
--         '1', 0, 0);

-- 2027-03-26（周五）
INSERT INTO trade_holiday (start_time, end_time, describe_info, symbols, status, repeat_year, is_deleted)
VALUES ('2027-03-26 06:10:00', '2027-03-29 06:10:00',
        '复活节 Good Friday 2027 - 全日休市品种',
        'XAUUSD,XAGUSD,USOIL,NAS100,US30,US500,GER30,US.Stocks/*',
        '1', 0, 0);


-- ============================================================
-- 四、美国感恩节（Thanksgiving Day）
-- ============================================================
-- 规律：每年11月第4个周四
-- 受影响产品（依据 2025-11-24 官网公告）：
--   全日休市：美国股票（11月27日周四）
--   提前收市（非 holiday 表，需手动调整）：
--     NAS100/US30/US500/JPN225 → 翌日 02:00 收市（周四当晚）
--     XAUUSD/XAGUSD → 翌日 03:30 收市
--     UKOIL/USOIL → 翌日 02:15 收市
--   周五（次日）：大部分产品提前收市约 1-2 小时
-- ============================================================

-- 2026-11-26（周四）
INSERT INTO trade_holiday (start_time, end_time, describe_info, symbols, status, repeat_year, is_deleted)
VALUES ('2026-11-26 22:30:00', '2026-11-27 22:30:00',
        '感恩节 Thanksgiving 2026 - 美国股票全日休市',
        'US.Stocks/*',
        '1', 0, 0);

-- 2027-11-25（周四）
INSERT INTO trade_holiday (start_time, end_time, describe_info, symbols, status, repeat_year, is_deleted)
VALUES ('2027-11-25 22:30:00', '2027-11-26 22:30:00',
        '感恩节 Thanksgiving 2027 - 美国股票全日休市',
        'US.Stocks/*',
        '1', 0, 0);


-- ============================================================
-- 五、美国劳动节（Labor Day）
-- ============================================================
-- 规律：每年9月第1个周一
-- 受影响产品（依据 2025-08-28 官网公告）：
--   全日休市：美国股票
--   提前收市（非 holiday 表，需手动调整）：
--     NAS100/US30/US500/JPN225 → 翌日 01:00 收市
--     XAUUSD/XAGUSD → 翌日 02:30 收市
--     UKOIL/USOIL → 翌日 02:15 收市
--     CHA50 → 翌日 04:00 收市
-- ============================================================

-- 2026-09-07（周一）
INSERT INTO trade_holiday (start_time, end_time, describe_info, symbols, status, repeat_year, is_deleted)
VALUES ('2026-09-07 22:30:00', '2026-09-08 22:30:00',
        '美国劳动节 Labor Day 2026 - 美国股票全日休市',
        'US.Stocks/*',
        '1', 0, 0);

-- 2027-09-06（周一）
INSERT INTO trade_holiday (start_time, end_time, describe_info, symbols, status, repeat_year, is_deleted)
VALUES ('2027-09-06 22:30:00', '2027-09-07 22:30:00',
        '美国劳动节 Labor Day 2027 - 美国股票全日休市',
        'US.Stocks/*',
        '1', 0, 0);


-- ============================================================
-- 六、圣诞节（Christmas Day）
-- ============================================================
-- 固定日期：每年 12月25日
-- 受影响产品（依据 2025-12-22 官网公告）：
--   全日休市：XAUUSD, XAGUSD, USOIL, UKOIL, NAS100, US30, US500, GER30, 美国股票
--   提前收市（12月24日，非 holiday 表）：
--     XAUUSD/XAGUSD/USOIL/UKOIL → 翌日 02:30 收市
--     NAS100/US30/US500/JPN225/CHA50 → 翌日 02:15 收市
--     美国股票 → 翌日 02:00 收市
--   正常：外汇、加密货币
-- repeat_year=1：固定日期，每年复用
-- ============================================================

-- 圣诞节全日休市（repeat_year=1 每年有效，12月25日固定不跨年，安全）
-- ⚠️ 同样需要确认 US.Stocks/* 通配符是否与实际 symbol_path 匹配
INSERT INTO trade_holiday (start_time, end_time, describe_info, symbols, status, repeat_year, is_deleted)
VALUES ('2025-12-25 06:10:00', '2025-12-26 06:10:00',
        '圣诞节 Christmas Day - XAUUSD/XAGUSD/USOIL/UKOIL/指数/美股 全日休市（每年重复）',
        'XAUUSD,XAGUSD,USOIL,UKOIL,NAS100,US30,US500,GER30,US.Stocks/*',
        '1', 1, 0);
-- 注：repeat_year=1 时系统自动以当年年份替换，12月25日不跨年，逻辑正常


-- ============================================================
-- 七、元旦（New Year's Day）
-- ============================================================
-- 固定日期：每年 1月1日，repeat_year=1 每年复用
-- 受影响产品（依据 2025-12-26 官网公告）：
--   全日休市：外汇, XAUUSD, XAGUSD, USOIL, NAS100, US30, US500, JPN225, CHA50, CHINA300, 美国股票
--   提前收市（12月31日，非 holiday 表）：
--     UKOIL → 翌日 03:30 收市
--     HK50  → 当日 12:00 收市
--   全日休市：GER30（12月31日及1月1日两天均休）
--   正常：加密货币
-- ============================================================

-- ⚠️ 注意：symbols 多品种逗号配置仅在各品种 symbol_path 无分组前缀时有效。
--   若品种有分组层级（如 Metal/XAUUSD），拆分后 LIKE 'XAUUSD' 将不匹配。
--   建议先执行以下 SQL 确认实际路径，再决定用 具名符号 还是 通配路径：
--     SELECT symbol, symbol_path FROM view_symbol_path
--     WHERE symbol IN ('XAUUSD','XAGUSD','USOIL','UKOIL','NAS100','US30','US500','JPN225','CHA50','CHINA300','EURUSD')
--     LIMIT 20;
--
--   若路径形如 Forex/EURUSD，则 Forex/* 通配可用；
--   若路径形如 Metal/XAUUSD，则应改为 Metal/*  或 */XAUUSD。

-- 元旦 2026 — 每年日期固定（1月1日），但跨年场景 repeat_year=1 有逻辑风险，建议 repeat_year=0 逐年维护

-- 元旦 2026 — XAUUSD/XAGUSD/USOIL/指数/美股 全日休市（冬令时开市 07:10）
-- ⚠️ 请将 symbols 中的品种名替换为对应的 symbol_path 通配符（查询见上方注释）
INSERT INTO trade_holiday (start_time, end_time, describe_info, symbols, status, repeat_year, is_deleted)
VALUES ('2026-01-01 07:10:00', '2026-01-02 07:10:00',
        '元旦 New Year''s Day 2026 - XAUUSD/XAGUSD/USOIL/指数/美股全日休市',
        'XAUUSD,XAGUSD,USOIL,NAS100,US30,US500,JPN225,CHA50,CHINA300,US.Stocks/*',
        '1', 0, 0);

-- 元旦 2026 — 外汇全日休市
INSERT INTO trade_holiday (start_time, end_time, describe_info, symbols, status, repeat_year, is_deleted)
VALUES ('2026-01-01 07:10:00', '2026-01-02 07:10:00',
        '元旦 New Year''s Day 2026 - 外汇全日休市',
        'Forex/*',
        '1', 0, 0);

-- 元旦 2026 — GER30 12月31日+1月1日两天休市
-- ⚠️ 跨年不能用 repeat_year=1（代码会将两个时间都替换为同年，导致排序错乱）
INSERT INTO trade_holiday (start_time, end_time, describe_info, symbols, status, repeat_year, is_deleted)
VALUES ('2025-12-31 08:30:00', '2026-01-02 08:30:00',
        '元旦前后 GER30 休市（12/31 全天 + 1/1 全天）2026',
        'GER30',
        '1', 0, 0);

-- 元旦 2027 — 同上，每年需手动新增
-- INSERT INTO trade_holiday (start_time, end_time, describe_info, symbols, status, repeat_year, is_deleted)
-- VALUES ('2027-01-01 07:10:00', '2027-01-02 07:10:00', '元旦 2027 - XAUUSD/XAGUSD/USOIL/指数/美股', 'XAUUSD,XAGUSD,USOIL,NAS100,US30,US500,JPN225,CHA50,CHINA300,US.Stocks/*', '1', 0, 0);
-- INSERT INTO trade_holiday (start_time, end_time, describe_info, symbols, status, repeat_year, is_deleted)
-- VALUES ('2027-01-01 07:10:00', '2027-01-02 07:10:00', '元旦 2027 - 外汇', 'Forex/*', '1', 0, 0);
-- INSERT INTO trade_holiday (start_time, end_time, describe_info, symbols, status, repeat_year, is_deleted)
-- VALUES ('2026-12-31 08:30:00', '2027-01-02 08:30:00', '元旦前后 GER30 休市 2027', 'GER30', '1', 0, 0);


-- ============================================================
-- 八、夏/冬令时切换 — 操作说明（不使用 trade_holiday 表）
-- ============================================================
-- ⚠️ 夏/冬令时切换【不影响交易日历（trade_holiday）】，
--    而是调整各品种的开收市时间段（trade_symbol_conf.trade_time_conf）。
--    专用脚本：deploy/sql/forex_trading_hours_dst_fix.sql
--
-- 切换步骤（每次夏/冬令时切换时执行）：
--   1. 编辑 forex_trading_hours_dst_fix.sql 顶部变量：
--        SET @dst_mode    = 'summer'; -- 美国：'summer'(EDT) 或 'winter'(EST)
--        SET @eu_dst_mode = 'summer'; -- 欧洲/英国：'summer'(CEST/BST) 或 'winter'(CET/GMT)
--
--   2. 执行脚本：
--        docker exec -i vts-mysql mysql -uroot -proot bladex \
--          < deploy/sql/forex_trading_hours_dst_fix.sql
--
--   3. 清除 Redis 行情配置缓存并重启 trade-core（必须）：
--        docker exec vts-redis redis-cli -a blade DEL \
--          "market:symbol:conf" "trade:group-symbol:conf"
--        docker restart trade-core
--
-- 涉及品种分组及时间偏移（GMT+8）：
--
--   Group A — 美国 EDT/EST（@dst_mode）
--     品种：外汇20对, USOIL, NAS100, US30, US500, JPN225, XAUUSD, XAGUSD（共27个）
--     周一开市：夏令 06:10 → 冬令 07:10
--     周中停市：夏令 04:55-06:05 → 冬令 05:55-07:05
--
--   Group B — 美国 EDT/EST（@dst_mode）
--     品种：XAUUSD, XAGUSD（贵金属，与 Group A 差异在 break 窗口1分钟）
--     周一开市：夏令 06:10 → 冬令 07:10
--     周中停市：夏令 05:00-06:10 → 冬令 06:00-07:10
--
--   Group C — 欧洲/英国（@eu_dst_mode，独立于美国）
--     GER30：夏令开市 06:30 → 冬令 07:30（CEST/CET）
--     UKOIL：夏令开市 07:15 → 冬令 08:15（BST/GMT）
--
--   不受 DST 影响（无需切换）：
--     CHA50, HK50, CHINA300（中国/港，不实行夏令时）
--     BTC, ETH, LTC, DOGE, SOL（24/7 加密货币）
--
-- 切换日历（以下为已知最近日期）：
--   2026-10-25  欧洲/英国切冬令（SET @eu_dst_mode = 'winter'）
--   2026-11-01  美国切冬令（SET @dst_mode = 'winter'）
--   2027-03-14  美国切夏令（SET @dst_mode = 'summer'）
--   2027-03-28  欧洲/英国切夏令（SET @eu_dst_mode = 'summer'）
-- ============================================================


-- ============================================================
-- 执行后刷新 Redis 假期缓存
-- ============================================================
-- 方式一：命令行
--   docker exec -i vts-redis redis-cli -a blade KEYS "trade:holiday:*" \
--     | grep -v Warning \
--     | xargs -r docker exec -i vts-redis redis-cli -a blade DEL
--
-- 方式二：调用后台接口
--   POST /tradeCore/holiday/clearOrUpdate


-- ============================================================
-- 附：提前收市调整方式（不使用 holiday 表）
-- ============================================================
-- 对于"提前收市"的场景（如 XAUUSD 于假日翌日 03:30 收市），
-- 需在假日前从后台「交易品种配置 → 交易时间」手动临时调整当日/次日收市时间，
-- 假日结束后再恢复原始时间配置。
-- 或者插入 holiday 记录覆盖该品种在提前收市到正常开市之间的时段，例：
--
-- INSERT INTO trade_holiday (start_time, end_time, describe_info, symbols, status, repeat_year, is_deleted)
-- VALUES ('2026-01-20 02:00:00', '2026-01-20 07:05:00',
--         'MLK Day 2026 - NAS100/US30/US500 翌日提前收市窗口',
--         'NAS100,US30,US500,JPN225',
--         '1', 0, 0);
-- （时间含义：从 02:00 关盘 到 07:05 正常重新开市）
