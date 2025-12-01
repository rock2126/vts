INSERT INTO `blade_menu`(`id`, `parent_id`, `code`, `name`, `alias`, `path`, `source`, `sort`, `category`, `action`, `is_open`, `remark`, `is_deleted`)
VALUES ('1812667324182048770', 1123598815738675201, 'leadOrders', '带单人订单', 'menu', '/follow/leadOrders', NULL, 1, 1, 0, 1, NULL, 0);
INSERT INTO `blade_menu`(`id`, `parent_id`, `code`, `name`, `alias`, `path`, `source`, `sort`, `category`, `action`, `is_open`, `remark`, `is_deleted`)
VALUES ('1812667324182048771', '1812667324182048770', 'leadOrders_add', '新增', 'add', '/follow/leadOrders/add', 'plus', 1, 2, 1, 1, NULL, 0);
INSERT INTO `blade_menu`(`id`, `parent_id`, `code`, `name`, `alias`, `path`, `source`, `sort`, `category`, `action`, `is_open`, `remark`, `is_deleted`)
VALUES ('1812667324182048772', '1812667324182048770', 'leadOrders_edit', '修改', 'edit', '/follow/leadOrders/edit', 'form', 2, 2, 2, 1, NULL, 0);
INSERT INTO `blade_menu`(`id`, `parent_id`, `code`, `name`, `alias`, `path`, `source`, `sort`, `category`, `action`, `is_open`, `remark`, `is_deleted`)
VALUES ('1812667324182048773', '1812667324182048770', 'leadOrders_delete', '删除', 'delete', '/api/follow/leadOrders/remove', 'delete', 3, 2, 3, 1, NULL, 0);
INSERT INTO `blade_menu`(`id`, `parent_id`, `code`, `name`, `alias`, `path`, `source`, `sort`, `category`, `action`, `is_open`, `remark`, `is_deleted`)
VALUES ('1812667324182048774', '1812667324182048770', 'leadOrders_view', '查看', 'view', '/follow/leadOrders/view', 'file-text', 4, 2, 2, 1, NULL, 0);
