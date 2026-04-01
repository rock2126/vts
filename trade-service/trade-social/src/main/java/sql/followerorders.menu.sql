INSERT INTO `blade_menu`(`id`, `parent_id`, `code`, `name`, `alias`, `path`, `source`, `sort`, `category`, `action`, `is_open`, `remark`, `is_deleted`)
VALUES ('1812667320939851778', 1123598815738675201, 'followerOrders', '跟单人订单', 'menu', '/follow/followerOrders', NULL, 1, 1, 0, 1, NULL, 0);
INSERT INTO `blade_menu`(`id`, `parent_id`, `code`, `name`, `alias`, `path`, `source`, `sort`, `category`, `action`, `is_open`, `remark`, `is_deleted`)
VALUES ('1812667320939851779', '1812667320939851778', 'followerOrders_add', '新增', 'add', '/follow/followerOrders/add', 'plus', 1, 2, 1, 1, NULL, 0);
INSERT INTO `blade_menu`(`id`, `parent_id`, `code`, `name`, `alias`, `path`, `source`, `sort`, `category`, `action`, `is_open`, `remark`, `is_deleted`)
VALUES ('1812667320939851780', '1812667320939851778', 'followerOrders_edit', '修改', 'edit', '/follow/followerOrders/edit', 'form', 2, 2, 2, 1, NULL, 0);
INSERT INTO `blade_menu`(`id`, `parent_id`, `code`, `name`, `alias`, `path`, `source`, `sort`, `category`, `action`, `is_open`, `remark`, `is_deleted`)
VALUES ('1812667320939851781', '1812667320939851778', 'followerOrders_delete', '删除', 'delete', '/api/follow/followerOrders/remove', 'delete', 3, 2, 3, 1, NULL, 0);
INSERT INTO `blade_menu`(`id`, `parent_id`, `code`, `name`, `alias`, `path`, `source`, `sort`, `category`, `action`, `is_open`, `remark`, `is_deleted`)
VALUES ('1812667320939851782', '1812667320939851778', 'followerOrders_view', '查看', 'view', '/follow/followerOrders/view', 'file-text', 4, 2, 2, 1, NULL, 0);
