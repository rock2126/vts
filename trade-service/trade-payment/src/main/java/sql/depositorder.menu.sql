INSERT INTO `blade_menu`(`id`, `parent_id`, `code`, `name`, `alias`, `path`, `source`, `sort`, `category`, `action`, `is_open`, `remark`, `is_deleted`)
VALUES ('1866657787566694401', 1123598815738675201, 'DepositOrder', '入金订单表', 'menu', '/payment/DepositOrder', NULL, 1, 1, 0, 1, NULL, 0);
INSERT INTO `blade_menu`(`id`, `parent_id`, `code`, `name`, `alias`, `path`, `source`, `sort`, `category`, `action`, `is_open`, `remark`, `is_deleted`)
VALUES ('1866657787566694402', '1866657787566694401', 'DepositOrder_add', '新增', 'add', '/payment/DepositOrder/add', 'plus', 1, 2, 1, 1, NULL, 0);
INSERT INTO `blade_menu`(`id`, `parent_id`, `code`, `name`, `alias`, `path`, `source`, `sort`, `category`, `action`, `is_open`, `remark`, `is_deleted`)
VALUES ('1866657787566694403', '1866657787566694401', 'DepositOrder_edit', '修改', 'edit', '/payment/DepositOrder/edit', 'form', 2, 2, 2, 1, NULL, 0);
INSERT INTO `blade_menu`(`id`, `parent_id`, `code`, `name`, `alias`, `path`, `source`, `sort`, `category`, `action`, `is_open`, `remark`, `is_deleted`)
VALUES ('1866657787566694404', '1866657787566694401', 'DepositOrder_delete', '删除', 'delete', '/api/blade-DepositOrder/DepositOrder/remove', 'delete', 3, 2, 3, 1, NULL, 0);
INSERT INTO `blade_menu`(`id`, `parent_id`, `code`, `name`, `alias`, `path`, `source`, `sort`, `category`, `action`, `is_open`, `remark`, `is_deleted`)
VALUES ('1866657787566694405', '1866657787566694401', 'DepositOrder_view', '查看', 'view', '/payment/DepositOrder/view', 'file-text', 4, 2, 2, 1, NULL, 0);
