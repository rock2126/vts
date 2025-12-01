INSERT INTO `blade_menu`(`id`, `parent_id`, `code`, `name`, `alias`, `path`, `source`, `sort`, `category`, `action`, `is_open`, `remark`, `is_deleted`)
VALUES ('1909846251183128578', 1123598815738675201, 'levelConfig', '代理商等级配置表', 'menu', '/agent/levelConfig', NULL, 1, 1, 0, 1, NULL, 0);
INSERT INTO `blade_menu`(`id`, `parent_id`, `code`, `name`, `alias`, `path`, `source`, `sort`, `category`, `action`, `is_open`, `remark`, `is_deleted`)
VALUES ('1909846251183128579', '1909846251183128578', 'levelConfig_add', '新增', 'add', '/agent/levelConfig/add', 'plus', 1, 2, 1, 1, NULL, 0);
INSERT INTO `blade_menu`(`id`, `parent_id`, `code`, `name`, `alias`, `path`, `source`, `sort`, `category`, `action`, `is_open`, `remark`, `is_deleted`)
VALUES ('1909846251183128580', '1909846251183128578', 'levelConfig_edit', '修改', 'edit', '/agent/levelConfig/edit', 'form', 2, 2, 2, 1, NULL, 0);
INSERT INTO `blade_menu`(`id`, `parent_id`, `code`, `name`, `alias`, `path`, `source`, `sort`, `category`, `action`, `is_open`, `remark`, `is_deleted`)
VALUES ('1909846251183128581', '1909846251183128578', 'levelConfig_delete', '删除', 'delete', '/api/blade-levelConfig/levelConfig/remove', 'delete', 3, 2, 3, 1, NULL, 0);
INSERT INTO `blade_menu`(`id`, `parent_id`, `code`, `name`, `alias`, `path`, `source`, `sort`, `category`, `action`, `is_open`, `remark`, `is_deleted`)
VALUES ('1909846251183128582', '1909846251183128578', 'levelConfig_view', '查看', 'view', '/agent/levelConfig/view', 'file-text', 4, 2, 2, 1, NULL, 0);
