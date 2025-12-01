INSERT INTO `blade_menu`(`id`, `parent_id`, `code`, `name`, `alias`, `path`, `source`, `sort`, `category`, `action`, `is_open`, `remark`, `is_deleted`)
VALUES ('1909848312629018626', 1123598815738675201, 'fundRecords', '资金出入金记录表', 'menu', '/agent/fundRecords', NULL, 1, 1, 0, 1, NULL, 0);
INSERT INTO `blade_menu`(`id`, `parent_id`, `code`, `name`, `alias`, `path`, `source`, `sort`, `category`, `action`, `is_open`, `remark`, `is_deleted`)
VALUES ('1909848312629018627', '1909848312629018626', 'fundRecords_add', '新增', 'add', '/agent/fundRecords/add', 'plus', 1, 2, 1, 1, NULL, 0);
INSERT INTO `blade_menu`(`id`, `parent_id`, `code`, `name`, `alias`, `path`, `source`, `sort`, `category`, `action`, `is_open`, `remark`, `is_deleted`)
VALUES ('1909848312629018628', '1909848312629018626', 'fundRecords_edit', '修改', 'edit', '/agent/fundRecords/edit', 'form', 2, 2, 2, 1, NULL, 0);
INSERT INTO `blade_menu`(`id`, `parent_id`, `code`, `name`, `alias`, `path`, `source`, `sort`, `category`, `action`, `is_open`, `remark`, `is_deleted`)
VALUES ('1909848312629018629', '1909848312629018626', 'fundRecords_delete', '删除', 'delete', '/api/blade-fundRecords/fundRecords/remove', 'delete', 3, 2, 3, 1, NULL, 0);
INSERT INTO `blade_menu`(`id`, `parent_id`, `code`, `name`, `alias`, `path`, `source`, `sort`, `category`, `action`, `is_open`, `remark`, `is_deleted`)
VALUES ('1909848312629018630', '1909848312629018626', 'fundRecords_view', '查看', 'view', '/agent/fundRecords/view', 'file-text', 4, 2, 2, 1, NULL, 0);
