INSERT INTO `blade_menu`(`id`, `parent_id`, `code`, `name`, `alias`, `path`, `source`, `sort`, `category`, `action`, `is_open`, `remark`, `is_deleted`)
VALUES ('1866684943801851906', 1123598815738675201, 'rechargeAddress', '用户充值地址表', 'menu', '/payment/rechargeAddress', NULL, 1, 1, 0, 1, NULL, 0);
INSERT INTO `blade_menu`(`id`, `parent_id`, `code`, `name`, `alias`, `path`, `source`, `sort`, `category`, `action`, `is_open`, `remark`, `is_deleted`)
VALUES ('1866684943801851907', '1866684943801851906', 'rechargeAddress_add', '新增', 'add', '/payment/rechargeAddress/add', 'plus', 1, 2, 1, 1, NULL, 0);
INSERT INTO `blade_menu`(`id`, `parent_id`, `code`, `name`, `alias`, `path`, `source`, `sort`, `category`, `action`, `is_open`, `remark`, `is_deleted`)
VALUES ('1866684943801851908', '1866684943801851906', 'rechargeAddress_edit', '修改', 'edit', '/payment/rechargeAddress/edit', 'form', 2, 2, 2, 1, NULL, 0);
INSERT INTO `blade_menu`(`id`, `parent_id`, `code`, `name`, `alias`, `path`, `source`, `sort`, `category`, `action`, `is_open`, `remark`, `is_deleted`)
VALUES ('1866684943801851909', '1866684943801851906', 'rechargeAddress_delete', '删除', 'delete', '/api/blade-rechargeAddress/rechargeAddress/remove', 'delete', 3, 2, 3, 1, NULL, 0);
INSERT INTO `blade_menu`(`id`, `parent_id`, `code`, `name`, `alias`, `path`, `source`, `sort`, `category`, `action`, `is_open`, `remark`, `is_deleted`)
VALUES ('1866684943801851910', '1866684943801851906', 'rechargeAddress_view', '查看', 'view', '/payment/rechargeAddress/view', 'file-text', 4, 2, 2, 1, NULL, 0);
