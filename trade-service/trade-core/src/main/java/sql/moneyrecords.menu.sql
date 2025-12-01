INSERT INTO `blade_menu`(`id`, `parent_id`, `code`, `name`, `alias`, `path`, `source`, `sort`, `category`, `action`, `is_open`, `remark`, `is_deleted`)
VALUES ('1782968740414042113', 1123598815738675201, 'moneyRecords', '资金变更记录', 'menu', '/core/moneyRecords', NULL, 1, 1, 0, 1, NULL, 0);
INSERT INTO `blade_menu`(`id`, `parent_id`, `code`, `name`, `alias`, `path`, `source`, `sort`, `category`, `action`, `is_open`, `remark`, `is_deleted`)
VALUES ('1782968740414042114', '1782968740414042113', 'moneyRecords_add', '新增', 'add', '/core/moneyRecords/add', 'plus', 1, 2, 1, 1, NULL, 0);
INSERT INTO `blade_menu`(`id`, `parent_id`, `code`, `name`, `alias`, `path`, `source`, `sort`, `category`, `action`, `is_open`, `remark`, `is_deleted`)
VALUES ('1782968740414042115', '1782968740414042113', 'moneyRecords_edit', '修改', 'edit', '/core/moneyRecords/edit', 'form', 2, 2, 2, 1, NULL, 0);
INSERT INTO `blade_menu`(`id`, `parent_id`, `code`, `name`, `alias`, `path`, `source`, `sort`, `category`, `action`, `is_open`, `remark`, `is_deleted`)
VALUES ('1782968740414042116', '1782968740414042113', 'moneyRecords_delete', '删除', 'delete', '/api/trade/moneyRecords/remove', 'delete', 3, 2, 3, 1, NULL, 0);
INSERT INTO `blade_menu`(`id`, `parent_id`, `code`, `name`, `alias`, `path`, `source`, `sort`, `category`, `action`, `is_open`, `remark`, `is_deleted`)
VALUES ('1782968740414042117', '1782968740414042113', 'moneyRecords_view', '查看', 'view', '/core/moneyRecords/view', 'file-text', 4, 2, 2, 1, NULL, 0);
