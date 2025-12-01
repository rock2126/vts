INSERT INTO `blade_menu`(`id`, `parent_id`, `code`, `name`, `alias`, `path`, `source`, `sort`, `category`, `action`, `is_open`, `remark`, `is_deleted`)
VALUES ('1867097929829941249', 1123598815738675201, 'exchangeRate', '汇率管理表', 'menu', '/payment/exchangeRate', NULL, 1, 1, 0, 1, NULL, 0);
INSERT INTO `blade_menu`(`id`, `parent_id`, `code`, `name`, `alias`, `path`, `source`, `sort`, `category`, `action`, `is_open`, `remark`, `is_deleted`)
VALUES ('1867097929829941250', '1867097929829941249', 'exchangeRate_add', '新增', 'add', '/payment/exchangeRate/add', 'plus', 1, 2, 1, 1, NULL, 0);
INSERT INTO `blade_menu`(`id`, `parent_id`, `code`, `name`, `alias`, `path`, `source`, `sort`, `category`, `action`, `is_open`, `remark`, `is_deleted`)
VALUES ('1867097929829941251', '1867097929829941249', 'exchangeRate_edit', '修改', 'edit', '/payment/exchangeRate/edit', 'form', 2, 2, 2, 1, NULL, 0);
INSERT INTO `blade_menu`(`id`, `parent_id`, `code`, `name`, `alias`, `path`, `source`, `sort`, `category`, `action`, `is_open`, `remark`, `is_deleted`)
VALUES ('1867097929829941252', '1867097929829941249', 'exchangeRate_delete', '删除', 'delete', '/api/blade-exchangeRate/exchangeRate/remove', 'delete', 3, 2, 3, 1, NULL, 0);
INSERT INTO `blade_menu`(`id`, `parent_id`, `code`, `name`, `alias`, `path`, `source`, `sort`, `category`, `action`, `is_open`, `remark`, `is_deleted`)
VALUES ('1867097929829941253', '1867097929829941249', 'exchangeRate_view', '查看', 'view', '/payment/exchangeRate/view', 'file-text', 4, 2, 2, 1, NULL, 0);
