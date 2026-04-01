INSERT INTO `blade_menu`(`id`, `parent_id`, `code`, `name`, `alias`, `path`, `source`, `sort`, `category`, `action`, `is_open`, `remark`, `is_deleted`)
VALUES ('1815205420312412161', 1123598815738675201, 'tradeAccountEarning', '交易账户收益率', 'menu', '/follow/tradeAccountEarning', NULL, 1, 1, 0, 1, NULL, 0);
INSERT INTO `blade_menu`(`id`, `parent_id`, `code`, `name`, `alias`, `path`, `source`, `sort`, `category`, `action`, `is_open`, `remark`, `is_deleted`)
VALUES ('1815205420312412162', '1815205420312412161', 'tradeAccountEarning_add', '新增', 'add', '/follow/tradeAccountEarning/add', 'plus', 1, 2, 1, 1, NULL, 0);
INSERT INTO `blade_menu`(`id`, `parent_id`, `code`, `name`, `alias`, `path`, `source`, `sort`, `category`, `action`, `is_open`, `remark`, `is_deleted`)
VALUES ('1815205420312412163', '1815205420312412161', 'tradeAccountEarning_edit', '修改', 'edit', '/follow/tradeAccountEarning/edit', 'form', 2, 2, 2, 1, NULL, 0);
INSERT INTO `blade_menu`(`id`, `parent_id`, `code`, `name`, `alias`, `path`, `source`, `sort`, `category`, `action`, `is_open`, `remark`, `is_deleted`)
VALUES ('1815205420312412164', '1815205420312412161', 'tradeAccountEarning_delete', '删除', 'delete', '/api/follow/tradeAccountEarning/remove', 'delete', 3, 2, 3, 1, NULL, 0);
INSERT INTO `blade_menu`(`id`, `parent_id`, `code`, `name`, `alias`, `path`, `source`, `sort`, `category`, `action`, `is_open`, `remark`, `is_deleted`)
VALUES ('1815205420312412165', '1815205420312412161', 'tradeAccountEarning_view', '查看', 'view', '/follow/tradeAccountEarning/view', 'file-text', 4, 2, 2, 1, NULL, 0);
