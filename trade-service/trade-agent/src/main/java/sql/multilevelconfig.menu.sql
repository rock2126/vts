INSERT INTO `blade_menu`(`id`, `parent_id`, `code`, `name`, `alias`, `path`, `source`, `sort`, `category`, `action`, `is_open`, `remark`, `is_deleted`)
VALUES ('1909846249861922817', 1123598815738675201, 'multiLevelConfig', '代理商多层级配置表', 'menu', '/agent/multiLevelConfig', NULL, 1, 1, 0, 1, NULL, 0);
INSERT INTO `blade_menu`(`id`, `parent_id`, `code`, `name`, `alias`, `path`, `source`, `sort`, `category`, `action`, `is_open`, `remark`, `is_deleted`)
VALUES ('1909846249861922818', '1909846249861922817', 'multiLevelConfig_add', '新增', 'add', '/agent/multiLevelConfig/add', 'plus', 1, 2, 1, 1, NULL, 0);
INSERT INTO `blade_menu`(`id`, `parent_id`, `code`, `name`, `alias`, `path`, `source`, `sort`, `category`, `action`, `is_open`, `remark`, `is_deleted`)
VALUES ('1909846249861922819', '1909846249861922817', 'multiLevelConfig_edit', '修改', 'edit', '/agent/multiLevelConfig/edit', 'form', 2, 2, 2, 1, NULL, 0);
INSERT INTO `blade_menu`(`id`, `parent_id`, `code`, `name`, `alias`, `path`, `source`, `sort`, `category`, `action`, `is_open`, `remark`, `is_deleted`)
VALUES ('1909846249861922820', '1909846249861922817', 'multiLevelConfig_delete', '删除', 'delete', '/api/blade-multiLevelConfig/multiLevelConfig/remove', 'delete', 3, 2, 3, 1, NULL, 0);
INSERT INTO `blade_menu`(`id`, `parent_id`, `code`, `name`, `alias`, `path`, `source`, `sort`, `category`, `action`, `is_open`, `remark`, `is_deleted`)
VALUES ('1909846249861922821', '1909846249861922817', 'multiLevelConfig_view', '查看', 'view', '/agent/multiLevelConfig/view', 'file-text', 4, 2, 2, 1, NULL, 0);
