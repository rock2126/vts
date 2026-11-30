UPDATE crm_client_group cg
SET cg.account_group_id = (
  SELECT GROUP_CONCAT(id ORDER BY id)
  FROM trade_account_group
  WHERE group_code IN ('stp_mt5_real', 'raw_mt5_real', 'usc_mt5_real', 'stp_mt5_demo')
    AND is_deleted = 0
)
WHERE cg.code = 'STANDARD'
  AND cg.is_deleted = 0;
