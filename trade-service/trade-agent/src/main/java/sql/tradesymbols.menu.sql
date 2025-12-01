INSERT INTO `blade_menu`(`id`, `parent_id`, `code`, `name`, `alias`, `path`, `source`, `sort`, `category`, `action`, `is_open`, `remark`, `is_deleted`)
VALUES ('1909846246460342274', 1123598815738675201, 'tradeSymbols', '交易品种', 'menu', '/agent/tradeSymbols', NULL, 1, 1, 0, 1, NULL, 0);
INSERT INTO `blade_menu`(`id`, `parent_id`, `code`, `name`, `alias`, `path`, `source`, `sort`, `category`, `action`, `is_open`, `remark`, `is_deleted`)
VALUES ('1909846246460342275', '1909846246460342274', 'tradeSymbols_add', '新增', 'add', '/agent/tradeSymbols/add', 'plus', 1, 2, 1, 1, NULL, 0);
INSERT INTO `blade_menu`(`id`, `parent_id`, `code`, `name`, `alias`, `path`, `source`, `sort`, `category`, `action`, `is_open`, `remark`, `is_deleted`)
VALUES ('1909846246460342276', '1909846246460342274', 'tradeSymbols_edit', '修改', 'edit', '/agent/tradeSymbols/edit', 'form', 2, 2, 2, 1, NULL, 0);
INSERT INTO `blade_menu`(`id`, `parent_id`, `code`, `name`, `alias`, `path`, `source`, `sort`, `category`, `action`, `is_open`, `remark`, `is_deleted`)
VALUES ('1909846246460342277', '1909846246460342274', 'tradeSymbols_delete', '删除', 'delete', '/api/blade-tradeSymbols/tradeSymbols/remove', 'delete', 3, 2, 3, 1, NULL, 0);
INSERT INTO `blade_menu`(`id`, `parent_id`, `code`, `name`, `alias`, `path`, `source`, `sort`, `category`, `action`, `is_open`, `remark`, `is_deleted`)
VALUES ('1909846246460342278', '1909846246460342274', 'tradeSymbols_view', '查看', 'view', '/agent/tradeSymbols/view', 'file-text', 4, 2, 2, 1, NULL, 0);
