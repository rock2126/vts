-- Apply to the local bladex database before deploying the new trade-core.
-- Paid opening commission remains visible on positions but is never debited again at close.
SET @fee_column_exists = (SELECT COUNT(*) FROM information_schema.columns
  WHERE table_schema=DATABASE() AND table_name='trade_bag_order' AND column_name='paid_handling_fees');
SET @fee_ddl = IF(@fee_column_exists=0,
  'ALTER TABLE trade_bag_order ADD COLUMN paid_handling_fees decimal(24,8) NOT NULL DEFAULT 0 COMMENT ''Already debited opening commission remaining on position''',
  'SELECT 1');
PREPARE fee_stmt FROM @fee_ddl;
EXECUTE fee_stmt;
DEALLOCATE PREPARE fee_stmt;

CREATE TABLE IF NOT EXISTS trade_inventory_fee_settlement (
  bag_order_id bigint NOT NULL,
  settlement_date date NOT NULL,
  currency varchar(32) NOT NULL,
  native_fees decimal(24,8) NOT NULL,
  usd_fees decimal(24,8) NOT NULL,
  created_at timestamp(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
  PRIMARY KEY (bag_order_id, settlement_date)
) ENGINE=InnoDB COMMENT='Atomic daily inventory accrual ledger; settlement date uses Asia/Shanghai';
