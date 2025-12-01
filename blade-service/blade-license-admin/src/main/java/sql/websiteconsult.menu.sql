INSERT INTO `blade_menu`(`id`, `parent_id`, `code`, `name`, `alias`, `path`, `source`, `sort`, `category`, `action`, `is_open`, `remark`, `is_deleted`)
VALUES ('1925393799228207105', 1583756793239646210, 'websiteConsult', '官网留言咨询', 'menu', '/license/websiteConsult', NULL, 1, 1, 0, 1, NULL, 0);
INSERT INTO `blade_menu`(`id`, `parent_id`, `code`, `name`, `alias`, `path`, `source`, `sort`, `category`, `action`, `is_open`, `remark`, `is_deleted`)
VALUES ('1925393799228207106', '1925393799228207105', 'websiteConsult_add', '新增', 'add', '/license/websiteConsult/add', 'plus', 1, 2, 1, 1, NULL, 0);
INSERT INTO `blade_menu`(`id`, `parent_id`, `code`, `name`, `alias`, `path`, `source`, `sort`, `category`, `action`, `is_open`, `remark`, `is_deleted`)
VALUES ('1925393799228207107', '1925393799228207105', 'websiteConsult_edit', '修改', 'edit', '/license/websiteConsult/edit', 'form', 2, 2, 2, 1, NULL, 0);
INSERT INTO `blade_menu`(`id`, `parent_id`, `code`, `name`, `alias`, `path`, `source`, `sort`, `category`, `action`, `is_open`, `remark`, `is_deleted`)
VALUES ('1925393799228207108', '1925393799228207105', 'websiteConsult_delete', '删除', 'delete', '/api/license/websiteConsult/remove', 'delete', 3, 2, 3, 1, NULL, 0);
INSERT INTO `blade_menu`(`id`, `parent_id`, `code`, `name`, `alias`, `path`, `source`, `sort`, `category`, `action`, `is_open`, `remark`, `is_deleted`)
VALUES ('1925393799228207109', '1925393799228207105', 'websiteConsult_view', '查看', 'view', '/license/websiteConsult/view', 'file-text', 4, 2, 2, 1, NULL, 0);
