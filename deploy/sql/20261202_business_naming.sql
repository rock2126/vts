-- Canonical business naming. No old HTTP routes or legacy table aliases are retained.
-- Rename existing objects in place; preserve IDs, credentials, grants and business records.
USE bladex;
SET NAMES utf8mb4;
SET SESSION sql_mode='STRICT_TRANS_TABLES,NO_ENGINE_SUBSTITUTION,NO_BACKSLASH_ESCAPES';
CREATE TEMPORARY TABLE vts_business_name_assert (ok TINYINT NOT NULL);
-- All legacy/canonical object checks precede persistent DDL.
INSERT INTO vts_business_name_assert SELECT IF((SELECT COUNT(*) FROM information_schema.tables WHERE table_schema='bladex' AND table_name='market_datasource')+(SELECT COUNT(*) FROM information_schema.tables WHERE table_schema='bladex' AND table_name='market_quote_source')=1,1,NULL);
INSERT INTO vts_business_name_assert SELECT IF((SELECT COUNT(*) FROM information_schema.tables WHERE table_schema='bladex' AND table_name='market_datasource_sub_alias')+(SELECT COUNT(*) FROM information_schema.tables WHERE table_schema='bladex' AND table_name='market_quote_source_sub_alias')=1,1,NULL);
INSERT INTO vts_business_name_assert SELECT IF((SELECT COUNT(*) FROM information_schema.tables WHERE table_schema='bladex' AND table_name='market_data_source')+(SELECT COUNT(*) FROM information_schema.tables WHERE table_schema='bladex' AND table_name='market_quote_provider')=1,1,NULL);
INSERT INTO vts_business_name_assert SELECT IF((SELECT COUNT(*) FROM information_schema.columns WHERE table_schema='bladex' AND table_name IN ('market_datasource','market_quote_source') AND column_name IN ('ds_type','quote_source_type'))=1,1,NULL);
INSERT INTO vts_business_name_assert SELECT IF((SELECT COUNT(*) FROM information_schema.columns WHERE table_schema='bladex' AND table_name IN ('market_datasource_sub_alias','market_quote_source_sub_alias') AND column_name IN ('datasource_id','quote_source_id'))=1,1,NULL);
INSERT INTO vts_business_name_assert SELECT IF((SELECT COUNT(*) FROM information_schema.columns WHERE table_schema='bladex' AND table_name IN ('market_symbol','market_symbol') AND column_name IN ('data_source_code','quote_source_code'))=1,1,NULL);
INSERT INTO vts_business_name_assert SELECT IF((SELECT COUNT(*) FROM information_schema.columns WHERE table_schema='bladex' AND table_name IN ('market_symbol_price','market_symbol_price') AND column_name IN ('data_source_code','quote_source_code'))=1,1,NULL);
INSERT INTO vts_business_name_assert SELECT IF((SELECT COUNT(*) FROM information_schema.columns WHERE table_schema='bladex' AND table_name IN ('trade_symbols','trade_symbols') AND column_name IN ('data_source_code','quote_source_code'))=1,1,NULL);
INSERT INTO vts_business_name_assert SELECT IF((SELECT COUNT(*) FROM information_schema.columns WHERE table_schema='bladex' AND table_name IN ('trade_symbols','trade_symbols') AND column_name IN ('data_source_symbol','quote_source_symbol'))=1,1,NULL);
INSERT INTO vts_business_name_assert SELECT IF((SELECT COUNT(*) FROM information_schema.columns WHERE table_schema='bladex' AND table_name IN ('trade_symbols','trade_symbols') AND column_name IN ('hedge_datasource','hedge_source_code'))=1,1,NULL);
INSERT INTO vts_business_name_assert SELECT IF((SELECT COUNT(*) FROM information_schema.columns WHERE table_schema='bladex' AND table_name IN ('trade_account_group','trade_account_group') AND column_name IN ('hedge_datasource','hedge_source_code'))=1,1,NULL);
INSERT INTO vts_business_name_assert SELECT IF((SELECT COUNT(*) FROM information_schema.columns WHERE table_schema='bladex' AND table_name IN ('blade_email_send_records','blade_email_send_records') AND column_name IN ('business_line','client_group_ids'))=1,1,NULL);
INSERT INTO vts_business_name_assert SELECT IF((SELECT COUNT(*) FROM information_schema.columns WHERE table_schema='bladex' AND table_name IN ('blade_message_send_records','blade_message_send_records') AND column_name IN ('business_line','client_group_ids'))=1,1,NULL);
DROP VIEW IF EXISTS bladex.view_symbol_path;
INSERT INTO vts_business_name_assert SELECT IF((SELECT COUNT(*) FROM information_schema.tables WHERE table_schema='bladex' AND table_name='market_datasource')+(SELECT COUNT(*) FROM information_schema.tables WHERE table_schema='bladex' AND table_name='market_quote_source')=1,1,NULL);
SET @vts_business_sql=IF((SELECT COUNT(*) FROM information_schema.tables WHERE table_schema='bladex' AND table_name='market_datasource')=1,'RENAME TABLE bladex.`market_datasource` TO bladex.`market_quote_source`','DO 0');
PREPARE vts_business_stmt FROM @vts_business_sql;
EXECUTE vts_business_stmt;
DEALLOCATE PREPARE vts_business_stmt;
INSERT INTO vts_business_name_assert SELECT IF((SELECT COUNT(*) FROM information_schema.tables WHERE table_schema='bladex' AND table_name='market_datasource_sub_alias')+(SELECT COUNT(*) FROM information_schema.tables WHERE table_schema='bladex' AND table_name='market_quote_source_sub_alias')=1,1,NULL);
SET @vts_business_sql=IF((SELECT COUNT(*) FROM information_schema.tables WHERE table_schema='bladex' AND table_name='market_datasource_sub_alias')=1,'RENAME TABLE bladex.`market_datasource_sub_alias` TO bladex.`market_quote_source_sub_alias`','DO 0');
PREPARE vts_business_stmt FROM @vts_business_sql;
EXECUTE vts_business_stmt;
DEALLOCATE PREPARE vts_business_stmt;
INSERT INTO vts_business_name_assert SELECT IF((SELECT COUNT(*) FROM information_schema.tables WHERE table_schema='bladex' AND table_name='market_data_source')+(SELECT COUNT(*) FROM information_schema.tables WHERE table_schema='bladex' AND table_name='market_quote_provider')=1,1,NULL);
SET @vts_business_sql=IF((SELECT COUNT(*) FROM information_schema.tables WHERE table_schema='bladex' AND table_name='market_data_source')=1,'RENAME TABLE bladex.`market_data_source` TO bladex.`market_quote_provider`','DO 0');
PREPARE vts_business_stmt FROM @vts_business_sql;
EXECUTE vts_business_stmt;
DEALLOCATE PREPARE vts_business_stmt;
INSERT INTO vts_business_name_assert SELECT IF((SELECT COUNT(*) FROM information_schema.columns WHERE table_schema='bladex' AND table_name='market_quote_source' AND column_name='ds_type')+(SELECT COUNT(*) FROM information_schema.columns WHERE table_schema='bladex' AND table_name='market_quote_source' AND column_name='quote_source_type')=1,1,NULL);
SET @vts_business_sql=IF((SELECT COUNT(*) FROM information_schema.columns WHERE table_schema='bladex' AND table_name='market_quote_source' AND column_name='ds_type')=1,'ALTER TABLE bladex.`market_quote_source` RENAME COLUMN `ds_type` TO `quote_source_type`','DO 0');
PREPARE vts_business_stmt FROM @vts_business_sql;
EXECUTE vts_business_stmt;
DEALLOCATE PREPARE vts_business_stmt;
ALTER TABLE bladex.`market_quote_source` MODIFY COLUMN `quote_source_type` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '行情源类型';
INSERT INTO vts_business_name_assert SELECT IF((SELECT COUNT(*) FROM information_schema.columns WHERE table_schema='bladex' AND table_name='market_quote_source_sub_alias' AND column_name='datasource_id')+(SELECT COUNT(*) FROM information_schema.columns WHERE table_schema='bladex' AND table_name='market_quote_source_sub_alias' AND column_name='quote_source_id')=1,1,NULL);
SET @vts_business_sql=IF((SELECT COUNT(*) FROM information_schema.columns WHERE table_schema='bladex' AND table_name='market_quote_source_sub_alias' AND column_name='datasource_id')=1,'ALTER TABLE bladex.`market_quote_source_sub_alias` RENAME COLUMN `datasource_id` TO `quote_source_id`','DO 0');
PREPARE vts_business_stmt FROM @vts_business_sql;
EXECUTE vts_business_stmt;
DEALLOCATE PREPARE vts_business_stmt;
ALTER TABLE bladex.`market_quote_source_sub_alias` MODIFY COLUMN `quote_source_id` bigint NOT NULL COMMENT '行情源ID';
INSERT INTO vts_business_name_assert SELECT IF((SELECT COUNT(*) FROM information_schema.columns WHERE table_schema='bladex' AND table_name='market_symbol' AND column_name='data_source_code')+(SELECT COUNT(*) FROM information_schema.columns WHERE table_schema='bladex' AND table_name='market_symbol' AND column_name='quote_source_code')=1,1,NULL);
SET @vts_business_sql=IF((SELECT COUNT(*) FROM information_schema.columns WHERE table_schema='bladex' AND table_name='market_symbol' AND column_name='data_source_code')=1,'ALTER TABLE bladex.`market_symbol` RENAME COLUMN `data_source_code` TO `quote_source_code`','DO 0');
PREPARE vts_business_stmt FROM @vts_business_sql;
EXECUTE vts_business_stmt;
DEALLOCATE PREPARE vts_business_stmt;
ALTER TABLE bladex.`market_symbol` MODIFY COLUMN `quote_source_code` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL COMMENT '行情源代码';
INSERT INTO vts_business_name_assert SELECT IF((SELECT COUNT(*) FROM information_schema.columns WHERE table_schema='bladex' AND table_name='market_symbol_price' AND column_name='data_source_code')+(SELECT COUNT(*) FROM information_schema.columns WHERE table_schema='bladex' AND table_name='market_symbol_price' AND column_name='quote_source_code')=1,1,NULL);
SET @vts_business_sql=IF((SELECT COUNT(*) FROM information_schema.columns WHERE table_schema='bladex' AND table_name='market_symbol_price' AND column_name='data_source_code')=1,'ALTER TABLE bladex.`market_symbol_price` RENAME COLUMN `data_source_code` TO `quote_source_code`','DO 0');
PREPARE vts_business_stmt FROM @vts_business_sql;
EXECUTE vts_business_stmt;
DEALLOCATE PREPARE vts_business_stmt;
ALTER TABLE bladex.`market_symbol_price` MODIFY COLUMN `quote_source_code` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL COMMENT '行情源代码';
INSERT INTO vts_business_name_assert SELECT IF((SELECT COUNT(*) FROM information_schema.columns WHERE table_schema='bladex' AND table_name='trade_symbols' AND column_name='data_source_code')+(SELECT COUNT(*) FROM information_schema.columns WHERE table_schema='bladex' AND table_name='trade_symbols' AND column_name='quote_source_code')=1,1,NULL);
SET @vts_business_sql=IF((SELECT COUNT(*) FROM information_schema.columns WHERE table_schema='bladex' AND table_name='trade_symbols' AND column_name='data_source_code')=1,'ALTER TABLE bladex.`trade_symbols` RENAME COLUMN `data_source_code` TO `quote_source_code`','DO 0');
PREPARE vts_business_stmt FROM @vts_business_sql;
EXECUTE vts_business_stmt;
DEALLOCATE PREPARE vts_business_stmt;
ALTER TABLE bladex.`trade_symbols` MODIFY COLUMN `quote_source_code` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '行情源代码';
INSERT INTO vts_business_name_assert SELECT IF((SELECT COUNT(*) FROM information_schema.columns WHERE table_schema='bladex' AND table_name='trade_symbols' AND column_name='data_source_symbol')+(SELECT COUNT(*) FROM information_schema.columns WHERE table_schema='bladex' AND table_name='trade_symbols' AND column_name='quote_source_symbol')=1,1,NULL);
SET @vts_business_sql=IF((SELECT COUNT(*) FROM information_schema.columns WHERE table_schema='bladex' AND table_name='trade_symbols' AND column_name='data_source_symbol')=1,'ALTER TABLE bladex.`trade_symbols` RENAME COLUMN `data_source_symbol` TO `quote_source_symbol`','DO 0');
PREPARE vts_business_stmt FROM @vts_business_sql;
EXECUTE vts_business_stmt;
DEALLOCATE PREPARE vts_business_stmt;
ALTER TABLE bladex.`trade_symbols` MODIFY COLUMN `quote_source_symbol` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '行情源品种名称';
INSERT INTO vts_business_name_assert SELECT IF((SELECT COUNT(*) FROM information_schema.columns WHERE table_schema='bladex' AND table_name='trade_symbols' AND column_name='hedge_datasource')+(SELECT COUNT(*) FROM information_schema.columns WHERE table_schema='bladex' AND table_name='trade_symbols' AND column_name='hedge_source_code')=1,1,NULL);
SET @vts_business_sql=IF((SELECT COUNT(*) FROM information_schema.columns WHERE table_schema='bladex' AND table_name='trade_symbols' AND column_name='hedge_datasource')=1,'ALTER TABLE bladex.`trade_symbols` RENAME COLUMN `hedge_datasource` TO `hedge_source_code`','DO 0');
PREPARE vts_business_stmt FROM @vts_business_sql;
EXECUTE vts_business_stmt;
DEALLOCATE PREPARE vts_business_stmt;
ALTER TABLE bladex.`trade_symbols` MODIFY COLUMN `hedge_source_code` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '对冲接入代码';
INSERT INTO vts_business_name_assert SELECT IF((SELECT COUNT(*) FROM information_schema.columns WHERE table_schema='bladex' AND table_name='trade_account_group' AND column_name='hedge_datasource')+(SELECT COUNT(*) FROM information_schema.columns WHERE table_schema='bladex' AND table_name='trade_account_group' AND column_name='hedge_source_code')=1,1,NULL);
SET @vts_business_sql=IF((SELECT COUNT(*) FROM information_schema.columns WHERE table_schema='bladex' AND table_name='trade_account_group' AND column_name='hedge_datasource')=1,'ALTER TABLE bladex.`trade_account_group` RENAME COLUMN `hedge_datasource` TO `hedge_source_code`','DO 0');
PREPARE vts_business_stmt FROM @vts_business_sql;
EXECUTE vts_business_stmt;
DEALLOCATE PREPARE vts_business_stmt;
ALTER TABLE bladex.`trade_account_group` MODIFY COLUMN `hedge_source_code` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '对冲接入代码';
INSERT INTO vts_business_name_assert SELECT IF((SELECT COUNT(*) FROM information_schema.columns WHERE table_schema='bladex' AND table_name='blade_email_send_records' AND column_name='business_line')+(SELECT COUNT(*) FROM information_schema.columns WHERE table_schema='bladex' AND table_name='blade_email_send_records' AND column_name='client_group_ids')=1,1,NULL);
SET @vts_business_sql=IF((SELECT COUNT(*) FROM information_schema.columns WHERE table_schema='bladex' AND table_name='blade_email_send_records' AND column_name='business_line')=1,'ALTER TABLE bladex.`blade_email_send_records` RENAME COLUMN `business_line` TO `client_group_ids`','DO 0');
PREPARE vts_business_stmt FROM @vts_business_sql;
EXECUTE vts_business_stmt;
DEALLOCATE PREPARE vts_business_stmt;
ALTER TABLE bladex.`blade_email_send_records` MODIFY COLUMN `client_group_ids` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '接收客户组ID，多个逗号隔开';
INSERT INTO vts_business_name_assert SELECT IF((SELECT COUNT(*) FROM information_schema.columns WHERE table_schema='bladex' AND table_name='blade_message_send_records' AND column_name='business_line')+(SELECT COUNT(*) FROM information_schema.columns WHERE table_schema='bladex' AND table_name='blade_message_send_records' AND column_name='client_group_ids')=1,1,NULL);
SET @vts_business_sql=IF((SELECT COUNT(*) FROM information_schema.columns WHERE table_schema='bladex' AND table_name='blade_message_send_records' AND column_name='business_line')=1,'ALTER TABLE bladex.`blade_message_send_records` RENAME COLUMN `business_line` TO `client_group_ids`','DO 0');
PREPARE vts_business_stmt FROM @vts_business_sql;
EXECUTE vts_business_stmt;
DEALLOCATE PREPARE vts_business_stmt;
ALTER TABLE bladex.`blade_message_send_records` MODIFY COLUMN `client_group_ids` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '接收客户组ID，多个逗号隔开';
SET @vts_business_sql=IF((SELECT COUNT(*) FROM information_schema.statistics WHERE table_schema='bladex' AND table_name='market_quote_source_sub_alias' AND index_name='unique_datasource_alias')>0,'ALTER TABLE bladex.`market_quote_source_sub_alias` RENAME INDEX `unique_datasource_alias` TO `unique_quote_source_alias`','DO 0');
PREPARE vts_business_stmt FROM @vts_business_sql;
EXECUTE vts_business_stmt;
DEALLOCATE PREPARE vts_business_stmt;
SET @vts_business_sql=IF((SELECT COUNT(*) FROM information_schema.statistics WHERE table_schema='bladex' AND table_name='market_symbol' AND index_name='data_source_code')>0,'ALTER TABLE bladex.`market_symbol` RENAME INDEX `data_source_code` TO `quote_source_code`','DO 0');
PREPARE vts_business_stmt FROM @vts_business_sql;
EXECUTE vts_business_stmt;
DEALLOCATE PREPARE vts_business_stmt;
ALTER TABLE bladex.`market_quote_source` COMMENT '行情源配置';
ALTER TABLE bladex.`market_quote_source_sub_alias` COMMENT '行情源订阅别名';
ALTER TABLE bladex.`market_quote_provider` COMMENT '行情提供商目录';
ALTER TABLE bladex.market_symbol COMMENT '行情源品种';
ALTER TABLE bladex.`market_quote_provider` MODIFY COLUMN `name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '行情源名称';
ALTER TABLE bladex.`market_quote_provider` MODIFY COLUMN `code` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL COMMENT '行情源代码';
ALTER TABLE bladex.`market_quote_source` MODIFY COLUMN `name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '行情源名称';
ALTER TABLE bladex.`market_quote_source` MODIFY COLUMN `code` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL COMMENT '行情源代码';
CREATE OR REPLACE SQL SECURITY INVOKER VIEW bladex.view_symbol_path AS select `s`.`id` AS `id`,`s`.`symbol` AS `symbol`,`s`.`alias` AS `alias`,`s`.`symbol_group_id` AS `symbol_group_id`,`s`.`symbol_conf_id` AS `symbol_conf_id`,`s`.`sub_symbol` AS `sub_symbol`,`s`.`quote_source_code` AS `quote_source_code`,`s`.`quote_source_symbol` AS `quote_source_symbol`,`s`.`symbol_decimal` AS `symbol_decimal`,`s`.`classify` AS `classify`,`s`.`img_url` AS `img_url`,`s`.`status` AS `status`,`s`.`remark` AS `remark`,`s`.`is_deleted` AS `is_deleted`,`s`.`sort_num` AS `sort_num`,concat_ws('/',`sg10`.`group_name`,`sg9`.`group_name`,`sg8`.`group_name`,`sg7`.`group_name`,`sg6`.`group_name`,`sg5`.`group_name`,`sg4`.`group_name`,`sg3`.`group_name`,`sg2`.`group_name`,`sg1`.`group_name`,`s`.`symbol`) AS `symbol_path` from ((((((((((`bladex`.`trade_symbols` `s` left join `bladex`.`trade_symbol_group` `sg1` on((`s`.`symbol_group_id` = `sg1`.`id`))) left join `bladex`.`trade_symbol_group` `sg2` on((`sg1`.`parent_id` = `sg2`.`id`))) left join `bladex`.`trade_symbol_group` `sg3` on((`sg2`.`parent_id` = `sg3`.`id`))) left join `bladex`.`trade_symbol_group` `sg4` on((`sg3`.`parent_id` = `sg4`.`id`))) left join `bladex`.`trade_symbol_group` `sg5` on((`sg4`.`parent_id` = `sg5`.`id`))) left join `bladex`.`trade_symbol_group` `sg6` on((`sg5`.`parent_id` = `sg6`.`id`))) left join `bladex`.`trade_symbol_group` `sg7` on((`sg6`.`parent_id` = `sg7`.`id`))) left join `bladex`.`trade_symbol_group` `sg8` on((`sg7`.`parent_id` = `sg8`.`id`))) left join `bladex`.`trade_symbol_group` `sg9` on((`sg8`.`parent_id` = `sg9`.`id`))) left join `bladex`.`trade_symbol_group` `sg10` on((`sg9`.`parent_id` = `sg10`.`id`)));
START TRANSACTION;
UPDATE blade_menu SET code=CONCAT('quote-sources',SUBSTRING(code,12)) WHERE code='datasources' OR code LIKE 'datasources:%';
UPDATE blade_menu SET path=CONCAT('/quote-sources',SUBSTRING(path,13)) WHERE path='/datasources' OR path LIKE '/datasources/%';
UPDATE blade_menu SET alias='quote-sources' WHERE alias='datasources';
UPDATE blade_menu SET code=CONCAT('client-groups',SUBSTRING(code,15)) WHERE code='customer-group' OR code LIKE 'customer-group:%';
UPDATE blade_menu SET path=CONCAT('/client-groups',SUBSTRING(path,16)) WHERE path='/customer-group' OR path LIKE '/customer-group/%';
UPDATE blade_menu SET alias='client-groups' WHERE alias='customer-group';
UPDATE blade_menu SET code=CONCAT('operations',SUBSTRING(code,5)) WHERE code='crms' OR code LIKE 'crms:%';
UPDATE blade_menu SET path=CONCAT('/operations',SUBSTRING(path,6)) WHERE path='/crms' OR path LIKE '/crms/%';
UPDATE blade_menu SET alias='operations' WHERE alias='crms';
UPDATE blade_role SET role_alias=CONCAT('quoteSource',SUBSTRING(role_alias,11)) WHERE role_alias LIKE 'dataSource%';
UPDATE blade_role SET role_alias='operations',role_name='运营分析' WHERE role_alias='crms';
UPDATE blade_role SET role_name='行情接入' WHERE role_alias='quoteSource';
UPDATE blade_role SET role_name='客户组配置' WHERE role_alias='clientGroup';
UPDATE blade_scope_api SET resource_code=REPLACE(resource_code,'market:dataSource:','market:quoteSource:'),scope_path=REPLACE(REPLACE(scope_path,'marketApi/dataSource','marketApi/quoteSource'),'market/datasource','market/quoteSource') WHERE resource_code LIKE 'market:dataSource:%' OR scope_path LIKE '%marketApi/dataSource%' OR scope_path LIKE '%market/datasource%';
UPDATE blade_dict_biz SET code='market_quote_source_type' WHERE code='market_datasource_type';
UPDATE blade_dict_biz SET dict_key=REPLACE(REPLACE(dict_key,'dataSource','quoteSource'),'_crms','_operations') WHERE dict_key LIKE '%dataSource%' OR dict_key LIKE '%_crms%';
UPDATE blade_param SET param_key=REPLACE(param_key,'market.datasource.','market.quote-source.') WHERE param_key LIKE 'market.datasource.%';
UPDATE `xxl-job-v2.4.1`.xxl_job_info SET executor_handler='restartQuoteSource' WHERE executor_handler IN ('restartDatasource','restartDs','restartDataSource');
UPDATE blade_email_send_records SET recipient_type=2 WHERE CAST(recipient_type AS CHAR)='BUSINESS_LINE';
UPDATE blade_message_send_records SET recipient_type=2 WHERE CAST(recipient_type AS CHAR)='BUSINESS_LINE';
COMMIT;
DROP TEMPORARY TABLE vts_business_name_assert;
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
  WHEN 'quoteSource' THEN '行情接入'
  WHEN 'clientGroup' THEN '客户组配置'
  WHEN 'operations' THEN '运营分析'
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
  ('quoteSource','clientGroup','operations','clientAccount','clientPosition','clientPending',
   'messages','mail','notice','orders','postions');
