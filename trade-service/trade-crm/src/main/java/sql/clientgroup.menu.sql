INSERT INTO `blade_menu`(`id`, `parent_id`, `code`, `name`, `alias`, `path`, `source`, `sort`, `category`, `action`, `is_open`, `remark`, `is_deleted`)
VALUES ('1792369479674535938', 1123598815738675201, 'clientGroup', '客户用户组', 'menu', '/crm/clientGroup', NULL, 1, 1, 0, 1, NULL, 0);
INSERT INTO `blade_menu`(`id`, `parent_id`, `code`, `name`, `alias`, `path`, `source`, `sort`, `category`, `action`, `is_open`, `remark`, `is_deleted`)
VALUES ('1792369479674535939', '1792369479674535938', 'clientGroup_add', '新增', 'add', '/crm/clientGroup/add', 'plus', 1, 2, 1, 1, NULL, 0);
INSERT INTO `blade_menu`(`id`, `parent_id`, `code`, `name`, `alias`, `path`, `source`, `sort`, `category`, `action`, `is_open`, `remark`, `is_deleted`)
VALUES ('1792369479674535940', '1792369479674535938', 'clientGroup_edit', '修改', 'edit', '/crm/clientGroup/edit', 'form', 2, 2, 2, 1, NULL, 0);
INSERT INTO `blade_menu`(`id`, `parent_id`, `code`, `name`, `alias`, `path`, `source`, `sort`, `category`, `action`, `is_open`, `remark`, `is_deleted`)
VALUES ('1792369479674535941', '1792369479674535938', 'clientGroup_delete', '删除', 'delete', '/api/crm/clientGroup/remove', 'delete', 3, 2, 3, 1, NULL, 0);
INSERT INTO `blade_menu`(`id`, `parent_id`, `code`, `name`, `alias`, `path`, `source`, `sort`, `category`, `action`, `is_open`, `remark`, `is_deleted`)
VALUES ('1792369479674535942', '1792369479674535938', 'clientGroup_view', '查看', 'view', '/crm/clientGroup/view', 'file-text', 4, 2, 2, 1, NULL, 0);
