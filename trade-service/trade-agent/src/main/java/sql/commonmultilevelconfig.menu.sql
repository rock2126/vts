INSERT INTO `blade_menu`(`id`, `parent_id`, `code`, `name`, `alias`, `path`, `source`, `sort`, `category`, `action`, `is_open`, `remark`, `is_deleted`)
VALUES ('1909818917822513154', 1123598815738675201, 'commonMultiLevelConfig', '代理商公共多层级配置表', 'menu', '/agent/commonMultiLevelConfig', NULL, 1, 1, 0, 1, NULL, 0);
INSERT INTO `blade_menu`(`id`, `parent_id`, `code`, `name`, `alias`, `path`, `source`, `sort`, `category`, `action`, `is_open`, `remark`, `is_deleted`)
VALUES ('1909818917822513155', '1909818917822513154', 'commonMultiLevelConfig_add', '新增', 'add', '/agent/commonMultiLevelConfig/add', 'plus', 1, 2, 1, 1, NULL, 0);
INSERT INTO `blade_menu`(`id`, `parent_id`, `code`, `name`, `alias`, `path`, `source`, `sort`, `category`, `action`, `is_open`, `remark`, `is_deleted`)
VALUES ('1909818917822513156', '1909818917822513154', 'commonMultiLevelConfig_edit', '修改', 'edit', '/agent/commonMultiLevelConfig/edit', 'form', 2, 2, 2, 1, NULL, 0);
INSERT INTO `blade_menu`(`id`, `parent_id`, `code`, `name`, `alias`, `path`, `source`, `sort`, `category`, `action`, `is_open`, `remark`, `is_deleted`)
VALUES ('1909818917822513157', '1909818917822513154', 'commonMultiLevelConfig_delete', '删除', 'delete', '/api/blade-commonMultiLevelConfig/commonMultiLevelConfig/remove', 'delete', 3, 2, 3, 1, NULL, 0);
INSERT INTO `blade_menu`(`id`, `parent_id`, `code`, `name`, `alias`, `path`, `source`, `sort`, `category`, `action`, `is_open`, `remark`, `is_deleted`)
VALUES ('1909818917822513158', '1909818917822513154', 'commonMultiLevelConfig_view', '查看', 'view', '/agent/commonMultiLevelConfig/view', 'file-text', 4, 2, 2, 1, NULL, 0);
