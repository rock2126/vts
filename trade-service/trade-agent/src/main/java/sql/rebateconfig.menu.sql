INSERT INTO `blade_menu`(`id`, `parent_id`, `code`, `name`, `alias`, `path`, `source`, `sort`, `category`, `action`, `is_open`, `remark`, `is_deleted`)
VALUES ('1909846249216000002', 1123598815738675201, 'rebateConfig', '代理商返佣配置表', 'menu', '/agent/rebateConfig', NULL, 1, 1, 0, 1, NULL, 0);
INSERT INTO `blade_menu`(`id`, `parent_id`, `code`, `name`, `alias`, `path`, `source`, `sort`, `category`, `action`, `is_open`, `remark`, `is_deleted`)
VALUES ('1909846249216000003', '1909846249216000002', 'rebateConfig_add', '新增', 'add', '/agent/rebateConfig/add', 'plus', 1, 2, 1, 1, NULL, 0);
INSERT INTO `blade_menu`(`id`, `parent_id`, `code`, `name`, `alias`, `path`, `source`, `sort`, `category`, `action`, `is_open`, `remark`, `is_deleted`)
VALUES ('1909846249216000004', '1909846249216000002', 'rebateConfig_edit', '修改', 'edit', '/agent/rebateConfig/edit', 'form', 2, 2, 2, 1, NULL, 0);
INSERT INTO `blade_menu`(`id`, `parent_id`, `code`, `name`, `alias`, `path`, `source`, `sort`, `category`, `action`, `is_open`, `remark`, `is_deleted`)
VALUES ('1909846249216000005', '1909846249216000002', 'rebateConfig_delete', '删除', 'delete', '/api/blade-rebateConfig/rebateConfig/remove', 'delete', 3, 2, 3, 1, NULL, 0);
INSERT INTO `blade_menu`(`id`, `parent_id`, `code`, `name`, `alias`, `path`, `source`, `sort`, `category`, `action`, `is_open`, `remark`, `is_deleted`)
VALUES ('1909846249216000006', '1909846249216000002', 'rebateConfig_view', '查看', 'view', '/agent/rebateConfig/view', 'file-text', 4, 2, 2, 1, NULL, 0);
