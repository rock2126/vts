INSERT INTO `blade_menu`(`id`, `parent_id`, `code`, `name`, `alias`, `path`, `source`, `sort`, `category`, `action`, `is_open`, `remark`, `is_deleted`)
VALUES ('1909846247181762562', 1123598815738675201, 'tradeRecords', '交易记录表', 'menu', '/agent/tradeRecords', NULL, 1, 1, 0, 1, NULL, 0);
INSERT INTO `blade_menu`(`id`, `parent_id`, `code`, `name`, `alias`, `path`, `source`, `sort`, `category`, `action`, `is_open`, `remark`, `is_deleted`)
VALUES ('1909846247181762563', '1909846247181762562', 'tradeRecords_add', '新增', 'add', '/agent/tradeRecords/add', 'plus', 1, 2, 1, 1, NULL, 0);
INSERT INTO `blade_menu`(`id`, `parent_id`, `code`, `name`, `alias`, `path`, `source`, `sort`, `category`, `action`, `is_open`, `remark`, `is_deleted`)
VALUES ('1909846247181762564', '1909846247181762562', 'tradeRecords_edit', '修改', 'edit', '/agent/tradeRecords/edit', 'form', 2, 2, 2, 1, NULL, 0);
INSERT INTO `blade_menu`(`id`, `parent_id`, `code`, `name`, `alias`, `path`, `source`, `sort`, `category`, `action`, `is_open`, `remark`, `is_deleted`)
VALUES ('1909846247181762565', '1909846247181762562', 'tradeRecords_delete', '删除', 'delete', '/api/blade-tradeRecords/tradeRecords/remove', 'delete', 3, 2, 3, 1, NULL, 0);
INSERT INTO `blade_menu`(`id`, `parent_id`, `code`, `name`, `alias`, `path`, `source`, `sort`, `category`, `action`, `is_open`, `remark`, `is_deleted`)
VALUES ('1909846247181762566', '1909846247181762562', 'tradeRecords_view', '查看', 'view', '/agent/tradeRecords/view', 'file-text', 4, 2, 2, 1, NULL, 0);
