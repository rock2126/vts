INSERT INTO `blade_menu`(`id`, `parent_id`, `code`, `name`, `alias`, `path`, `source`, `sort`, `category`, `action`, `is_open`, `remark`, `is_deleted`)
VALUES ('1789131067584757762', 1123598815738675201, 'kycAuth', 'KYC身份认证', 'menu', '/crm/kycAuth', NULL, 1, 1, 0, 1, NULL, 0);
INSERT INTO `blade_menu`(`id`, `parent_id`, `code`, `name`, `alias`, `path`, `source`, `sort`, `category`, `action`, `is_open`, `remark`, `is_deleted`)
VALUES ('1789131067584757763', '1789131067584757762', 'kycAuth_add', '新增', 'add', '/crm/kycAuth/add', 'plus', 1, 2, 1, 1, NULL, 0);
INSERT INTO `blade_menu`(`id`, `parent_id`, `code`, `name`, `alias`, `path`, `source`, `sort`, `category`, `action`, `is_open`, `remark`, `is_deleted`)
VALUES ('1789131067584757764', '1789131067584757762', 'kycAuth_edit', '修改', 'edit', '/crm/kycAuth/edit', 'form', 2, 2, 2, 1, NULL, 0);
INSERT INTO `blade_menu`(`id`, `parent_id`, `code`, `name`, `alias`, `path`, `source`, `sort`, `category`, `action`, `is_open`, `remark`, `is_deleted`)
VALUES ('1789131067584757765', '1789131067584757762', 'kycAuth_delete', '删除', 'delete', '/api/crm/kycAuth/remove', 'delete', 3, 2, 3, 1, NULL, 0);
INSERT INTO `blade_menu`(`id`, `parent_id`, `code`, `name`, `alias`, `path`, `source`, `sort`, `category`, `action`, `is_open`, `remark`, `is_deleted`)
VALUES ('1789131067584757766', '1789131067584757762', 'kycAuth_view', '查看', 'view', '/crm/kycAuth/view', 'file-text', 4, 2, 2, 1, NULL, 0);
