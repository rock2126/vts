-- Grant log access to the administrator role and remove log menus/actions from the senior role.
-- Preserve every other grant and the accounts' role membership. Safe to repeat.
USE bladex;
SET NAMES utf8mb4;
START TRANSACTION;
CREATE TEMPORARY TABLE vts_log_access_assert (ok TINYINT NOT NULL);
CREATE TEMPORARY TABLE vts_log_access_roles (slot INT PRIMARY KEY, role_id BIGINT UNIQUE);
INSERT INTO vts_log_access_roles
SELECT CASE u.account WHEN 'admin' THEN 0 ELSE 1 END,r.id
FROM blade_user u JOIN blade_role r ON FIND_IN_SET(CAST(r.id AS CHAR CHARACTER SET utf8mb4) COLLATE utf8mb4_unicode_ci,u.role_id COLLATE utf8mb4_unicode_ci)>0
WHERE u.tenant_id='000000' AND r.tenant_id=u.tenant_id
  AND u.is_deleted=0 AND r.is_deleted=0 AND u.status=1
  AND ((u.account='admin' AND r.role_alias='administrator')
    OR (u.account='manager' AND r.role_alias='senior'));
INSERT INTO vts_log_access_assert SELECT IF(COUNT(*)=2,1,NULL) FROM vts_log_access_roles;
CREATE TEMPORARY TABLE vts_log_access_menus (slot INT PRIMARY KEY, menu_id BIGINT UNIQUE);
INSERT INTO vts_log_access_menus
SELECT CASE code WHEN 'logs' THEN 0 WHEN 'logs:admin' THEN 1 WHEN 'logs:client' THEN 2
  WHEN 'logs:system-error' THEN 3 WHEN 'logs:sms' THEN 4 WHEN 'logs:email' THEN 5
  WHEN 'logs:personal' THEN 6 WHEN 'log_api_view' THEN 7 WHEN 'log_error_view' THEN 8
  WHEN 'log_usual_view' THEN 9 END,id
FROM blade_menu WHERE is_deleted=0 AND code IN
  ('logs','logs:admin','logs:client','logs:system-error','logs:sms','logs:email','logs:personal',
   'log_api_view','log_error_view','log_usual_view');
INSERT INTO vts_log_access_assert SELECT IF(COUNT(*)=10,1,NULL) FROM vts_log_access_menus;
INSERT INTO vts_log_access_assert
SELECT IF(COUNT(*)=0,1,NULL)
FROM vts_log_access_roles r CROSS JOIN vts_log_access_menus m
JOIN blade_role_menu rm ON rm.id=2030000000000000000+r.slot*100+m.slot
WHERE r.slot=0 AND (rm.role_id<>r.role_id OR rm.menu_id<>m.menu_id);
INSERT INTO blade_role_menu (id,role_id,menu_id)
SELECT 2030000000000000000+r.slot*100+m.slot,r.role_id,m.menu_id
FROM vts_log_access_roles r CROSS JOIN vts_log_access_menus m
WHERE r.slot=0 AND NOT EXISTS (SELECT 1 FROM blade_role_menu rm WHERE rm.role_id=r.role_id AND rm.menu_id=m.menu_id);
DELETE rm FROM blade_role_menu rm
JOIN vts_log_access_roles r ON r.role_id=rm.role_id AND r.slot=1
JOIN vts_log_access_menus m ON m.menu_id=rm.menu_id;
DROP TEMPORARY TABLE vts_log_access_menus;
DROP TEMPORARY TABLE vts_log_access_roles;
DROP TEMPORARY TABLE vts_log_access_assert;
COMMIT;
