INSERT INTO `blade_menu`(`id`, `parent_id`, `code`, `name`, `alias`, `path`, `source`, `sort`, `category`, `action`, `is_open`, `remark`, `is_deleted`)
VALUES ('1909847503447113730', 1123598815738675201, 'accountGroup', '账户组', 'menu', '/agent/accountGroup', NULL, 1, 1, 0, 1, NULL, 0);
INSERT INTO `blade_menu`(`id`, `parent_id`, `code`, `name`, `alias`, `path`, `source`, `sort`, `category`, `action`, `is_open`, `remark`, `is_deleted`)
VALUES ('1909847503447113731', '1909847503447113730', 'accountGroup_add', '新增', 'add', '/agent/accountGroup/add', 'plus', 1, 2, 1, 1, NULL, 0);
INSERT INTO `blade_menu`(`id`, `parent_id`, `code`, `name`, `alias`, `path`, `source`, `sort`, `category`, `action`, `is_open`, `remark`, `is_deleted`)
VALUES ('1909847503447113732', '1909847503447113730', 'accountGroup_edit', '修改', 'edit', '/agent/accountGroup/edit', 'form', 2, 2, 2, 1, NULL, 0);
INSERT INTO `blade_menu`(`id`, `parent_id`, `code`, `name`, `alias`, `path`, `source`, `sort`, `category`, `action`, `is_open`, `remark`, `is_deleted`)
VALUES ('1909847503447113733', '1909847503447113730', 'accountGroup_delete', '删除', 'delete', '/api/blade-accountGroup/accountGroup/remove', 'delete', 3, 2, 3, 1, NULL, 0);
INSERT INTO `blade_menu`(`id`, `parent_id`, `code`, `name`, `alias`, `path`, `source`, `sort`, `category`, `action`, `is_open`, `remark`, `is_deleted`)
VALUES ('1909847503447113734', '1909847503447113730', 'accountGroup_view', '查看', 'view', '/agent/accountGroup/view', 'file-text', 4, 2, 2, 1, NULL, 0);
