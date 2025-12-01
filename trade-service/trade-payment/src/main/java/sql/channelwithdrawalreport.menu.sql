INSERT INTO `blade_menu`(`id`, `parent_id`, `code`, `name`, `alias`, `path`, `source`, `sort`, `category`, `action`, `is_open`, `remark`, `is_deleted`)
VALUES ('1867397737836765185', 1123598815738675201, 'channelWithdrawalReport', '渠道出金结算报表', 'menu', '/payment/channelWithdrawalReport', NULL, 1, 1, 0, 1, NULL, 0);
INSERT INTO `blade_menu`(`id`, `parent_id`, `code`, `name`, `alias`, `path`, `source`, `sort`, `category`, `action`, `is_open`, `remark`, `is_deleted`)
VALUES ('1867397737836765186', '1867397737836765185', 'channelWithdrawalReport_add', '新增', 'add', '/payment/channelWithdrawalReport/add', 'plus', 1, 2, 1, 1, NULL, 0);
INSERT INTO `blade_menu`(`id`, `parent_id`, `code`, `name`, `alias`, `path`, `source`, `sort`, `category`, `action`, `is_open`, `remark`, `is_deleted`)
VALUES ('1867397737836765187', '1867397737836765185', 'channelWithdrawalReport_edit', '修改', 'edit', '/payment/channelWithdrawalReport/edit', 'form', 2, 2, 2, 1, NULL, 0);
INSERT INTO `blade_menu`(`id`, `parent_id`, `code`, `name`, `alias`, `path`, `source`, `sort`, `category`, `action`, `is_open`, `remark`, `is_deleted`)
VALUES ('1867397737836765188', '1867397737836765185', 'channelWithdrawalReport_delete', '删除', 'delete', '/api/blade-channelWithdrawalReport/channelWithdrawalReport/remove', 'delete', 3, 2, 3, 1, NULL, 0);
INSERT INTO `blade_menu`(`id`, `parent_id`, `code`, `name`, `alias`, `path`, `source`, `sort`, `category`, `action`, `is_open`, `remark`, `is_deleted`)
VALUES ('1867397737836765189', '1867397737836765185', 'channelWithdrawalReport_view', '查看', 'view', '/payment/channelWithdrawalReport/view', 'file-text', 4, 2, 2, 1, NULL, 0);
