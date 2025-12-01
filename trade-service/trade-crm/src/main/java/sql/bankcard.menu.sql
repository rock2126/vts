INSERT INTO `blade_menu`(`id`, `parent_id`, `code`, `name`, `alias`, `path`, `source`, `sort`, `category`, `action`, `is_open`, `remark`, `is_deleted`)
VALUES ('1789131068088074241', 1123598815738675201, 'bankCard', '银行卡', 'menu', '/crm/bankCard', NULL, 1, 1, 0, 1, NULL, 0);
INSERT INTO `blade_menu`(`id`, `parent_id`, `code`, `name`, `alias`, `path`, `source`, `sort`, `category`, `action`, `is_open`, `remark`, `is_deleted`)
VALUES ('1789131068088074242', '1789131068088074241', 'bankCard_add', '新增', 'add', '/crm/bankCard/add', 'plus', 1, 2, 1, 1, NULL, 0);
INSERT INTO `blade_menu`(`id`, `parent_id`, `code`, `name`, `alias`, `path`, `source`, `sort`, `category`, `action`, `is_open`, `remark`, `is_deleted`)
VALUES ('1789131068088074243', '1789131068088074241', 'bankCard_edit', '修改', 'edit', '/crm/bankCard/edit', 'form', 2, 2, 2, 1, NULL, 0);
INSERT INTO `blade_menu`(`id`, `parent_id`, `code`, `name`, `alias`, `path`, `source`, `sort`, `category`, `action`, `is_open`, `remark`, `is_deleted`)
VALUES ('1789131068088074244', '1789131068088074241', 'bankCard_delete', '删除', 'delete', '/api/crm/bankCard/remove', 'delete', 3, 2, 3, 1, NULL, 0);
INSERT INTO `blade_menu`(`id`, `parent_id`, `code`, `name`, `alias`, `path`, `source`, `sort`, `category`, `action`, `is_open`, `remark`, `is_deleted`)
VALUES ('1789131068088074245', '1789131068088074241', 'bankCard_view', '查看', 'view', '/crm/bankCard/view', 'file-text', 4, 2, 2, 1, NULL, 0);
