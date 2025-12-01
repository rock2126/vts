INSERT INTO `blade_menu`(`id`, `parent_id`, `code`, `name`, `alias`, `path`, `source`, `sort`, `category`, `action`, `is_open`, `remark`, `is_deleted`)
VALUES ('1909846247840268289', 1123598815738675201, 'tradeAccount', '交易账户', 'menu', '/agent/tradeAccount', NULL, 1, 1, 0, 1, NULL, 0);
INSERT INTO `blade_menu`(`id`, `parent_id`, `code`, `name`, `alias`, `path`, `source`, `sort`, `category`, `action`, `is_open`, `remark`, `is_deleted`)
VALUES ('1909846247840268290', '1909846247840268289', 'tradeAccount_add', '新增', 'add', '/agent/tradeAccount/add', 'plus', 1, 2, 1, 1, NULL, 0);
INSERT INTO `blade_menu`(`id`, `parent_id`, `code`, `name`, `alias`, `path`, `source`, `sort`, `category`, `action`, `is_open`, `remark`, `is_deleted`)
VALUES ('1909846247840268291', '1909846247840268289', 'tradeAccount_edit', '修改', 'edit', '/agent/tradeAccount/edit', 'form', 2, 2, 2, 1, NULL, 0);
INSERT INTO `blade_menu`(`id`, `parent_id`, `code`, `name`, `alias`, `path`, `source`, `sort`, `category`, `action`, `is_open`, `remark`, `is_deleted`)
VALUES ('1909846247840268292', '1909846247840268289', 'tradeAccount_delete', '删除', 'delete', '/api/blade-tradeAccount/tradeAccount/remove', 'delete', 3, 2, 3, 1, NULL, 0);
INSERT INTO `blade_menu`(`id`, `parent_id`, `code`, `name`, `alias`, `path`, `source`, `sort`, `category`, `action`, `is_open`, `remark`, `is_deleted`)
VALUES ('1909846247840268293', '1909846247840268289', 'tradeAccount_view', '查看', 'view', '/agent/tradeAccount/view', 'file-text', 4, 2, 2, 1, NULL, 0);
