INSERT INTO `blade_menu`(`id`, `parent_id`, `code`, `name`, `alias`, `path`, `source`, `sort`, `category`, `action`, `is_open`, `remark`, `is_deleted`)
VALUES ('1812667325566169089', 1123598815738675201, 'leadProfitDistribution', '分润表', 'menu', '/follow/leadProfitDistribution', NULL, 1, 1, 0, 1, NULL, 0);
INSERT INTO `blade_menu`(`id`, `parent_id`, `code`, `name`, `alias`, `path`, `source`, `sort`, `category`, `action`, `is_open`, `remark`, `is_deleted`)
VALUES ('1812667325566169090', '1812667325566169089', 'leadProfitDistribution_add', '新增', 'add', '/follow/leadProfitDistribution/add', 'plus', 1, 2, 1, 1, NULL, 0);
INSERT INTO `blade_menu`(`id`, `parent_id`, `code`, `name`, `alias`, `path`, `source`, `sort`, `category`, `action`, `is_open`, `remark`, `is_deleted`)
VALUES ('1812667325566169091', '1812667325566169089', 'leadProfitDistribution_edit', '修改', 'edit', '/follow/leadProfitDistribution/edit', 'form', 2, 2, 2, 1, NULL, 0);
INSERT INTO `blade_menu`(`id`, `parent_id`, `code`, `name`, `alias`, `path`, `source`, `sort`, `category`, `action`, `is_open`, `remark`, `is_deleted`)
VALUES ('1812667325566169092', '1812667325566169089', 'leadProfitDistribution_delete', '删除', 'delete', '/api/follow/leadProfitDistribution/remove', 'delete', 3, 2, 3, 1, NULL, 0);
INSERT INTO `blade_menu`(`id`, `parent_id`, `code`, `name`, `alias`, `path`, `source`, `sort`, `category`, `action`, `is_open`, `remark`, `is_deleted`)
VALUES ('1812667325566169093', '1812667325566169089', 'leadProfitDistribution_view', '查看', 'view', '/follow/leadProfitDistribution/view', 'file-text', 4, 2, 2, 1, NULL, 0);
