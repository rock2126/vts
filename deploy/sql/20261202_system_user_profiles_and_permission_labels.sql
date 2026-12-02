-- Restore the optional CRM profiles for the two existing system accounts.
-- Do not change passwords, role membership, menu/API grants, or client-group access.
USE bladex;
SET NAMES utf8mb4;
START TRANSACTION;
CREATE TEMPORARY TABLE vts_system_user_assert (ok TINYINT NOT NULL);
INSERT INTO vts_system_user_assert
SELECT IF(COUNT(*)=2,1,NULL) FROM blade_user
WHERE account IN ('admin','manager') AND tenant_id='000000'
  AND user_type=1 AND is_deleted=0;
INSERT INTO crm_manager (id)
SELECT u.id FROM blade_user u
WHERE u.account IN ('admin','manager') AND u.tenant_id='000000'
  AND u.user_type=1 AND u.is_deleted=0
  AND NOT EXISTS (SELECT 1 FROM crm_manager m WHERE m.id=u.id);
UPDATE blade_role SET role_name=CASE role_alias
  WHEN 'dataSource' THEN '行情接入'
  WHEN 'clientGroup' THEN '客户组配置'
  WHEN 'crms' THEN '运营分析'
  WHEN 'clientAccount' THEN '交易账户'
  WHEN 'clientPosition' THEN '持仓管理'
  WHEN 'clientPending' THEN '挂单管理'
  WHEN 'messages' THEN '短信管理'
  WHEN 'mail' THEN '邮件管理'
  WHEN 'notice' THEN '站内信管理'
  WHEN 'orders' THEN '委托订单查看'
  WHEN 'postions' THEN '持仓订单查看'
  ELSE role_name END
WHERE tenant_id='000000' AND is_deleted=0 AND role_alias IN
  ('dataSource','clientGroup','crms','clientAccount','clientPosition','clientPending',
   'messages','mail','notice','orders','postions');
DROP TEMPORARY TABLE vts_system_user_assert;
COMMIT;
