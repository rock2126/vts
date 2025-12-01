INSERT INTO `blade_menu`(`id`, `parent_id`, `code`, `name`, `alias`, `path`, `source`, `sort`, `category`, `action`, `is_open`, `remark`, `is_deleted`)
VALUES ('1909846288432742402', 1123598815738675201, 'tradeSymbolGroup', '交易品种组', 'menu', '/agent/tradeSymbolGroup', NULL, 1, 1, 0, 1, NULL, 0);
INSERT INTO `blade_menu`(`id`, `parent_id`, `code`, `name`, `alias`, `path`, `source`, `sort`, `category`, `action`, `is_open`, `remark`, `is_deleted`)
VALUES ('1909846288432742403', '1909846288432742402', 'tradeSymbolGroup_add', '新增', 'add', '/agent/tradeSymbolGroup/add', 'plus', 1, 2, 1, 1, NULL, 0);
INSERT INTO `blade_menu`(`id`, `parent_id`, `code`, `name`, `alias`, `path`, `source`, `sort`, `category`, `action`, `is_open`, `remark`, `is_deleted`)
VALUES ('1909846288432742404', '1909846288432742402', 'tradeSymbolGroup_edit', '修改', 'edit', '/agent/tradeSymbolGroup/edit', 'form', 2, 2, 2, 1, NULL, 0);
INSERT INTO `blade_menu`(`id`, `parent_id`, `code`, `name`, `alias`, `path`, `source`, `sort`, `category`, `action`, `is_open`, `remark`, `is_deleted`)
VALUES ('1909846288432742405', '1909846288432742402', 'tradeSymbolGroup_delete', '删除', 'delete', '/api/blade-tradeSymbolGroup/tradeSymbolGroup/remove', 'delete', 3, 2, 3, 1, NULL, 0);
INSERT INTO `blade_menu`(`id`, `parent_id`, `code`, `name`, `alias`, `path`, `source`, `sort`, `category`, `action`, `is_open`, `remark`, `is_deleted`)
VALUES ('1909846288432742406', '1909846288432742402', 'tradeSymbolGroup_view', '查看', 'view', '/agent/tradeSymbolGroup/view', 'file-text', 4, 2, 2, 1, NULL, 0);
