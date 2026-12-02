-- SMS provider identifiers are persistent. Retired credentials must never be reused for a new provider.
START TRANSACTION;
UPDATE bladex.blade_dict SET is_deleted = 1
WHERE code = 'sms' AND dict_key IN ('4', '5') AND is_deleted = 0;
INSERT INTO bladex.blade_dict (id, parent_id, code, dict_key, dict_value, sort, remark, is_sealed, is_deleted)
SELECT 1123598814738677226, parent.id, 'sms', '6', 'Twilio', 6, NULL, 0, 0
FROM bladex.blade_dict parent
WHERE parent.code = 'sms' AND parent.dict_key = '-1' AND parent.is_deleted = 0
  AND NOT EXISTS (SELECT 1 FROM bladex.blade_dict current_provider
                  WHERE current_provider.code = 'sms' AND current_provider.dict_key = '6');
COMMIT;
