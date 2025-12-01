INSERT INTO `blade_menu`(`id`, `parent_id`, `code`, `name`, `alias`, `path`, `source`, `sort`, `category`, `action`, `is_open`, `remark`, `is_deleted`)
VALUES ('1782968740833472514', 1123598815738675201, 'bagOrder', '持仓订单', 'menu', '/core/bagOrder', NULL, 1, 1, 0, 1, NULL, 0);
INSERT INTO `blade_menu`(`id`, `parent_id`, `code`, `name`, `alias`, `path`, `source`, `sort`, `category`, `action`, `is_open`, `remark`, `is_deleted`)
VALUES ('1782968740833472515', '1782968740833472514', 'bagOrder_add', '新增', 'add', '/core/bagOrder/add', 'plus', 1, 2, 1, 1, NULL, 0);
INSERT INTO `blade_menu`(`id`, `parent_id`, `code`, `name`, `alias`, `path`, `source`, `sort`, `category`, `action`, `is_open`, `remark`, `is_deleted`)
VALUES ('1782968740833472516', '1782968740833472514', 'bagOrder_edit', '修改', 'edit', '/core/bagOrder/edit', 'form', 2, 2, 2, 1, NULL, 0);
INSERT INTO `blade_menu`(`id`, `parent_id`, `code`, `name`, `alias`, `path`, `source`, `sort`, `category`, `action`, `is_open`, `remark`, `is_deleted`)
VALUES ('1782968740833472517', '1782968740833472514', 'bagOrder_delete', '删除', 'delete', '/api/trade/bagOrder/remove', 'delete', 3, 2, 3, 1, NULL, 0);
INSERT INTO `blade_menu`(`id`, `parent_id`, `code`, `name`, `alias`, `path`, `source`, `sort`, `category`, `action`, `is_open`, `remark`, `is_deleted`)
VALUES ('1782968740833472518', '1782968740833472514', 'bagOrder_view', '查看', 'view', '/core/bagOrder/view', 'file-text', 4, 2, 2, 1, NULL, 0);
