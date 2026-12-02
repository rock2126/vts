 INSERT INTO `blade_menu`(`id`, `parent_id`, `code`, `name`, `alias`, `path`, `source`, `sort`, `category`, `action`, `is_open`, `remark`, `is_deleted`)
VALUES ('1906653856888066050', 1123598815738675201, 'quoteSource', '行情源配置', 'menu', '/market/quoteSource', NULL, 1, 1, 0, 1, NULL, 0);
INSERT INTO `blade_menu`(`id`, `parent_id`, `code`, `name`, `alias`, `path`, `source`, `sort`, `category`, `action`, `is_open`, `remark`, `is_deleted`)
VALUES ('1906653856888066051', '1906653856888066050', 'quoteSource_add', '新增', 'add', '/market/quoteSource/add', 'plus', 1, 2, 1, 1, NULL, 0);
INSERT INTO `blade_menu`(`id`, `parent_id`, `code`, `name`, `alias`, `path`, `source`, `sort`, `category`, `action`, `is_open`, `remark`, `is_deleted`)
VALUES ('1906653856888066052', '1906653856888066050', 'quoteSource_edit', '修改', 'edit', '/market/quoteSource/edit', 'form', 2, 2, 2, 1, NULL, 0);
INSERT INTO `blade_menu`(`id`, `parent_id`, `code`, `name`, `alias`, `path`, `source`, `sort`, `category`, `action`, `is_open`, `remark`, `is_deleted`)
VALUES ('1906653856888066053', '1906653856888066050', 'quoteSource_delete', '删除', 'delete', '/api/trade/quoteSource/remove', 'delete', 3, 2, 3, 1, NULL, 0);
INSERT INTO `blade_menu`(`id`, `parent_id`, `code`, `name`, `alias`, `path`, `source`, `sort`, `category`, `action`, `is_open`, `remark`, `is_deleted`)
VALUES ('1906653856888066054', '1906653856888066050', 'quoteSource_view', '查看', 'view', '/market/quoteSource/view', 'file-text', 4, 2, 2, 1, NULL, 0);
