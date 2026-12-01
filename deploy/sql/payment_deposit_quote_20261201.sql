-- Apply before publishing trade-payment. No balances or historical amounts are changed.
DROP PROCEDURE IF EXISTS vts_deposit_quote_20261201;
DELIMITER //
CREATE PROCEDURE vts_deposit_quote_20261201()
BEGIN
  IF NOT EXISTS (SELECT 1 FROM information_schema.columns WHERE table_schema=DATABASE()
      AND table_name='payment_deposit_order' AND column_name='requested_base_amount') THEN
    ALTER TABLE payment_deposit_order ADD requested_base_amount decimal(24,8) DEFAULT NULL
      COMMENT 'Requested net deposit in account currency; immutable after creation';
  END IF;
  IF NOT EXISTS (SELECT 1 FROM information_schema.columns WHERE table_schema=DATABASE()
      AND table_name='payment_deposit_order' AND column_name='expected_pay_amount') THEN
    ALTER TABLE payment_deposit_order ADD expected_pay_amount decimal(24,8) DEFAULT NULL
      COMMENT 'Quoted token payment amount; actual receipt is stored separately';
  END IF;
END//
DELIMITER ;
CALL vts_deposit_quote_20261201();
DROP PROCEDURE vts_deposit_quote_20261201;
