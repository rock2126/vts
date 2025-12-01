INSERT INTO `blade_menu`(`id`, `parent_id`, `code`, `name`, `alias`, `path`, `source`, `sort`, `category`, `action`, `is_open`, `remark`, `is_deleted`)
VALUES ('1867397762927091713', 1123598815738675201, 'channelDepositReport', '渠道入金结算报表', 'menu', '/payment/channelDepositReport', NULL, 1, 1, 0, 1, NULL, 0);
INSERT INTO `blade_menu`(`id`, `parent_id`, `code`, `name`, `alias`, `path`, `source`, `sort`, `category`, `action`, `is_open`, `remark`, `is_deleted`)
VALUES ('1867397762927091714', '1867397762927091713', 'channelDepositReport_add', '新增', 'add', '/payment/channelDepositReport/add', 'plus', 1, 2, 1, 1, NULL, 0);
INSERT INTO `blade_menu`(`id`, `parent_id`, `code`, `name`, `alias`, `path`, `source`, `sort`, `category`, `action`, `is_open`, `remark`, `is_deleted`)
VALUES ('1867397762927091715', '1867397762927091713', 'channelDepositReport_edit', '修改', 'edit', '/payment/channelDepositReport/edit', 'form', 2, 2, 2, 1, NULL, 0);
INSERT INTO `blade_menu`(`id`, `parent_id`, `code`, `name`, `alias`, `path`, `source`, `sort`, `category`, `action`, `is_open`, `remark`, `is_deleted`)
VALUES ('1867397762927091716', '1867397762927091713', 'channelDepositReport_delete', '删除', 'delete', '/api/blade-channelDepositReport/channelDepositReport/remove', 'delete', 3, 2, 3, 1, NULL, 0);
INSERT INTO `blade_menu`(`id`, `parent_id`, `code`, `name`, `alias`, `path`, `source`, `sort`, `category`, `action`, `is_open`, `remark`, `is_deleted`)
VALUES ('1867397762927091717', '1867397762927091713', 'channelDepositReport_view', '查看', 'view', '/payment/channelDepositReport/view', 'file-text', 4, 2, 2, 1, NULL, 0);
