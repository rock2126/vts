-- A-Book schema migration. Safe to rerun on fresh or partially migrated databases.
-- Existing configuration and order data are preserved.
DROP PROCEDURE IF EXISTS vts_abook_hedge_migration;
DELIMITER //
CREATE PROCEDURE vts_abook_hedge_migration()
BEGIN
  IF NOT EXISTS (SELECT 1 FROM information_schema.columns WHERE table_schema=DATABASE() AND table_name='trade_account_group' AND column_name='book_type') THEN
    ALTER TABLE `trade_account_group` ADD COLUMN `book_type` VARCHAR(1)   DEFAULT 'B'    COMMENT 'A/B-Book 类型: B=内部成交 A=飞单对冲' AFTER `is_deleted`;
  END IF;
  IF NOT EXISTS (SELECT 1 FROM information_schema.columns WHERE table_schema=DATABASE() AND table_name='trade_account_group' AND column_name='hedge_datasource') THEN
    ALTER TABLE `trade_account_group` ADD COLUMN `hedge_datasource` VARCHAR(32)  DEFAULT NULL   COMMENT 'LP 数据源编码（A-Book时有效，如 oz1）' AFTER `book_type`;
  END IF;
  IF NOT EXISTS (SELECT 1 FROM information_schema.columns WHERE table_schema=DATABASE() AND table_name='trade_symbols' AND column_name='book_type') THEN
    ALTER TABLE `trade_symbols` ADD COLUMN `book_type` VARCHAR(20)   DEFAULT NULL  COMMENT 'Book类型 A_BOOK/B_BOOK（null=继承账户组）' AFTER `is_deleted`;
  END IF;
  IF NOT EXISTS (SELECT 1 FROM information_schema.columns WHERE table_schema=DATABASE() AND table_name='trade_symbols' AND column_name='hedge_datasource') THEN
    ALTER TABLE `trade_symbols` ADD COLUMN `hedge_datasource` VARCHAR(100)  DEFAULT NULL  COMMENT '对冲数据源编码（null=继承账户组）'        AFTER `book_type`;
  END IF;
  IF NOT EXISTS (SELECT 1 FROM information_schema.columns WHERE table_schema=DATABASE() AND table_name='trade_orders' AND column_name='lp_order_id') THEN
    ALTER TABLE `trade_orders` ADD COLUMN `lp_order_id` VARCHAR(64)     DEFAULT NULL  COMMENT 'LP 分配订单 ID（FIX Tag 37）' AFTER `finish_time`;
  END IF;
  IF NOT EXISTS (SELECT 1 FROM information_schema.columns WHERE table_schema=DATABASE() AND table_name='trade_orders' AND column_name='lp_name') THEN
    ALTER TABLE `trade_orders` ADD COLUMN `lp_name` VARCHAR(32)     DEFAULT NULL  COMMENT 'LP 名称（如 ONEZERO）'        AFTER `lp_order_id`;
  END IF;
  IF NOT EXISTS (SELECT 1 FROM information_schema.columns WHERE table_schema=DATABASE() AND table_name='trade_orders' AND column_name='hedge_status') THEN
    ALTER TABLE `trade_orders` ADD COLUMN `hedge_status` TINYINT         DEFAULT 0     COMMENT '对冲状态: 0=未对冲 1=已发送 2=成交 3=拒绝 4=部分成交' AFTER `lp_name`;
  END IF;
  IF NOT EXISTS (SELECT 1 FROM information_schema.columns WHERE table_schema=DATABASE() AND table_name='trade_orders' AND column_name='lp_exec_price') THEN
    ALTER TABLE `trade_orders` ADD COLUMN `lp_exec_price` DECIMAL(20, 6)  DEFAULT NULL  COMMENT 'LP 成交价格（FIX Tag 31）'    AFTER `hedge_status`;
  END IF;
  IF NOT EXISTS (SELECT 1 FROM information_schema.columns WHERE table_schema=DATABASE() AND table_name='trade_orders' AND column_name='lp_response') THEN
    ALTER TABLE `trade_orders` ADD COLUMN `lp_response` TEXT            DEFAULT NULL  COMMENT 'LP 原始回报 JSON'              AFTER `lp_exec_price`;
  END IF;
END//
DELIMITER ;
CALL vts_abook_hedge_migration();
DROP PROCEDURE vts_abook_hedge_migration;
