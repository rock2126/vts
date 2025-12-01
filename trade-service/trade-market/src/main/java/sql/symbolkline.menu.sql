INSERT INTO `blade_menu`(`id`, `parent_id`, `code`, `name`, `alias`, `path`, `source`, `sort`, `category`, `action`, `is_open`, `remark`, `is_deleted`)
VALUES ('1922826919208558593', 1123598815738675201, 'symbolKline', '产品K线数据', 'menu', '/market/symbolKline', NULL, 1, 1, 0, 1, NULL, 0);
INSERT INTO `blade_menu`(`id`, `parent_id`, `code`, `name`, `alias`, `path`, `source`, `sort`, `category`, `action`, `is_open`, `remark`, `is_deleted`)
VALUES ('1922826919208558594', '1922826919208558593', 'symbolKline_add', '新增', 'add', '/market/symbolKline/add', 'plus', 1, 2, 1, 1, NULL, 0);
INSERT INTO `blade_menu`(`id`, `parent_id`, `code`, `name`, `alias`, `path`, `source`, `sort`, `category`, `action`, `is_open`, `remark`, `is_deleted`)
VALUES ('1922826919208558595', '1922826919208558593', 'symbolKline_edit', '修改', 'edit', '/market/symbolKline/edit', 'form', 2, 2, 2, 1, NULL, 0);
INSERT INTO `blade_menu`(`id`, `parent_id`, `code`, `name`, `alias`, `path`, `source`, `sort`, `category`, `action`, `is_open`, `remark`, `is_deleted`)
VALUES ('1922826919208558596', '1922826919208558593', 'symbolKline_delete', '删除', 'delete', '/api/market/symbolKline/remove', 'delete', 3, 2, 3, 1, NULL, 0);
INSERT INTO `blade_menu`(`id`, `parent_id`, `code`, `name`, `alias`, `path`, `source`, `sort`, `category`, `action`, `is_open`, `remark`, `is_deleted`)
VALUES ('1922826919208558597', '1922826919208558593', 'symbolKline_view', '查看', 'view', '/market/symbolKline/view', 'file-text', 4, 2, 2, 1, NULL, 0);
