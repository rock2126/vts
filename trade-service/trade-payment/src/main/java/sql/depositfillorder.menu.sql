INSERT INTO `blade_menu`(`id`, `parent_id`, `code`, `name`, `alias`, `path`, `source`, `sort`, `category`, `action`, `is_open`, `remark`, `is_deleted`)
VALUES ('1867133764709220353', 1123598815738675201, 'depositFillOrder', '入金补单表', 'menu', '/payment/depositFillOrder', NULL, 1, 1, 0, 1, NULL, 0);
INSERT INTO `blade_menu`(`id`, `parent_id`, `code`, `name`, `alias`, `path`, `source`, `sort`, `category`, `action`, `is_open`, `remark`, `is_deleted`)
VALUES ('1867133764709220354', '1867133764709220353', 'depositFillOrder_add', '新增', 'add', '/payment/depositFillOrder/add', 'plus', 1, 2, 1, 1, NULL, 0);
INSERT INTO `blade_menu`(`id`, `parent_id`, `code`, `name`, `alias`, `path`, `source`, `sort`, `category`, `action`, `is_open`, `remark`, `is_deleted`)
VALUES ('1867133764709220355', '1867133764709220353', 'depositFillOrder_edit', '修改', 'edit', '/payment/depositFillOrder/edit', 'form', 2, 2, 2, 1, NULL, 0);
INSERT INTO `blade_menu`(`id`, `parent_id`, `code`, `name`, `alias`, `path`, `source`, `sort`, `category`, `action`, `is_open`, `remark`, `is_deleted`)
VALUES ('1867133764709220356', '1867133764709220353', 'depositFillOrder_delete', '删除', 'delete', '/api/blade-depositFillOrder/depositFillOrder/remove', 'delete', 3, 2, 3, 1, NULL, 0);
INSERT INTO `blade_menu`(`id`, `parent_id`, `code`, `name`, `alias`, `path`, `source`, `sort`, `category`, `action`, `is_open`, `remark`, `is_deleted`)
VALUES ('1867133764709220357', '1867133764709220353', 'depositFillOrder_view', '查看', 'view', '/payment/depositFillOrder/view', 'file-text', 4, 2, 2, 1, NULL, 0);
