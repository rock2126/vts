INSERT INTO `blade_menu`(`id`, `parent_id`, `code`, `name`, `alias`, `path`, `source`, `sort`, `category`, `action`, `is_open`, `remark`, `is_deleted`)
VALUES ('1866739889255555074', 1123598815738675201, 'withdrawalOrder', '出金订单管理表', 'menu', '/payment/withdrawalOrder', NULL, 1, 1, 0, 1, NULL, 0);
INSERT INTO `blade_menu`(`id`, `parent_id`, `code`, `name`, `alias`, `path`, `source`, `sort`, `category`, `action`, `is_open`, `remark`, `is_deleted`)
VALUES ('1866739889255555075', '1866739889255555074', 'withdrawalOrder_add', '新增', 'add', '/payment/withdrawalOrder/add', 'plus', 1, 2, 1, 1, NULL, 0);
INSERT INTO `blade_menu`(`id`, `parent_id`, `code`, `name`, `alias`, `path`, `source`, `sort`, `category`, `action`, `is_open`, `remark`, `is_deleted`)
VALUES ('1866739889255555076', '1866739889255555074', 'withdrawalOrder_edit', '修改', 'edit', '/payment/withdrawalOrder/edit', 'form', 2, 2, 2, 1, NULL, 0);
INSERT INTO `blade_menu`(`id`, `parent_id`, `code`, `name`, `alias`, `path`, `source`, `sort`, `category`, `action`, `is_open`, `remark`, `is_deleted`)
VALUES ('1866739889255555077', '1866739889255555074', 'withdrawalOrder_delete', '删除', 'delete', '/api/blade-withdrawalOrder/withdrawalOrder/remove', 'delete', 3, 2, 3, 1, NULL, 0);
INSERT INTO `blade_menu`(`id`, `parent_id`, `code`, `name`, `alias`, `path`, `source`, `sort`, `category`, `action`, `is_open`, `remark`, `is_deleted`)
VALUES ('1866739889255555078', '1866739889255555074', 'withdrawalOrder_view', '查看', 'view', '/payment/withdrawalOrder/view', 'file-text', 4, 2, 2, 1, NULL, 0);
