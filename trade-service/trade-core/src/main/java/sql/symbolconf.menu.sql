INSERT INTO `blade_menu`(`id`, `parent_id`, `code`, `name`, `alias`, `path`, `source`, `sort`, `category`, `action`, `is_open`, `remark`, `is_deleted`)
VALUES ('1783754812102389762', 1123598815738675201, 'symbolConf', '交易品种配置', 'menu', '/core/symbolConf', NULL, 1, 1, 0, 1, NULL, 0);
INSERT INTO `blade_menu`(`id`, `parent_id`, `code`, `name`, `alias`, `path`, `source`, `sort`, `category`, `action`, `is_open`, `remark`, `is_deleted`)
VALUES ('1783754812102389763', '1783754812102389762', 'symbolConf_add', '新增', 'add', '/core/symbolConf/add', 'plus', 1, 2, 1, 1, NULL, 0);
INSERT INTO `blade_menu`(`id`, `parent_id`, `code`, `name`, `alias`, `path`, `source`, `sort`, `category`, `action`, `is_open`, `remark`, `is_deleted`)
VALUES ('1783754812102389764', '1783754812102389762', 'symbolConf_edit', '修改', 'edit', '/core/symbolConf/edit', 'form', 2, 2, 2, 1, NULL, 0);
INSERT INTO `blade_menu`(`id`, `parent_id`, `code`, `name`, `alias`, `path`, `source`, `sort`, `category`, `action`, `is_open`, `remark`, `is_deleted`)
VALUES ('1783754812102389765', '1783754812102389762', 'symbolConf_delete', '删除', 'delete', '/api/trade/symbolConf/remove', 'delete', 3, 2, 3, 1, NULL, 0);
INSERT INTO `blade_menu`(`id`, `parent_id`, `code`, `name`, `alias`, `path`, `source`, `sort`, `category`, `action`, `is_open`, `remark`, `is_deleted`)
VALUES ('1783754812102389766', '1783754812102389762', 'symbolConf_view', '查看', 'view', '/core/symbolConf/view', 'file-text', 4, 2, 2, 1, NULL, 0);