DROP TEMPORARY TABLE vts_system_user_assert;
COMMIT;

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

UPDATE blade_scope_api SET scope_path=REPLACE(scope_path,'quoteSource/remove/remove','quoteSource/remove') WHERE scope_path LIKE '%quoteSource/remove/remove%';
UPDATE market_quote_provider SET name=REPLACE(name,'数据源','行情源') WHERE name LIKE '%数据源%';
UPDATE blade_menu SET name='交易品种' WHERE path='/symbol' AND is_deleted=0;
UPDATE blade_menu SET name='订单' WHERE path='/order' AND is_deleted=0;
UPDATE blade_menu SET name='委托订单' WHERE path='/order/list' AND is_deleted=0;
UPDATE blade_menu SET name='成交记录' WHERE path='/order/close' AND is_deleted=0;
UPDATE blade_menu SET name='持仓订单' WHERE path='/order/position' AND is_deleted=0;
UPDATE blade_menu SET name='行情接入' WHERE path='/quote-sources' AND is_deleted=0;
UPDATE blade_menu SET name='行情源管理' WHERE path='/quote-sources/list' AND is_deleted=0;
UPDATE blade_menu SET name='历史报价' WHERE path='/quote-sources/history-price' AND is_deleted=0;
UPDATE blade_menu SET name='历史K线' WHERE path='/quote-sources/history-kline' AND is_deleted=0;
UPDATE blade_menu SET name='客户管理' WHERE path='/customer' AND is_deleted=0;
UPDATE blade_menu SET name='客户列表' WHERE path='/customer/list' AND is_deleted=0;
UPDATE blade_menu SET name='交易账户' WHERE path='/customer/account' AND is_deleted=0;
UPDATE blade_menu SET name='持仓管理' WHERE path='/customer/position' AND is_deleted=0;
UPDATE blade_menu SET name='挂单管理' WHERE path='/customer/pending' AND is_deleted=0;
UPDATE blade_menu SET name='延时成交' WHERE path='/customer/delay-user' AND is_deleted=0;
UPDATE blade_menu SET name='账户组' WHERE path='/account-group' AND is_deleted=0;
UPDATE blade_menu SET name='模拟' WHERE path='/account-group/demo' AND is_deleted=0;
UPDATE blade_menu SET name='真实' WHERE path='/account-group/real' AND is_deleted=0;
UPDATE blade_menu SET name='系统用户管理' WHERE path='/system-user' AND is_deleted=0;
UPDATE blade_menu SET name='词典管理' WHERE path='/dict' AND is_deleted=0;
UPDATE blade_menu SET name='系统管理' WHERE path='/sys' AND is_deleted=0;
UPDATE blade_menu SET name='看板' WHERE path='/sys/dashboard' AND is_deleted=0;
UPDATE blade_menu SET name='防火墙' WHERE path='/sys/firewall' AND is_deleted=0;
UPDATE blade_menu SET name='时间设置' WHERE path='/sys/time' AND is_deleted=0;
UPDATE blade_menu SET name='假期设置' WHERE path='/sys/holiday' AND is_deleted=0;
UPDATE blade_menu SET name='客户组配置' WHERE path='/client-groups' AND is_deleted=0;
UPDATE blade_menu SET name='消息管理' WHERE path='/msg' AND is_deleted=0;
UPDATE blade_menu SET name='短信管理' WHERE path='/msg/sms' AND is_deleted=0;
UPDATE blade_menu SET name='邮件管理' WHERE path='/msg/email' AND is_deleted=0;
UPDATE blade_menu SET name='站内信管理' WHERE path='/msg/station-msg' AND is_deleted=0;
UPDATE blade_menu SET name='资产管理' WHERE path='/asset' AND is_deleted=0;
UPDATE blade_menu SET name='支付渠道供应商' WHERE path='/asset/pay-supplier' AND is_deleted=0;
UPDATE blade_menu SET name='入金渠道商' WHERE path='/asset/deposit-distributor' AND is_deleted=0;
UPDATE blade_menu SET name='出金渠道商' WHERE path='/asset/withdrawal-distributor' AND is_deleted=0;
UPDATE blade_menu SET name='出金记录' WHERE path='/asset/withdrawal-record' AND is_deleted=0;
UPDATE blade_menu SET name='入金记录' WHERE path='/asset/deposit-record' AND is_deleted=0;
UPDATE blade_menu SET name='供应商报表' WHERE path='/asset/supplier-report' AND is_deleted=0;
UPDATE blade_menu SET name='跟单管理' WHERE path='/copy-trading' AND is_deleted=0;
UPDATE blade_menu SET name='项目管理' WHERE path='/copy-trading/project' AND is_deleted=0;
UPDATE blade_menu SET name='带单管理' WHERE path='/copy-trading/take' AND is_deleted=0;
UPDATE blade_menu SET name='跟单管理' WHERE path='/copy-trading/list' AND is_deleted=0;
UPDATE blade_menu SET name='运营分析' WHERE path='/operations' AND is_deleted=0;
UPDATE blade_menu SET name='列表' WHERE path='/operations/list' AND is_deleted=0;
UPDATE blade_menu SET name='运营概览' WHERE path='/operations/dashboard' AND is_deleted=0;
UPDATE blade_menu SET name='交易品种排行' WHERE path='/operations/product-rank' AND is_deleted=0;
UPDATE blade_menu SET name='客户交易排行' WHERE path='/operations/user-rank' AND is_deleted=0;
UPDATE blade_menu SET name='每日运营统计' WHERE path='/operations/statistics' AND is_deleted=0;
UPDATE blade_menu SET name='客户留存分析' WHERE path='/operations/retention' AND is_deleted=0;
UPDATE blade_menu SET name='客户活跃分析' WHERE path='/operations/active-user' AND is_deleted=0;
UPDATE blade_menu SET name='渠道获客分析' WHERE path='/operations/channel' AND is_deleted=0;
UPDATE blade_menu SET name='持仓敞口监控' WHERE path='/operations/position-order' AND is_deleted=0;
UPDATE blade_menu SET name='短线平仓监控' WHERE path='/operations/close-position' AND is_deleted=0;
UPDATE blade_menu SET name='客户资金与交易' WHERE path='/operations/customer' AND is_deleted=0;
UPDATE blade_menu SET name='首次入金客户' WHERE path='/operations/first-user' AND is_deleted=0;
UPDATE blade_menu SET name='入金明细' WHERE path='/operations/deposit' AND is_deleted=0;
UPDATE blade_menu SET name='出金明细' WHERE path='/operations/withdraw' AND is_deleted=0;
UPDATE blade_menu SET name='出金记录' WHERE path='/operations/withdraw-record' AND is_deleted=0;
UPDATE blade_menu SET name='渠道客户明细' WHERE path='/operations/channels' AND is_deleted=0;
UPDATE blade_menu SET name='客户详情' WHERE path='/operations/customer/view' AND is_deleted=0;
UPDATE blade_menu SET name='支付管理' WHERE path='/payment' AND is_deleted=0;
UPDATE blade_menu SET name='汇率管理' WHERE path='/payment/exchange-rate' AND is_deleted=0;
UPDATE blade_menu SET name='入金渠道管理' WHERE path='/payment/deposit-channel' AND is_deleted=0;
UPDATE blade_menu SET name='出金渠道管理' WHERE path='/payment/withdrawal-channel' AND is_deleted=0;
UPDATE blade_menu SET name='入金补单' WHERE path='/payment/deposit-supplement' AND is_deleted=0;
UPDATE blade_menu SET name='出金审批' WHERE path='/payment/withdrawal-approve' AND is_deleted=0;
UPDATE blade_menu SET name='入金订单' WHERE path='/payment/deposit-order' AND is_deleted=0;
UPDATE blade_menu SET name='出金订单' WHERE path='/payment/withdrawal-order' AND is_deleted=0;
UPDATE blade_menu SET name='客户出入金汇总' WHERE path='/payment/customer-report' AND is_deleted=0;
UPDATE blade_menu SET name='渠道入金结算' WHERE path='/payment/channel-deposit-report' AND is_deleted=0;
UPDATE blade_menu SET name='渠道出金结算' WHERE path='/payment/channel-withdrawal-report' AND is_deleted=0;
UPDATE blade_menu SET name='平台资金核算' WHERE path='/payment/platform-report' AND is_deleted=0;
UPDATE blade_menu SET name='收款管理' WHERE path='/receive-payment' AND is_deleted=0;
UPDATE blade_menu SET name='收款资源管理' WHERE path='/receive-payment/resource-manage' AND is_deleted=0;
UPDATE blade_menu SET name='收款资源汇总报表' WHERE path='/receive-payment/resource-report' AND is_deleted=0;
UPDATE blade_menu SET name='入金审核' WHERE path='/receive-payment/deposit-approve' AND is_deleted=0;
UPDATE blade_menu SET name='日志管理' WHERE path='/logs' AND is_deleted=0;
UPDATE blade_menu SET name='管理员操作日志' WHERE path='/logs/admin' AND is_deleted=0;
UPDATE blade_menu SET name='个人操作日志' WHERE path='/logs/personal' AND is_deleted=0;
UPDATE blade_menu SET name='客户操作日志' WHERE path='/logs/client' AND is_deleted=0;
UPDATE blade_menu SET name='系统错误日志' WHERE path='/logs/system-error' AND is_deleted=0;
UPDATE blade_menu SET name='短信发送日志' WHERE path='/logs/sms' AND is_deleted=0;
UPDATE blade_menu SET name='邮件发送记录' WHERE path='/logs/email' AND is_deleted=0;
UPDATE blade_menu SET name='代理管理' WHERE path='/agent' AND is_deleted=0;
UPDATE blade_menu SET name='代理系统设置' WHERE path='/agent/agent-system-setting' AND is_deleted=0;
UPDATE blade_menu SET name='代理用户列表' WHERE path='/agent/agent-user-list' AND is_deleted=0;
UPDATE blade_menu SET name='所有用户列表' WHERE path='/agent/agent-users' AND is_deleted=0;
UPDATE blade_menu SET name='代理返佣记录' WHERE path='/agent/agent-commission-record' AND is_deleted=0;
UPDATE blade_menu SET name='代理提现记录' WHERE path='/agent/agent-withdrawal-record' AND is_deleted=0;
UPDATE blade_menu SET name='版本管理' WHERE path='/version' AND is_deleted=0;
UPDATE blade_menu SET name='活动管理' WHERE path='/activity' AND is_deleted=0;
UPDATE blade_menu SET name='首充活动' WHERE path='/activity/first-charge-activity' AND is_deleted=0;
