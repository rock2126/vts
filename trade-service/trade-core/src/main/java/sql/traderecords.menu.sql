INSERT INTO `blade_menu`(`id`, `parent_id`, `code`, `name`, `alias`, `path`, `source`, `sort`, `category`, `action`, `is_open`, `remark`, `is_deleted`)
VALUES ('1782968742184038401', 1123598815738675201, 'tradeRecords', '成交记录', 'menu', '/core/tradeRecords', NULL, 1, 1, 0, 1, NULL, 0);
INSERT INTO `blade_menu`(`id`, `parent_id`, `code`, `name`, `alias`, `path`, `source`, `sort`, `category`, `action`, `is_open`, `remark`, `is_deleted`)
VALUES ('1782968742184038402', '1782968742184038401', 'tradeRecords_add', '新增', 'add', '/core/tradeRecords/add', 'plus', 1, 2, 1, 1, NULL, 0);
INSERT INTO `blade_menu`(`id`, `parent_id`, `code`, `name`, `alias`, `path`, `source`, `sort`, `category`, `action`, `is_open`, `remark`, `is_deleted`)
VALUES ('1782968742184038403', '1782968742184038401', 'tradeRecords_edit', '修改', 'edit', '/core/tradeRecords/edit', 'form', 2, 2, 2, 1, NULL, 0);
INSERT INTO `blade_menu`(`id`, `parent_id`, `code`, `name`, `alias`, `path`, `source`, `sort`, `category`, `action`, `is_open`, `remark`, `is_deleted`)
VALUES ('1782968742184038404', '1782968742184038401', 'tradeRecords_delete', '删除', 'delete', '/api/trade/tradeRecords/remove', 'delete', 3, 2, 3, 1, NULL, 0);
INSERT INTO `blade_menu`(`id`, `parent_id`, `code`, `name`, `alias`, `path`, `source`, `sort`, `category`, `action`, `is_open`, `remark`, `is_deleted`)
VALUES ('1782968742184038405', '1782968742184038401', 'tradeRecords_view', '查看', 'view', '/core/tradeRecords/view', 'file-text', 4, 2, 2, 1, NULL, 0);
