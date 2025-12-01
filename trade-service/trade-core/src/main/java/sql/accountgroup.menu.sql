INSERT INTO `blade_menu`(`id`, `parent_id`, `code`, `name`, `alias`, `path`, `source`, `sort`, `category`, `action`, `is_open`, `remark`, `is_deleted`)
VALUES ('1783422800397185025', 1123598815738675201, 'accountGroup', '交易账户组', 'menu', '/core/accountGroup', NULL, 1, 1, 0, 1, NULL, 0);
INSERT INTO `blade_menu`(`id`, `parent_id`, `code`, `name`, `alias`, `path`, `source`, `sort`, `category`, `action`, `is_open`, `remark`, `is_deleted`)
VALUES ('1783422800397185026', '1783422800397185025', 'accountGroup_add', '新增', 'add', '/core/accountGroup/add', 'plus', 1, 2, 1, 1, NULL, 0);
INSERT INTO `blade_menu`(`id`, `parent_id`, `code`, `name`, `alias`, `path`, `source`, `sort`, `category`, `action`, `is_open`, `remark`, `is_deleted`)
VALUES ('1783422800397185027', '1783422800397185025', 'accountGroup_edit', '修改', 'edit', '/core/accountGroup/edit', 'form', 2, 2, 2, 1, NULL, 0);
INSERT INTO `blade_menu`(`id`, `parent_id`, `code`, `name`, `alias`, `path`, `source`, `sort`, `category`, `action`, `is_open`, `remark`, `is_deleted`)
VALUES ('1783422800397185028', '1783422800397185025', 'accountGroup_delete', '删除', 'delete', '/api/trade/accountGroup/remove', 'delete', 3, 2, 3, 1, NULL, 0);
INSERT INTO `blade_menu`(`id`, `parent_id`, `code`, `name`, `alias`, `path`, `source`, `sort`, `category`, `action`, `is_open`, `remark`, `is_deleted`)
VALUES ('1783422800397185029', '1783422800397185025', 'accountGroup_view', '查看', 'view', '/core/accountGroup/view', 'file-text', 4, 2, 2, 1, NULL, 0);
