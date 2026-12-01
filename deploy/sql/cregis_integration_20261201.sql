-- Apply to the payment database after payment_safety_20261130.sql, before deploying trade-payment.
-- Token IDs must be copied from the customer's own Cregis WaaS project; no credentials are seeded.
DROP PROCEDURE IF EXISTS vts_cregis_integration_20261201;
DELIMITER //
CREATE PROCEDURE vts_cregis_integration_20261201()
BEGIN
  IF NOT EXISTS (SELECT 1 FROM information_schema.columns
                 WHERE table_schema=DATABASE() AND table_name='payment_channel_config' AND column_name='channel_token_id') THEN
    ALTER TABLE payment_channel_config ADD channel_token_id varchar(255) DEFAULT NULL
      COMMENT 'Cregis Token ID from project coins API; payout currency is chain_id@token_id';
  END IF;
END//
DELIMITER ;
CALL vts_cregis_integration_20261201();
DROP PROCEDURE vts_cregis_integration_20261201;
