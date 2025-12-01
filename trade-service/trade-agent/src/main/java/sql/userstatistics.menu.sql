INSERT INTO `blade_menu`(`id`, `parent_id`, `code`, `name`, `alias`, `path`, `source`, `sort`, `category`, `action`, `is_open`, `remark`, `is_deleted`)
VALUES ('1909846720861290497', 1123598815738675201, 'userStatistics', '用户交易统计表', 'menu', '/agent/userStatistics', NULL, 1, 1, 0, 1, NULL, 0);
INSERT INTO `blade_menu`(`id`, `parent_id`, `code`, `name`, `alias`, `path`, `source`, `sort`, `category`, `action`, `is_open`, `remark`, `is_deleted`)
VALUES ('1909846720861290498', '1909846720861290497', 'userStatistics_add', '新增', 'add', '/agent/userStatistics/add', 'plus', 1, 2, 1, 1, NULL, 0);
INSERT INTO `blade_menu`(`id`, `parent_id`, `code`, `name`, `alias`, `path`, `source`, `sort`, `category`, `action`, `is_open`, `remark`, `is_deleted`)
VALUES ('1909846720861290499', '1909846720861290497', 'userStatistics_edit', '修改', 'edit', '/agent/userStatistics/edit', 'form', 2, 2, 2, 1, NULL, 0);
INSERT INTO `blade_menu`(`id`, `parent_id`, `code`, `name`, `alias`, `path`, `source`, `sort`, `category`, `action`, `is_open`, `remark`, `is_deleted`)
VALUES ('1909846720861290500', '1909846720861290497', 'userStatistics_delete', '删除', 'delete', '/api/blade-userStatistics/userStatistics/remove', 'delete', 3, 2, 3, 1, NULL, 0);
INSERT INTO `blade_menu`(`id`, `parent_id`, `code`, `name`, `alias`, `path`, `source`, `sort`, `category`, `action`, `is_open`, `remark`, `is_deleted`)
VALUES ('1909846720861290501', '1909846720861290497', 'userStatistics_view', '查看', 'view', '/agent/userStatistics/view', 'file-text', 4, 2, 2, 1, NULL, 0);
