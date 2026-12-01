-- Local development fixture only. Not a real receiving account; never use for transfers.
-- Run explicitly against the local vts-mysql database, not a production database.
UPDATE payment_channel_config
SET channel_no_value='bank-wire', update_time=CURRENT_TIMESTAMP
WHERE id=1003 AND channel_no='bank_wire' AND payment_type=1
  AND channel_no_value='PLEASE_CONTACT_SUPPORT_FOR_BANK_DETAILS' AND is_deleted=0;

INSERT INTO payment_receive_resource
  (id, channel_id, channel_no, channel_no_value, symbol, weight, account, name,
   bank_name, total_limit_amount, day_limit_amount, status, remark, create_time, is_deleted)
SELECT 2436242951109581201, id, channel_no, channel_no_value, symbol, 1,
  'TEST-CMB-0001', '平台测试账户（勿转账）', '招商银行（仅供测试，请勿转账）',
  0, 0, 0, 'Local UI testing only. Invalid placeholder account; do not transfer funds.', CURRENT_TIMESTAMP, 0
FROM payment_channel_config channel
WHERE channel.id=1003 AND channel.channel_no='bank_wire' AND channel.payment_type=1
  AND channel.channel_no_value='bank-wire' AND channel.is_deleted=0
  AND NOT EXISTS (SELECT 1 FROM payment_receive_resource resource
    WHERE resource.channel_id=channel.id AND resource.account='TEST-CMB-0001');
