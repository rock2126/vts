INSERT INTO `blade_menu`(`id`, `parent_id`, `code`, `name`, `alias`, `path`, `source`, `sort`, `category`, `action`, `is_open`, `remark`, `is_deleted`)
VALUES ('1782987373383069698', 1123598815738675201, 'symbolGroup', '交易品种组', 'menu', '/core/symbolGroup', NULL, 1, 1, 0, 1, NULL, 0);
INSERT INTO `blade_menu`(`id`, `parent_id`, `code`, `name`, `alias`, `path`, `source`, `sort`, `category`, `action`, `is_open`, `remark`, `is_deleted`)
VALUES ('1782987373383069699', '1782987373383069698', 'symbolGroup_add', '新增', 'add', '/core/symbolGroup/add', 'plus', 1, 2, 1, 1, NULL, 0);
INSERT INTO `blade_menu`(`id`, `parent_id`, `code`, `name`, `alias`, `path`, `source`, `sort`, `category`, `action`, `is_open`, `remark`, `is_deleted`)
VALUES ('1782987373383069700', '1782987373383069698', 'symbolGroup_edit', '修改', 'edit', '/core/symbolGroup/edit', 'form', 2, 2, 2, 1, NULL, 0);
INSERT INTO `blade_menu`(`id`, `parent_id`, `code`, `name`, `alias`, `path`, `source`, `sort`, `category`, `action`, `is_open`, `remark`, `is_deleted`)
VALUES ('1782987373383069701', '1782987373383069698', 'symbolGroup_delete', '删除', 'delete', '/api/trade/symbolGroup/remove', 'delete', 3, 2, 3, 1, NULL, 0);
INSERT INTO `blade_menu`(`id`, `parent_id`, `code`, `name`, `alias`, `path`, `source`, `sort`, `category`, `action`, `is_open`, `remark`, `is_deleted`)
VALUES ('1782987373383069702', '1782987373383069698', 'symbolGroup_view', '查看', 'view', '/core/symbolGroup/view', 'file-text', 4, 2, 2, 1, NULL, 0);
