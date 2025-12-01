INSERT INTO `blade_menu`(`id`, `parent_id`, `code`, `name`, `alias`, `path`, `source`, `sort`, `category`, `action`, `is_open`, `remark`, `is_deleted`)
VALUES ('1906887337522028546', 1123598815738675201, 'datasourceSubAlias', '行情源订阅别名', 'menu', '/market/datasourceSubAlias', NULL, 1, 1, 0, 1, NULL, 0);
INSERT INTO `blade_menu`(`id`, `parent_id`, `code`, `name`, `alias`, `path`, `source`, `sort`, `category`, `action`, `is_open`, `remark`, `is_deleted`)
VALUES ('1906887337522028547', '1906887337522028546', 'datasourceSubAlias_add', '新增', 'add', '/market/datasourceSubAlias/add', 'plus', 1, 2, 1, 1, NULL, 0);
INSERT INTO `blade_menu`(`id`, `parent_id`, `code`, `name`, `alias`, `path`, `source`, `sort`, `category`, `action`, `is_open`, `remark`, `is_deleted`)
VALUES ('1906887337522028548', '1906887337522028546', 'datasourceSubAlias_edit', '修改', 'edit', '/market/datasourceSubAlias/edit', 'form', 2, 2, 2, 1, NULL, 0);
INSERT INTO `blade_menu`(`id`, `parent_id`, `code`, `name`, `alias`, `path`, `source`, `sort`, `category`, `action`, `is_open`, `remark`, `is_deleted`)
VALUES ('1906887337522028549', '1906887337522028546', 'datasourceSubAlias_delete', '删除', 'delete', '/api/trade/datasourceSubAlias/remove', 'delete', 3, 2, 3, 1, NULL, 0);
INSERT INTO `blade_menu`(`id`, `parent_id`, `code`, `name`, `alias`, `path`, `source`, `sort`, `category`, `action`, `is_open`, `remark`, `is_deleted`)
VALUES ('1906887337522028550', '1906887337522028546', 'datasourceSubAlias_view', '查看', 'view', '/market/datasourceSubAlias/view', 'file-text', 4, 2, 2, 1, NULL, 0);
