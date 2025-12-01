INSERT INTO `blade_menu`(`id`, `parent_id`, `code`, `name`, `alias`, `path`, `source`, `sort`, `category`, `action`, `is_open`, `remark`, `is_deleted`)
VALUES ('1867133765225119746', 1123598815738675201, 'callbackLog', '充提提币订单回调日志表', 'menu', '/payment/callbackLog', NULL, 1, 1, 0, 1, NULL, 0);
INSERT INTO `blade_menu`(`id`, `parent_id`, `code`, `name`, `alias`, `path`, `source`, `sort`, `category`, `action`, `is_open`, `remark`, `is_deleted`)
VALUES ('1867133765225119747', '1867133765225119746', 'callbackLog_add', '新增', 'add', '/payment/callbackLog/add', 'plus', 1, 2, 1, 1, NULL, 0);
INSERT INTO `blade_menu`(`id`, `parent_id`, `code`, `name`, `alias`, `path`, `source`, `sort`, `category`, `action`, `is_open`, `remark`, `is_deleted`)
VALUES ('1867133765225119748', '1867133765225119746', 'callbackLog_edit', '修改', 'edit', '/payment/callbackLog/edit', 'form', 2, 2, 2, 1, NULL, 0);
INSERT INTO `blade_menu`(`id`, `parent_id`, `code`, `name`, `alias`, `path`, `source`, `sort`, `category`, `action`, `is_open`, `remark`, `is_deleted`)
VALUES ('1867133765225119749', '1867133765225119746', 'callbackLog_delete', '删除', 'delete', '/api/blade-callbackLog/callbackLog/remove', 'delete', 3, 2, 3, 1, NULL, 0);
INSERT INTO `blade_menu`(`id`, `parent_id`, `code`, `name`, `alias`, `path`, `source`, `sort`, `category`, `action`, `is_open`, `remark`, `is_deleted`)
VALUES ('1867133765225119750', '1867133765225119746', 'callbackLog_view', '查看', 'view', '/payment/callbackLog/view', 'file-text', 4, 2, 2, 1, NULL, 0);
