INSERT INTO `blade_menu`(`id`, `parent_id`, `code`, `name`, `alias`, `path`, `source`, `sort`, `category`, `action`, `is_open`, `remark`, `is_deleted`)
VALUES ('1909846648920588289', 1123598815738675201, 'withdrawalRecord', '提现记录表', 'menu', '/agent/withdrawalRecord', NULL, 1, 1, 0, 1, NULL, 0);
INSERT INTO `blade_menu`(`id`, `parent_id`, `code`, `name`, `alias`, `path`, `source`, `sort`, `category`, `action`, `is_open`, `remark`, `is_deleted`)
VALUES ('1909846648920588290', '1909846648920588289', 'withdrawalRecord_add', '新增', 'add', '/agent/withdrawalRecord/add', 'plus', 1, 2, 1, 1, NULL, 0);
INSERT INTO `blade_menu`(`id`, `parent_id`, `code`, `name`, `alias`, `path`, `source`, `sort`, `category`, `action`, `is_open`, `remark`, `is_deleted`)
VALUES ('1909846648920588291', '1909846648920588289', 'withdrawalRecord_edit', '修改', 'edit', '/agent/withdrawalRecord/edit', 'form', 2, 2, 2, 1, NULL, 0);
INSERT INTO `blade_menu`(`id`, `parent_id`, `code`, `name`, `alias`, `path`, `source`, `sort`, `category`, `action`, `is_open`, `remark`, `is_deleted`)
VALUES ('1909846648920588292', '1909846648920588289', 'withdrawalRecord_delete', '删除', 'delete', '/api/blade-withdrawalRecord/withdrawalRecord/remove', 'delete', 3, 2, 3, 1, NULL, 0);
INSERT INTO `blade_menu`(`id`, `parent_id`, `code`, `name`, `alias`, `path`, `source`, `sort`, `category`, `action`, `is_open`, `remark`, `is_deleted`)
VALUES ('1909846648920588293', '1909846648920588289', 'withdrawalRecord_view', '查看', 'view', '/agent/withdrawalRecord/view', 'file-text', 4, 2, 2, 1, NULL, 0);
