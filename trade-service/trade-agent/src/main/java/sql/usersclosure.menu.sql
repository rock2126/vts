INSERT INTO `blade_menu`(`id`, `parent_id`, `code`, `name`, `alias`, `path`, `source`, `sort`, `category`, `action`, `is_open`, `remark`, `is_deleted`)
VALUES ('1909846287199617026', 1123598815738675201, 'usersClosure', '代理商闭包表', 'menu', '/agent/usersClosure', NULL, 1, 1, 0, 1, NULL, 0);
INSERT INTO `blade_menu`(`id`, `parent_id`, `code`, `name`, `alias`, `path`, `source`, `sort`, `category`, `action`, `is_open`, `remark`, `is_deleted`)
VALUES ('1909846287199617027', '1909846287199617026', 'usersClosure_add', '新增', 'add', '/agent/usersClosure/add', 'plus', 1, 2, 1, 1, NULL, 0);
INSERT INTO `blade_menu`(`id`, `parent_id`, `code`, `name`, `alias`, `path`, `source`, `sort`, `category`, `action`, `is_open`, `remark`, `is_deleted`)
VALUES ('1909846287199617028', '1909846287199617026', 'usersClosure_edit', '修改', 'edit', '/agent/usersClosure/edit', 'form', 2, 2, 2, 1, NULL, 0);
INSERT INTO `blade_menu`(`id`, `parent_id`, `code`, `name`, `alias`, `path`, `source`, `sort`, `category`, `action`, `is_open`, `remark`, `is_deleted`)
VALUES ('1909846287199617029', '1909846287199617026', 'usersClosure_delete', '删除', 'delete', '/api/blade-usersClosure/usersClosure/remove', 'delete', 3, 2, 3, 1, NULL, 0);
INSERT INTO `blade_menu`(`id`, `parent_id`, `code`, `name`, `alias`, `path`, `source`, `sort`, `category`, `action`, `is_open`, `remark`, `is_deleted`)
VALUES ('1909846287199617030', '1909846287199617026', 'usersClosure_view', '查看', 'view', '/agent/usersClosure/view', 'file-text', 4, 2, 2, 1, NULL, 0);
