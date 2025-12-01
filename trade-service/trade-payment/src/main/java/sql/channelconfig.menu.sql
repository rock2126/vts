INSERT INTO `blade_menu`(`id`, `parent_id`, `code`, `name`, `alias`, `path`, `source`, `sort`, `category`, `action`, `is_open`, `remark`, `is_deleted`)
VALUES ('1866310672462163970', 1123598815738675201, 'channelConfig', '渠道管理配置表', 'menu', '/channelConfig/channelConfig', NULL, 1, 1, 0, 1, NULL, 0);
INSERT INTO `blade_menu`(`id`, `parent_id`, `code`, `name`, `alias`, `path`, `source`, `sort`, `category`, `action`, `is_open`, `remark`, `is_deleted`)
VALUES ('1866310672462163971', '1866310672462163970', 'channelConfig_add', '新增', 'add', '/channelConfig/channelConfig/add', 'plus', 1, 2, 1, 1, NULL, 0);
INSERT INTO `blade_menu`(`id`, `parent_id`, `code`, `name`, `alias`, `path`, `source`, `sort`, `category`, `action`, `is_open`, `remark`, `is_deleted`)
VALUES ('1866310672462163972', '1866310672462163970', 'channelConfig_edit', '修改', 'edit', '/channelConfig/channelConfig/edit', 'form', 2, 2, 2, 1, NULL, 0);
INSERT INTO `blade_menu`(`id`, `parent_id`, `code`, `name`, `alias`, `path`, `source`, `sort`, `category`, `action`, `is_open`, `remark`, `is_deleted`)
VALUES ('1866310672462163973', '1866310672462163970', 'channelConfig_delete', '删除', 'delete', '/api/blade-channelConfig/channelConfig/remove', 'delete', 3, 2, 3, 1, NULL, 0);
INSERT INTO `blade_menu`(`id`, `parent_id`, `code`, `name`, `alias`, `path`, `source`, `sort`, `category`, `action`, `is_open`, `remark`, `is_deleted`)
VALUES ('1866310672462163974', '1866310672462163970', 'channelConfig_view', '查看', 'view', '/channelConfig/channelConfig/view', 'file-text', 4, 2, 2, 1, NULL, 0);
