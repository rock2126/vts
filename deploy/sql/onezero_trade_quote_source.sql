-- ============================================================
-- OneZero Trade FIX 行情源配置脚本
-- 日期: 2026-07-28
-- 说明: 新增 OneZero UAT Trade FIX 行情源，用于 A-Book 飞单对冲
--       port 10320 (Trade)，密码与 Quote 相同
-- ============================================================

-- 1. 插入 Trade FIX 行情源记录
INSERT INTO `bladex`.`market_quote_source`
  (`name`, `code`, `quote_source_type`, `connect_status`, `conf_info`, `status`, `sort`, `remark`, `is_deleted`, `create_time`)
VALUES (
  'OneZero交易源',
  'onezero5',
  'onezero',
  '20',
  '{"ssl":"Y","host":"taker-conformance-uat.onezero.com","port":10320,"password":"8MthBADRzr","username":"Decode_UAT_T","resetOnLogon":"Y","senderCompId":"Decode_UAT_T","targetCompId":"Onezero_UAT_T"}',
  '1',
  5,
  'OneZero UAT Trade FIX — A-Book 飞单对冲 35=D',
  0,
  NOW()
);

-- 确认插入结果
SELECT id, name, code, quote_source_type, status, connect_status, conf_info
FROM `bladex`.`market_quote_source`
WHERE code = 'onezero5';

-- ============================================================
-- 2. 配置 A-Book 账户组（按需执行）
--    先查询当前账户组列表，确认 id
-- ============================================================

-- 查看账户组
-- SELECT id, name, book_type, hedge_source_code FROM `bladex`.`trade_account_group`;

-- 设置指定账户组为 A-Book，使用 onezero5 对冲
-- UPDATE `bladex`.`trade_account_group`
-- SET book_type = 'A', hedge_source_code = 'onezero5'
-- WHERE id = 1;   -- ← 替换为实际 id

-- ============================================================
-- 3. 验证 A-Book 订单是否正常路由（执行后检查）
-- ============================================================
-- SELECT id, lp_order_id, lp_name, hedge_status, lp_exec_price
-- FROM `bladex`.`trade_orders`
-- ORDER BY create_time DESC
-- LIMIT 10;
