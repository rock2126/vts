-- ============================================================
-- A-Book 飞单功能 SQL 迁移脚本
-- 日期: 2026-04-10
-- 说明: 新增账户组 A/B-Book 配置字段 + 订单 LP 对冲字段
-- ============================================================

-- 1. trade_account_group: 新增 book_type + hedge_datasource
ALTER TABLE `bladex`.`trade_account_group`
  ADD COLUMN `book_type`        VARCHAR(1)   DEFAULT 'B'    COMMENT 'A/B-Book 类型: B=内部成交 A=飞单对冲' AFTER `is_deleted`,
  ADD COLUMN `hedge_datasource` VARCHAR(32)  DEFAULT NULL   COMMENT 'LP 数据源编码（A-Book时有效，如 oz1）' AFTER `book_type`;

-- 2. trade_symbols: 新增品种级别 book_type + hedge_datasource（null=继承账户组配置）
ALTER TABLE `bladex`.`trade_symbols`
  ADD COLUMN `book_type`        VARCHAR(20)   DEFAULT NULL  COMMENT 'Book类型 A_BOOK/B_BOOK（null=继承账户组）' AFTER `is_deleted`,
  ADD COLUMN `hedge_datasource` VARCHAR(100)  DEFAULT NULL  COMMENT '对冲数据源编码（null=继承账户组）'        AFTER `book_type`;

-- 3. trade_orders: 新增 LP 对冲字段
ALTER TABLE `bladex`.`trade_orders`
  ADD COLUMN `lp_order_id`   VARCHAR(64)     DEFAULT NULL  COMMENT 'LP 分配订单 ID（FIX Tag 37）' AFTER `finish_time`,
  ADD COLUMN `lp_name`       VARCHAR(32)     DEFAULT NULL  COMMENT 'LP 名称（如 ONEZERO）'        AFTER `lp_order_id`,
  ADD COLUMN `hedge_status`  TINYINT         DEFAULT 0     COMMENT '对冲状态: 0=未对冲 1=已发送 2=成交 3=拒绝 4=部分成交' AFTER `lp_name`,
  ADD COLUMN `lp_exec_price` DECIMAL(20, 6)  DEFAULT NULL  COMMENT 'LP 成交价格（FIX Tag 31）'    AFTER `hedge_status`,
  ADD COLUMN `lp_response`   TEXT            DEFAULT NULL  COMMENT 'LP 原始回报 JSON'              AFTER `lp_exec_price`;
