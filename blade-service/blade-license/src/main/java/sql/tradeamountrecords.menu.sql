INSERT INTO `blade_menu`(`id`, `parent_id`, `code`, `name`, `alias`, `path`, `source`, `sort`, `category`, `action`, `is_open`, `remark`, `is_deleted`)
VALUES ('1894701363396419585', 1123598815738675201, 'tradeAmountRecords', '交易额记录表', 'menu', '/license/tradeAmountRecords', NULL, 1, 1, 0, 1, NULL, 0);
INSERT INTO `blade_menu`(`id`, `parent_id`, `code`, `name`, `alias`, `path`, `source`, `sort`, `category`, `action`, `is_open`, `remark`, `is_deleted`)
VALUES ('1894701363396419586', '1894701363396419585', 'tradeAmountRecords_add', '新增', 'add', '/license/tradeAmountRecords/add', 'plus', 1, 2, 1, 1, NULL, 0);
INSERT INTO `blade_menu`(`id`, `parent_id`, `code`, `name`, `alias`, `path`, `source`, `sort`, `category`, `action`, `is_open`, `remark`, `is_deleted`)
VALUES ('1894701363396419587', '1894701363396419585', 'tradeAmountRecords_edit', '修改', 'edit', '/license/tradeAmountRecords/edit', 'form', 2, 2, 2, 1, NULL, 0);
INSERT INTO `blade_menu`(`id`, `parent_id`, `code`, `name`, `alias`, `path`, `source`, `sort`, `category`, `action`, `is_open`, `remark`, `is_deleted`)
VALUES ('1894701363396419588', '1894701363396419585', 'tradeAmountRecords_delete', '删除', 'delete', '/api/trade/tradeAmountRecords/remove', 'delete', 3, 2, 3, 1, NULL, 0);
INSERT INTO `blade_menu`(`id`, `parent_id`, `code`, `name`, `alias`, `path`, `source`, `sort`, `category`, `action`, `is_open`, `remark`, `is_deleted`)
VALUES ('1894701363396419589', '1894701363396419585', 'tradeAmountRecords_view', '查看', 'view', '/license/tradeAmountRecords/view', 'file-text', 4, 2, 2, 1, NULL, 0);
