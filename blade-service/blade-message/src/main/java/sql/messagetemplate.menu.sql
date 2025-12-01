INSERT INTO `blade_menu`(`id`, `parent_id`, `code`, `name`, `alias`, `path`, `source`, `sort`, `category`, `action`, `is_open`, `remark`, `is_deleted`)
VALUES ('1837022154739257346', 1123598815738675201, 'messageTemplate', '消息模版', 'menu', '/plugin/message/messageTemplate', NULL, 1, 1, 0, 1, NULL, 0);
INSERT INTO `blade_menu`(`id`, `parent_id`, `code`, `name`, `alias`, `path`, `source`, `sort`, `category`, `action`, `is_open`, `remark`, `is_deleted`)
VALUES ('1837022154739257347', '1837022154739257346', 'messageTemplate_add', '新增', 'add', '/plugin/message/messageTemplate/add', 'plus', 1, 2, 1, 1, NULL, 0);
INSERT INTO `blade_menu`(`id`, `parent_id`, `code`, `name`, `alias`, `path`, `source`, `sort`, `category`, `action`, `is_open`, `remark`, `is_deleted`)
VALUES ('1837022154739257348', '1837022154739257346', 'messageTemplate_edit', '修改', 'edit', '/plugin/message/messageTemplate/edit', 'form', 2, 2, 2, 1, NULL, 0);
INSERT INTO `blade_menu`(`id`, `parent_id`, `code`, `name`, `alias`, `path`, `source`, `sort`, `category`, `action`, `is_open`, `remark`, `is_deleted`)
VALUES ('1837022154739257349', '1837022154739257346', 'messageTemplate_delete', '删除', 'delete', '/api/message/messageTemplate/remove', 'delete', 3, 2, 3, 1, NULL, 0);
INSERT INTO `blade_menu`(`id`, `parent_id`, `code`, `name`, `alias`, `path`, `source`, `sort`, `category`, `action`, `is_open`, `remark`, `is_deleted`)
VALUES ('1837022154739257350', '1837022154739257346', 'messageTemplate_view', '查看', 'view', '/plugin/message/messageTemplate/view', 'file-text', 4, 2, 2, 1, NULL, 0);
