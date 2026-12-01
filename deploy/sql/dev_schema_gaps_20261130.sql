-- 修复当前实体与旧开发库之间的缺列；只做增量DDL，不修改已有订单和账户资金。
SET @ddl = IF(EXISTS(SELECT 1 FROM information_schema.columns WHERE table_schema=DATABASE() AND table_name='payment_deposit_order' AND column_name='channel_reveal_name'),
 'SELECT 1', 'ALTER TABLE payment_deposit_order ADD COLUMN channel_reveal_name VARCHAR(255) DEFAULT NULL');
PREPARE schema_patch FROM @ddl; EXECUTE schema_patch; DEALLOCATE PREPARE schema_patch;
SET @ddl = IF(EXISTS(SELECT 1 FROM information_schema.columns WHERE table_schema=DATABASE() AND table_name='operation_stat_user' AND column_name='trading_volume'),
 'SELECT 1', 'ALTER TABLE operation_stat_user ADD COLUMN trading_volume DECIMAL(24,8) DEFAULT 0');
PREPARE schema_patch FROM @ddl; EXECUTE schema_patch; DEALLOCATE PREPARE schema_patch;
SET @ddl = IF(EXISTS(SELECT 1 FROM information_schema.columns WHERE table_schema=DATABASE() AND table_name='operation_stat_user' AND column_name='total_withdraw_back'),
 'SELECT 1', 'ALTER TABLE operation_stat_user ADD COLUMN total_withdraw_back DECIMAL(24,8) DEFAULT 0');
PREPARE schema_patch FROM @ddl; EXECUTE schema_patch; DEALLOCATE PREPARE schema_patch;
