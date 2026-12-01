-- Set bundled defaults only when no custom icon has been configured.
-- Also migrate the three content-hashed icons used by the initial local upload.
-- No channel credentials, fees, rates, or enabled statuses are changed.
START TRANSACTION;
UPDATE payment_channel_config
SET channel_icon = 'upload/payment/trc20.png', update_time = CURRENT_TIMESTAMP
WHERE channel_no IN ('usdt_trc20', 'usdt_trc20_wd') AND is_deleted = 0
  AND (channel_icon IS NULL OR TRIM(channel_icon) = ''
       OR channel_icon = 'upload/payment/trc20-f5d541b5d824.png');
UPDATE payment_channel_config
SET channel_icon = 'upload/payment/usdt.png', update_time = CURRENT_TIMESTAMP
WHERE channel_no IN ('usdt_erc20', 'usdt_erc20_wd') AND is_deleted = 0
  AND (channel_icon IS NULL OR TRIM(channel_icon) = ''
       OR channel_icon = 'upload/payment/usdt-e65dd07e788e.png');
UPDATE payment_channel_config
SET channel_icon = 'upload/payment/bank.svg', update_time = CURRENT_TIMESTAMP
WHERE channel_no = 'bank_wire' AND is_deleted = 0
  AND (channel_icon IS NULL OR TRIM(channel_icon) = ''
       OR channel_icon = 'upload/payment/bank-6d16f7e78cb0.svg');
COMMIT;
