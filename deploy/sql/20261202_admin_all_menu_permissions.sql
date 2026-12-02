-- Complete the existing admin account's administrator-role permissions.
-- Add missing grants only; preserve all other accounts, roles and grants.
USE bladex;
SET NAMES utf8mb4;
START TRANSACTION;
CREATE TEMPORARY TABLE vts_admin_all_assert (ok TINYINT NOT NULL);
CREATE TEMPORARY TABLE vts_admin_all_role (role_id BIGINT PRIMARY KEY);
INSERT INTO vts_admin_all_role
SELECT r.id FROM blade_user u JOIN blade_role r
  ON FIND_IN_SET(CAST(r.id AS CHAR CHARACTER SET utf8mb4) COLLATE utf8mb4_unicode_ci,
                 u.role_id COLLATE utf8mb4_unicode_ci)>0
WHERE u.account='admin' AND u.tenant_id='000000' AND u.status=1 AND u.is_deleted=0
  AND r.tenant_id=u.tenant_id AND r.role_alias='administrator' AND r.is_deleted=0;
INSERT INTO vts_admin_all_assert SELECT IF(COUNT(*)=1,1,NULL) FROM vts_admin_all_role;
INSERT INTO vts_admin_all_assert
SELECT IF(COUNT(*)=0,1,NULL) FROM blade_menu m CROSS JOIN vts_admin_all_role r
JOIN blade_role_menu rm ON rm.id=3000000000000000000+m.id
WHERE m.is_deleted=0 AND (rm.role_id<>r.role_id OR rm.menu_id<>m.id);
INSERT INTO blade_role_menu (id,role_id,menu_id)
SELECT 3000000000000000000+m.id,r.role_id,m.id
FROM blade_menu m CROSS JOIN vts_admin_all_role r
WHERE m.is_deleted=0 AND NOT EXISTS
  (SELECT 1 FROM blade_role_menu rm WHERE rm.role_id=r.role_id AND rm.menu_id=m.id);
INSERT INTO vts_admin_all_assert
SELECT IF(COUNT(*)=0,1,NULL) FROM blade_scope_api s CROSS JOIN vts_admin_all_role r
JOIN blade_role_scope rs ON rs.id=4000000000000000000+s.id
WHERE s.is_deleted=0 AND (rs.role_id<>r.role_id OR rs.scope_id<>s.id OR rs.scope_category<>2);
INSERT INTO blade_role_scope (id,role_id,scope_id,scope_category)
SELECT 4000000000000000000+s.id,r.role_id,s.id,2
FROM blade_scope_api s CROSS JOIN vts_admin_all_role r
WHERE s.is_deleted=0 AND NOT EXISTS
  (SELECT 1 FROM blade_role_scope rs WHERE rs.role_id=r.role_id AND rs.scope_id=s.id AND rs.scope_category=2);
DROP TEMPORARY TABLE vts_admin_all_role;
DROP TEMPORARY TABLE vts_admin_all_assert;
COMMIT;
