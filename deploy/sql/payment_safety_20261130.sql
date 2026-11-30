-- Apply before deploying trade-core and trade-payment. No credentials, rates, or money are changed.
CREATE TABLE IF NOT EXISTS trade_payment_posting (
  order_no varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL,
  operation_type varchar(16) NOT NULL,
  account_id bigint NOT NULL,
  amount decimal(24,8) NOT NULL,
  completed tinyint NOT NULL DEFAULT 0,
  create_time timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (order_no, operation_type)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='支付资金操作幂等凭据，与余额变更同事务';

CREATE TABLE IF NOT EXISTS payment_deposit_receipt (
  receipt_key char(64) CHARACTER SET ascii COLLATE ascii_bin NOT NULL,
  order_no varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL,
  create_time timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (receipt_key)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='链上入金交易与业务订单绑定';

DROP PROCEDURE IF EXISTS vts_payment_safety_20261130;
DELIMITER //
CREATE PROCEDURE vts_payment_safety_20261130()
BEGIN
  IF NOT EXISTS (SELECT 1 FROM information_schema.columns WHERE table_schema=DATABASE() AND table_name='payment_recharge_address' AND column_name='wallet_id') THEN
    ALTER TABLE payment_recharge_address ADD wallet_id varchar(255) DEFAULT NULL COMMENT 'Cregis项目和链标识，不存储API Key';
  END IF;
  IF NOT EXISTS (SELECT 1 FROM information_schema.columns WHERE table_schema=DATABASE() AND table_name='payment_recharge_address' AND column_name='trade_account_id') THEN
    ALTER TABLE payment_recharge_address ADD trade_account_id bigint DEFAULT NULL COMMENT '地址永久绑定的交易账户';
  END IF;
  IF NOT EXISTS (SELECT 1 FROM information_schema.columns WHERE table_schema=DATABASE() AND table_name='payment_callback_log' AND column_name='event_key') THEN
    ALTER TABLE payment_callback_log ADD event_key char(64) CHARACTER SET ascii COLLATE ascii_bin DEFAULT NULL,
      ADD UNIQUE KEY uk_callback_event (event_key);
  END IF;
  IF NOT EXISTS (SELECT 1 FROM information_schema.columns WHERE table_schema=DATABASE() AND table_name='payment_callback_log' AND column_name='retry_count') THEN
    ALTER TABLE payment_callback_log ADD retry_count int NOT NULL DEFAULT 0;
  END IF;
  IF NOT EXISTS (SELECT 1 FROM information_schema.columns WHERE table_schema=DATABASE() AND table_name='payment_withdrawal_order' AND column_name='funds_status') THEN
    -- Existing persisted orders were saved by the previous debit-before-commit path.
    -- New code explicitly inserts 0 until debit confirmation; never auto-refund unknown outcomes.
    ALTER TABLE payment_withdrawal_order ADD funds_status tinyint NOT NULL DEFAULT 1 COMMENT '0扣款待核对，1扣款已确认';
  END IF;
  IF NOT EXISTS (SELECT 1 FROM information_schema.statistics WHERE table_schema=DATABASE() AND table_name='trade_money_records' AND index_name='idx_payment_order_type') THEN
    ALTER TABLE trade_money_records ADD INDEX idx_payment_order_type (order_no, type);
  END IF;
END//
DELIMITER ;
CALL vts_payment_safety_20261130();
DROP PROCEDURE vts_payment_safety_20261130;
