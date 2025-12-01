INSERT INTO `blade_menu`(`id`, `parent_id`, `code`, `name`, `alias`, `path`, `source`, `sort`, `category`, `action`, `is_open`, `remark`, `is_deleted`)
VALUES ('1866739889905672193', 1123598815738675201, 'withdrawalAddress', '用户出金地址管理表', 'menu', '/payment/withdrawalAddress', NULL, 1, 1, 0, 1, NULL, 0);
INSERT INTO `blade_menu`(`id`, `parent_id`, `code`, `name`, `alias`, `path`, `source`, `sort`, `category`, `action`, `is_open`, `remark`, `is_deleted`)
VALUES ('1866739889905672194', '1866739889905672193', 'withdrawalAddress_add', '新增', 'add', '/payment/withdrawalAddress/add', 'plus', 1, 2, 1, 1, NULL, 0);
INSERT INTO `blade_menu`(`id`, `parent_id`, `code`, `name`, `alias`, `path`, `source`, `sort`, `category`, `action`, `is_open`, `remark`, `is_deleted`)
VALUES ('1866739889905672195', '1866739889905672193', 'withdrawalAddress_edit', '修改', 'edit', '/payment/withdrawalAddress/edit', 'form', 2, 2, 2, 1, NULL, 0);
INSERT INTO `blade_menu`(`id`, `parent_id`, `code`, `name`, `alias`, `path`, `source`, `sort`, `category`, `action`, `is_open`, `remark`, `is_deleted`)
VALUES ('1866739889905672196', '1866739889905672193', 'withdrawalAddress_delete', '删除', 'delete', '/api/blade-withdrawalAddress/withdrawalAddress/remove', 'delete', 3, 2, 3, 1, NULL, 0);
INSERT INTO `blade_menu`(`id`, `parent_id`, `code`, `name`, `alias`, `path`, `source`, `sort`, `category`, `action`, `is_open`, `remark`, `is_deleted`)
VALUES ('1866739889905672197', '1866739889905672193', 'withdrawalAddress_view', '查看', 'view', '/payment/withdrawalAddress/view', 'file-text', 4, 2, 2, 1, NULL, 0);
