INSERT INTO `blade_menu`(`id`, `parent_id`, `code`, `name`, `alias`, `path`, `source`, `sort`, `category`, `action`, `is_open`, `remark`, `is_deleted`)
VALUES ('1867097930672996354', 1123598815738675201, 'exchangeRateLog', '汇率日志表', 'menu', '/payment/exchangeRateLog', NULL, 1, 1, 0, 1, NULL, 0);
INSERT INTO `blade_menu`(`id`, `parent_id`, `code`, `name`, `alias`, `path`, `source`, `sort`, `category`, `action`, `is_open`, `remark`, `is_deleted`)
VALUES ('1867097930672996355', '1867097930672996354', 'exchangeRateLog_add', '新增', 'add', '/payment/exchangeRateLog/add', 'plus', 1, 2, 1, 1, NULL, 0);
INSERT INTO `blade_menu`(`id`, `parent_id`, `code`, `name`, `alias`, `path`, `source`, `sort`, `category`, `action`, `is_open`, `remark`, `is_deleted`)
VALUES ('1867097930672996356', '1867097930672996354', 'exchangeRateLog_edit', '修改', 'edit', '/payment/exchangeRateLog/edit', 'form', 2, 2, 2, 1, NULL, 0);
INSERT INTO `blade_menu`(`id`, `parent_id`, `code`, `name`, `alias`, `path`, `source`, `sort`, `category`, `action`, `is_open`, `remark`, `is_deleted`)
VALUES ('1867097930672996357', '1867097930672996354', 'exchangeRateLog_delete', '删除', 'delete', '/api/blade-exchangeRateLog/exchangeRateLog/remove', 'delete', 3, 2, 3, 1, NULL, 0);
INSERT INTO `blade_menu`(`id`, `parent_id`, `code`, `name`, `alias`, `path`, `source`, `sort`, `category`, `action`, `is_open`, `remark`, `is_deleted`)
VALUES ('1867097930672996358', '1867097930672996354', 'exchangeRateLog_view', '查看', 'view', '/payment/exchangeRateLog/view', 'file-text', 4, 2, 2, 1, NULL, 0);
