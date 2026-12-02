USE bladex;

CREATE TABLE IF NOT EXISTS activity_first_deposit_credit (
    money_record_id BIGINT NOT NULL PRIMARY KEY,
    activity_order_no VARCHAR(64) NOT NULL,
    INDEX idx_first_deposit_credit_order (activity_order_no)
) ENGINE=InnoDB;

SET @ddl = IF(EXISTS(SELECT 1 FROM information_schema.columns
    WHERE table_schema = DATABASE() AND table_name = 'activity_first_deposit_order_detail' AND column_name = 'close_order_id'),
    'SELECT 1', 'ALTER TABLE activity_first_deposit_order_detail ADD COLUMN close_order_id BIGINT NULL');
PREPARE stmt FROM @ddl;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @ddl = IF(EXISTS(SELECT 1 FROM information_schema.statistics
    WHERE table_schema = DATABASE() AND table_name = 'activity_first_deposit_order_detail' AND index_name = 'uk_first_deposit_close_order'),
    'SELECT 1', 'ALTER TABLE activity_first_deposit_order_detail ADD UNIQUE INDEX uk_first_deposit_close_order (close_order_id)');
PREPARE stmt FROM @ddl;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;
