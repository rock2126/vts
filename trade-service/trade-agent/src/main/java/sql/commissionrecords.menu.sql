INSERT INTO `blade_menu`(`id`, `parent_id`, `code`, `name`, `alias`, `path`, `source`, `sort`, `category`, `action`, `is_open`, `remark`, `is_deleted`)
VALUES ('1909846250524622849', 1123598815738675201, 'commissionRecords', '代理商返佣记录表', 'menu', '/agent/commissionRecords', NULL, 1, 1, 0, 1, NULL, 0);
INSERT INTO `blade_menu`(`id`, `parent_id`, `code`, `name`, `alias`, `path`, `source`, `sort`, `category`, `action`, `is_open`, `remark`, `is_deleted`)
VALUES ('1909846250524622850', '1909846250524622849', 'commissionRecords_add', '新增', 'add', '/agent/commissionRecords/add', 'plus', 1, 2, 1, 1, NULL, 0);
INSERT INTO `blade_menu`(`id`, `parent_id`, `code`, `name`, `alias`, `path`, `source`, `sort`, `category`, `action`, `is_open`, `remark`, `is_deleted`)
VALUES ('1909846250524622851', '1909846250524622849', 'commissionRecords_edit', '修改', 'edit', '/agent/commissionRecords/edit', 'form', 2, 2, 2, 1, NULL, 0);
INSERT INTO `blade_menu`(`id`, `parent_id`, `code`, `name`, `alias`, `path`, `source`, `sort`, `category`, `action`, `is_open`, `remark`, `is_deleted`)
VALUES ('1909846250524622852', '1909846250524622849', 'commissionRecords_delete', '删除', 'delete', '/api/blade-commissionRecords/commissionRecords/remove', 'delete', 3, 2, 3, 1, NULL, 0);
INSERT INTO `blade_menu`(`id`, `parent_id`, `code`, `name`, `alias`, `path`, `source`, `sort`, `category`, `action`, `is_open`, `remark`, `is_deleted`)
VALUES ('1909846250524622853', '1909846250524622849', 'commissionRecords_view', '查看', 'view', '/agent/commissionRecords/view', 'file-text', 4, 2, 2, 1, NULL, 0);
