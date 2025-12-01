INSERT INTO `blade_menu`(`id`, `parent_id`, `code`, `name`, `alias`, `path`, `source`, `sort`, `category`, `action`, `is_open`, `remark`, `is_deleted`)
VALUES ('1895409563259154433', 1123598815738675201, 'platformTradeAmount', '平台交易额记录', 'menu', '/license/platformTradeAmount', NULL, 1, 1, 0, 1, NULL, 0);
INSERT INTO `blade_menu`(`id`, `parent_id`, `code`, `name`, `alias`, `path`, `source`, `sort`, `category`, `action`, `is_open`, `remark`, `is_deleted`)
VALUES ('1895409563259154434', '1895409563259154433', 'platformTradeAmount_add', '新增', 'add', '/license/platformTradeAmount/add', 'plus', 1, 2, 1, 1, NULL, 0);
INSERT INTO `blade_menu`(`id`, `parent_id`, `code`, `name`, `alias`, `path`, `source`, `sort`, `category`, `action`, `is_open`, `remark`, `is_deleted`)
VALUES ('1895409563259154435', '1895409563259154433', 'platformTradeAmount_edit', '修改', 'edit', '/license/platformTradeAmount/edit', 'form', 2, 2, 2, 1, NULL, 0);
INSERT INTO `blade_menu`(`id`, `parent_id`, `code`, `name`, `alias`, `path`, `source`, `sort`, `category`, `action`, `is_open`, `remark`, `is_deleted`)
VALUES ('1895409563259154436', '1895409563259154433', 'platformTradeAmount_delete', '删除', 'delete', '/api/license/platformTradeAmount/remove', 'delete', 3, 2, 3, 1, NULL, 0);
INSERT INTO `blade_menu`(`id`, `parent_id`, `code`, `name`, `alias`, `path`, `source`, `sort`, `category`, `action`, `is_open`, `remark`, `is_deleted`)
VALUES ('1895409563259154437', '1895409563259154433', 'platformTradeAmount_view', '查看', 'view', '/license/platformTradeAmount/view', 'file-text', 4, 2, 2, 1, NULL, 0);
