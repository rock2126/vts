INSERT INTO `blade_menu`(`id`, `parent_id`, `code`, `name`, `alias`, `path`, `source`, `sort`, `category`, `action`, `is_open`, `remark`, `is_deleted`)
VALUES ('1812667319450873858', 1123598815738675201, 'followerConfig', '跟单用户配置', 'menu', '/follow/followerConfig', NULL, 1, 1, 0, 1, NULL, 0);
INSERT INTO `blade_menu`(`id`, `parent_id`, `code`, `name`, `alias`, `path`, `source`, `sort`, `category`, `action`, `is_open`, `remark`, `is_deleted`)
VALUES ('1812667319450873859', '1812667319450873858', 'followerConfig_add', '新增', 'add', '/follow/followerConfig/add', 'plus', 1, 2, 1, 1, NULL, 0);
INSERT INTO `blade_menu`(`id`, `parent_id`, `code`, `name`, `alias`, `path`, `source`, `sort`, `category`, `action`, `is_open`, `remark`, `is_deleted`)
VALUES ('1812667319450873860', '1812667319450873858', 'followerConfig_edit', '修改', 'edit', '/follow/followerConfig/edit', 'form', 2, 2, 2, 1, NULL, 0);
INSERT INTO `blade_menu`(`id`, `parent_id`, `code`, `name`, `alias`, `path`, `source`, `sort`, `category`, `action`, `is_open`, `remark`, `is_deleted`)
VALUES ('1812667319450873861', '1812667319450873858', 'followerConfig_delete', '删除', 'delete', '/api/follow/followerConfig/remove', 'delete', 3, 2, 3, 1, NULL, 0);
INSERT INTO `blade_menu`(`id`, `parent_id`, `code`, `name`, `alias`, `path`, `source`, `sort`, `category`, `action`, `is_open`, `remark`, `is_deleted`)
VALUES ('1812667319450873862', '1812667319450873858', 'followerConfig_view', '查看', 'view', '/follow/followerConfig/view', 'file-text', 4, 2, 2, 1, NULL, 0);
