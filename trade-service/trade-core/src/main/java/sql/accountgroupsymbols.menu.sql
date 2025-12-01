INSERT INTO `blade_menu`(`id`, `parent_id`, `code`, `name`, `alias`, `path`, `source`, `sort`, `category`, `action`, `is_open`, `remark`, `is_deleted`)
VALUES ('1783424412637265921', 1123598815738675201, 'accountGroupSymbols', '交易账户组关联产品', 'menu', '/core/accountGroupSymbols', NULL, 1, 1, 0, 1, NULL, 0);
INSERT INTO `blade_menu`(`id`, `parent_id`, `code`, `name`, `alias`, `path`, `source`, `sort`, `category`, `action`, `is_open`, `remark`, `is_deleted`)
VALUES ('1783424412637265922', '1783424412637265921', 'accountGroupSymbols_add', '新增', 'add', '/core/accountGroupSymbols/add', 'plus', 1, 2, 1, 1, NULL, 0);
INSERT INTO `blade_menu`(`id`, `parent_id`, `code`, `name`, `alias`, `path`, `source`, `sort`, `category`, `action`, `is_open`, `remark`, `is_deleted`)
VALUES ('1783424412637265923', '1783424412637265921', 'accountGroupSymbols_edit', '修改', 'edit', '/core/accountGroupSymbols/edit', 'form', 2, 2, 2, 1, NULL, 0);
INSERT INTO `blade_menu`(`id`, `parent_id`, `code`, `name`, `alias`, `path`, `source`, `sort`, `category`, `action`, `is_open`, `remark`, `is_deleted`)
VALUES ('1783424412637265924', '1783424412637265921', 'accountGroupSymbols_delete', '删除', 'delete', '/api/trade/accountGroupSymbols/remove', 'delete', 3, 2, 3, 1, NULL, 0);
INSERT INTO `blade_menu`(`id`, `parent_id`, `code`, `name`, `alias`, `path`, `source`, `sort`, `category`, `action`, `is_open`, `remark`, `is_deleted`)
VALUES ('1783424412637265925', '1783424412637265921', 'accountGroupSymbols_view', '查看', 'view', '/core/accountGroupSymbols/view', 'file-text', 4, 2, 2, 1, NULL, 0);
