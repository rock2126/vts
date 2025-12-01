INSERT INTO `blade_menu`(`id`, `parent_id`, `code`, `name`, `alias`, `path`, `source`, `sort`, `category`, `action`, `is_open`, `remark`, `is_deleted`)
VALUES ('1888883661251555330', 1123598815738675201, 'delayUser', '交易延迟用户记录', 'menu', '/core/delayUser', NULL, 1, 1, 0, 1, NULL, 0);
INSERT INTO `blade_menu`(`id`, `parent_id`, `code`, `name`, `alias`, `path`, `source`, `sort`, `category`, `action`, `is_open`, `remark`, `is_deleted`)
VALUES ('1888883661251555331', '1888883661251555330', 'delayUser_add', '新增', 'add', '/core/delayUser/add', 'plus', 1, 2, 1, 1, NULL, 0);
INSERT INTO `blade_menu`(`id`, `parent_id`, `code`, `name`, `alias`, `path`, `source`, `sort`, `category`, `action`, `is_open`, `remark`, `is_deleted`)
VALUES ('1888883661251555332', '1888883661251555330', 'delayUser_edit', '修改', 'edit', '/core/delayUser/edit', 'form', 2, 2, 2, 1, NULL, 0);
INSERT INTO `blade_menu`(`id`, `parent_id`, `code`, `name`, `alias`, `path`, `source`, `sort`, `category`, `action`, `is_open`, `remark`, `is_deleted`)
VALUES ('1888883661251555333', '1888883661251555330', 'delayUser_delete', '删除', 'delete', '/api/trade/delayUser/remove', 'delete', 3, 2, 3, 1, NULL, 0);
INSERT INTO `blade_menu`(`id`, `parent_id`, `code`, `name`, `alias`, `path`, `source`, `sort`, `category`, `action`, `is_open`, `remark`, `is_deleted`)
VALUES ('1888883661251555334', '1888883661251555330', 'delayUser_view', '查看', 'view', '/core/delayUser/view', 'file-text', 4, 2, 2, 1, NULL, 0);
