-- 产品实时报价表新增字段is_clear【2024-06-17】
ALTER TABLE market_symbol_price ADD is_clear int(1) DEFAULT 1 NOT NULL COMMENT '是否定期清理';

-- 持仓订单表新增order_base_margin基础保证金字段【2024-06-20】
ALTER TABLE trade_bag_order ADD order_base_margin decimal(24,8) NULL COMMENT '基础保证金';
ALTER TABLE trade_bag_order CHANGE order_base_margin order_base_margin decimal(24,8) NULL COMMENT '基础保证金' AFTER order_margin;

-- 消息插件消息表新增grade消息等级字段【2024-06-24】
ALTER TABLE blade_message ADD grade int(11) NULL COMMENT '消息等级';
ALTER TABLE blade_message CHANGE grade grade int(11) NULL COMMENT '消息等级' AFTER content;
ALTER TABLE blade_message MODIFY COLUMN grade int(11) DEFAULT 20 NULL COMMENT '消息等级';
-- 消息插件消息发送记录表新增grade消息等级字段【2024-06-24】
ALTER TABLE blade_message_log ADD grade int(11) NULL COMMENT '消息等级';
ALTER TABLE blade_message_log CHANGE grade grade int(11) NULL COMMENT '消息等级' AFTER `type`;
ALTER TABLE blade_message_log MODIFY COLUMN grade int(11) DEFAULT 20 NULL COMMENT '消息等级';

-- 交易品种symbol增加唯一约束
ALTER TABLE trade_symbols ADD CONSTRAINT unique_symbol UNIQUE (symbol);

-- 成交记录表增加杠杆倍数字段
ALTER TABLE trade_records ADD leverage_multiple int(11) NULL COMMENT '杠杆倍数';
ALTER TABLE trade_records CHANGE leverage_multiple leverage_multiple int(11) NULL COMMENT '杠杆倍数' AFTER in_out;

-- 用户表增加手机号码区域代码字段
ALTER TABLE blade_user ADD phone_area_code varchar(45) NULL COMMENT '手机号码区域代码';
ALTER TABLE blade_user CHANGE phone_area_code phone_area_code varchar(45) NULL COMMENT '手机号码区域代码' AFTER email;

-- KYC身份认证表增加国家字段
ALTER TABLE crm_kyc_auth ADD country varchar(255) NULL COMMENT '国家';
ALTER TABLE crm_kyc_auth CHANGE country country varchar(255) NULL COMMENT '国家' AFTER client_id;

-- 新增国家信息表
DROP TABLE IF EXISTS blade_country;
CREATE TABLE blade_country(
    `id` BIGINT(20) NOT NULL  COMMENT '国家数字代码' ,
    `abbr` VARCHAR(255)   COMMENT '缩码' ,
    `name_en` VARCHAR(255)   COMMENT '国家(地区)名(英文)' ,
    `name_cn` VARCHAR(255)   COMMENT '国家(地区)名(简体)' ,
    `name_tw` VARCHAR(255)   COMMENT '国家(地区)名(繁体)' ,
    `area_code` VARCHAR(255)   COMMENT '国际电话区号' ,
    `sort` INT   COMMENT '排序' ,
    `remark` VARCHAR(1024)   COMMENT '备注' ,
    PRIMARY KEY (id)
)  COMMENT = '国家';

-- 国家abbr字段增加唯一约束
ALTER TABLE blade_country ADD CONSTRAINT unique_abbr UNIQUE (abbr);

-- trade_account_group账户组增加简介字段
ALTER TABLE trade_account_group ADD synopsis varchar(1024) NULL COMMENT '简介';
ALTER TABLE trade_account_group CHANGE synopsis synopsis varchar(1024) NULL COMMENT '简介' AFTER status;

-- trade_account_group账户组修改可用历史字段类型为int
ALTER TABLE trade_account_group MODIFY COLUMN usable_history int(11) NULL COMMENT '可用历史';

-- 订单表修改持仓ID字段和字段类型，新增执行订单ID
ALTER TABLE trade_orders CHANGE bag_order_id bag_order_ids bigint(20) NULL COMMENT '持仓ID';
ALTER TABLE trade_orders MODIFY COLUMN bag_order_ids varchar(512) NULL COMMENT '持仓ID';
ALTER TABLE trade_orders ADD execute_order_id bigint(20) NULL COMMENT '执行订单ID';
ALTER TABLE trade_orders CHANGE execute_order_id execute_order_id bigint(20) NULL COMMENT '执行订单ID' AFTER bag_order_ids;

-- 订单表成交量字段加默认值
ALTER TABLE trade_orders MODIFY COLUMN trading_volume decimal(24,8) DEFAULT 0 NULL COMMENT '成交量';

-- 订单表新增盈亏和成交价格字段类型改变
ALTER TABLE trade_orders ADD profit decimal(24,8) NULL COMMENT '盈亏';
ALTER TABLE trade_orders CHANGE profit profit decimal(24,8) NULL COMMENT '盈亏' AFTER handling_fees;
ALTER TABLE trade_orders MODIFY COLUMN trade_price decimal(24,8) NULL COMMENT '成交价格';

-- 订单表和持仓表新增完成时间字段
ALTER TABLE trade_orders ADD finish_time timestamp DEFAULT CURRENT_TIMESTAMP NULL COMMENT '完成时间';
ALTER TABLE trade_bag_order ADD finish_time timestamp DEFAULT CURRENT_TIMESTAMP NULL COMMENT '完成时间';

-- 加入结汇记录表 【20240808】
DROP TABLE IF EXISTS trade_exchange_settlement;
CREATE TABLE trade_exchange_settlement(
    `id` BIGINT(20) NOT NULL  COMMENT '主健ID' ,
    `type` VARCHAR(32) NOT NULL  COMMENT '结汇类型' ,
    `foreign_key_id` BIGINT(20)   COMMENT '关联外键ID' ,
    `exchange_money` DECIMAL(24,8) NOT NULL  COMMENT '兑换金额' ,
    `exchange_currency` VARCHAR(64) NOT NULL  COMMENT '兑换币种' ,
    `settlement_money` DECIMAL(24,8) NOT NULL  COMMENT '结汇金额' ,
    `settlement_currency` VARCHAR(64) NOT NULL  COMMENT '结汇币种' ,
    `exchange_symbol` VARCHAR(64) NOT NULL  COMMENT '汇率品种' ,
    `exchange_rate` DECIMAL(24,8) NOT NULL  COMMENT '当前汇率' ,
    `remark` VARCHAR(1024)   COMMENT '备注' ,
    `create_time` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间' ,
    PRIMARY KEY (id)
)  COMMENT = '结汇记录表';

-- 删除经理表最后访问字段recently_visited 【20240816】
ALTER TABLE crm_manager DROP COLUMN recently_visited;
-- 新增blade用户表最后登录时间 【20240816】
ALTER TABLE blade_user ADD last_login_time datetime NULL COMMENT '最后登录时间';
ALTER TABLE blade_user CHANGE last_login_time last_login_time datetime NULL COMMENT '最后登录时间' AFTER update_time;

-- 持仓单表新增账户组ID 【20240829】
ALTER TABLE trade_bag_order ADD account_group_id bigint(20) NULL COMMENT '账户组ID';
ALTER TABLE trade_bag_order CHANGE account_group_id account_group_id bigint(20) NULL COMMENT '账户组ID' AFTER trade_account_id;

-- 持仓单表新增保证金汇率 【20240905】
ALTER TABLE trade_bag_order ADD margin_exchange_rate varchar(255) NULL COMMENT '保证金汇率';
ALTER TABLE trade_bag_order CHANGE margin_exchange_rate margin_exchange_rate varchar(255) NULL COMMENT '保证金汇率' AFTER order_base_margin;

-- 成交记录表新增订单模式 【20240910】
ALTER TABLE trade_records ADD mode varchar(32) NULL COMMENT '订单模式';
ALTER TABLE trade_records CHANGE mode mode varchar(32) NULL COMMENT '订单模式' AFTER symbol;

-- 删除结汇记录表 【20240912】
DROP TABLE trade_exchange_settlement;
-- 修改持仓表汇率 【20240912】
ALTER TABLE trade_bag_order CHANGE margin_exchange_rate exchange_rate varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL COMMENT '汇率';
ALTER TABLE trade_bag_order MODIFY COLUMN exchange_rate varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL COMMENT '汇率';
-- 新增成交记录表汇率 【20240912】
ALTER TABLE trade_records ADD exchange_rate varchar(255) NULL COMMENT '汇率';
ALTER TABLE trade_records CHANGE exchange_rate exchange_rate varchar(255) NULL COMMENT '汇率' AFTER profit;
-- 删除结汇记录菜单 【20240912】
DELETE FROM blade_menu WHERE id=1821438854701584386;
DELETE FROM blade_menu WHERE id=1821438854701584387;
DELETE FROM blade_menu WHERE id=1821438854701584388;
DELETE FROM blade_menu WHERE id=1821438854701584389;
DELETE FROM blade_menu WHERE id=1821438854701584390;

-- 新增邮箱模版字段 模版Code、发送开关、语言
ALTER TABLE blade_email_template ADD code varchar(64) NOT NULL COMMENT '模版Code';
ALTER TABLE blade_email_template CHANGE code code varchar(64) NOT NULL COMMENT '模版Code' AFTER tenant_id;
ALTER TABLE blade_email_template ADD send_switch int(2) NOT NULL COMMENT '发送开关';
ALTER TABLE blade_email_template CHANGE send_switch send_switch int(2) NOT NULL COMMENT '发送开关' AFTER content;
ALTER TABLE blade_email_template ADD `language` varchar(128) NULL COMMENT '语言';
ALTER TABLE blade_email_template CHANGE `language` `language` varchar(128) NULL COMMENT '语言' AFTER content;
-- 邮箱模版 模版Code增加唯一约束
ALTER TABLE blade_email_template ADD CONSTRAINT unique_code UNIQUE (code);

-- 新增消息模版
DROP TABLE IF EXISTS blade_message_template;
CREATE TABLE blade_message_template(
    `id` BIGINT(20) NOT NULL  COMMENT '主健ID' ,
    `code` VARCHAR(255) NOT NULL  COMMENT '消息Code' ,
    `type` VARCHAR(32) NOT NULL  COMMENT '消息类型' ,
    `title` VARCHAR(255) NOT NULL  COMMENT '标题' ,
    `content` VARCHAR(1024) NOT NULL  COMMENT '内容' ,
    `grade` VARCHAR(32) NOT NULL  COMMENT '消息等级' ,
    `language` VARCHAR(128) NOT NULL  COMMENT '语言' ,
    `send_switch` INT(2) NOT NULL  COMMENT '发送开关' ,
    `remark` VARCHAR(1024)   COMMENT '备注' ,
    `create_time` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间' ,
    PRIMARY KEY (id)
)  COMMENT = '消息模版';
-- 消息模版 模版Code增加唯一约束
ALTER TABLE blade_message_template ADD CONSTRAINT unique_code UNIQUE (code);
-- 消息模版 增加是否保存
ALTER TABLE blade_message_template ADD is_save int(2) NOT NULL COMMENT '是否保存';
ALTER TABLE blade_message_template CHANGE is_save is_save int(2) NOT NULL COMMENT '是否保存' AFTER send_switch;

-- 用户表新增语言字段
ALTER TABLE blade_user ADD `language` varchar(128) NULL COMMENT '语言';
ALTER TABLE blade_user CHANGE `language` `language` varchar(128) NULL COMMENT '语言' AFTER last_login_time;

-- 新增消息模版菜单
INSERT INTO `blade_menu`(`id`, `parent_id`, `code`, `name`, `alias`, `path`, `source`, `sort`, `category`, `action`, `is_open`, `remark`, `is_deleted`)
VALUES ('1837022154739257346', 1790994856676429825, 'messageTemplate', '消息模版', 'menu', '/plugin/message/messageTemplate', NULL, 1, 1, 0, 1, NULL, 0);
INSERT INTO `blade_menu`(`id`, `parent_id`, `code`, `name`, `alias`, `path`, `source`, `sort`, `category`, `action`, `is_open`, `remark`, `is_deleted`)
VALUES ('1837022154739257347', '1837022154739257346', 'messageTemplate_add', '新增', 'add', '/plugin/message/messageTemplate/add', 'plus', 1, 2, 1, 1, NULL, 0);
INSERT INTO `blade_menu`(`id`, `parent_id`, `code`, `name`, `alias`, `path`, `source`, `sort`, `category`, `action`, `is_open`, `remark`, `is_deleted`)
VALUES ('1837022154739257348', '1837022154739257346', 'messageTemplate_edit', '修改', 'edit', '/plugin/message/messageTemplate/edit', 'form', 2, 2, 2, 1, NULL, 0);
INSERT INTO `blade_menu`(`id`, `parent_id`, `code`, `name`, `alias`, `path`, `source`, `sort`, `category`, `action`, `is_open`, `remark`, `is_deleted`)
VALUES ('1837022154739257349', '1837022154739257346', 'messageTemplate_delete', '删除', 'delete', '/api/message/messageTemplate/remove', 'delete', 3, 2, 3, 1, NULL, 0);
INSERT INTO `blade_menu`(`id`, `parent_id`, `code`, `name`, `alias`, `path`, `source`, `sort`, `category`, `action`, `is_open`, `remark`, `is_deleted`)
VALUES ('1837022154739257350', '1837022154739257346', 'messageTemplate_view', '查看', 'view', '/plugin/message/messageTemplate/view', 'file-text', 4, 2, 2, 1, NULL, 0);

-- 更新K线时，K线表数据量大，查询比较重复的SQL用时较长。新增索引优化查询
ALTER TABLE market_symbol_kline ADD INDEX idx_code_symbol_type_time (data_source_code, symbol, kline_type, kline_time);

-- 自动更新时间
ALTER TABLE trade_orders MODIFY update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间';
ALTER TABLE trade_bag_order MODIFY update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间';
ALTER TABLE market_symbol MODIFY update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间';
ALTER TABLE crm_client_group MODIFY update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间';
-- 完成时间不自动更新
ALTER TABLE trade_bag_order MODIFY COLUMN finish_time timestamp NULL COMMENT '完成时间';
ALTER TABLE trade_orders MODIFY COLUMN finish_time timestamp NULL COMMENT '完成时间';

-- 持仓单交易额
ALTER TABLE trade_bag_order ADD trade_amount decimal(24,8) NULL COMMENT '交易额';
ALTER TABLE trade_bag_order CHANGE trade_amount trade_amount decimal(24,8) NULL COMMENT '交易额' AFTER order_volume;
-- 委托单交易额
ALTER TABLE trade_orders ADD trade_amount decimal(24,8) NULL COMMENT '交易额';
ALTER TABLE trade_orders CHANGE trade_amount trade_amount decimal(24,8) NULL COMMENT '交易额' AFTER trading_volume;
-- 成交记录交易额
ALTER TABLE trade_records ADD trade_amount decimal(24,8) NULL COMMENT '交易额';
ALTER TABLE trade_records CHANGE trade_amount trade_amount decimal(24,8) NULL COMMENT '交易额' AFTER trading_volume;

-- 新增字段最后登录IP
ALTER TABLE blade_user ADD last_login_ip varchar(32) NULL COMMENT '最后登录IP';
ALTER TABLE blade_user CHANGE last_login_ip last_login_ip varchar(32) NULL COMMENT '最后登录IP' AFTER last_login_time;

-- 新增字段IP地址
ALTER TABLE blade_user ADD last_login_address varchar(255) NULL COMMENT '最后登录地址';
ALTER TABLE blade_user CHANGE last_login_address last_login_address varchar(255) NULL COMMENT '最后登录地址' AFTER last_login_ip;

-- 修改消息模版中唯一约束
ALTER TABLE blade_message_template DROP INDEX unique_code;
ALTER TABLE blade_message_template ADD unique KEY unique_code_language(code, language);

-- 修改邮件模版中唯一约束
ALTER TABLE blade_email_template DROP INDEX unique_code;
ALTER TABLE blade_email_template ADD unique KEY unique_code_language(code, language);

-- 修改委托单、持仓单非空约束
ALTER TABLE trade_orders MODIFY COLUMN conf varchar(4096) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL COMMENT '配置';
ALTER TABLE trade_bag_order MODIFY COLUMN conf varchar(4096) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL COMMENT '配置';

-- 用户表 blade_user 增加唯一约束
ALTER TABLE blade_user ADD CONSTRAINT unique_account UNIQUE (account);
ALTER TABLE blade_user ADD CONSTRAINT unique_email UNIQUE (email);
ALTER TABLE blade_user ADD CONSTRAINT unique_phone UNIQUE (phone);

-- 大小写敏感字段处理
ALTER TABLE trade_account_group MODIFY COLUMN group_code varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL COMMENT '组别';
ALTER TABLE trade_symbols MODIFY COLUMN symbol varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL COMMENT '品种名称';
ALTER TABLE trade_records MODIFY COLUMN symbol varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL COMMENT '交易品种';
ALTER TABLE trade_orders MODIFY COLUMN symbol varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL COMMENT '交易品种';
ALTER TABLE trade_holiday MODIFY COLUMN symbols varchar(512) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL COMMENT '交易品种';
ALTER TABLE trade_bag_order MODIFY COLUMN symbol varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL COMMENT '交易品种';
ALTER TABLE trade_account_group_symbols MODIFY COLUMN symbols varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL COMMENT '交易品种';
ALTER TABLE market_symbol_price MODIFY COLUMN data_source_code varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL COMMENT '数据源code';
ALTER TABLE market_symbol_price MODIFY COLUMN symbol varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL COMMENT '交易品种';
ALTER TABLE market_symbol_kline MODIFY COLUMN data_source_code varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL COMMENT '数据源code';
ALTER TABLE market_symbol_kline MODIFY COLUMN symbol varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL COMMENT '交易品种';
ALTER TABLE market_symbol MODIFY COLUMN data_source_code varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL COMMENT '数据源code';
ALTER TABLE market_symbol MODIFY COLUMN symbol varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL COMMENT '品种代码';
ALTER TABLE market_data_source MODIFY COLUMN code varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL COMMENT '数据源代码';
ALTER TABLE crm_client_group MODIFY COLUMN group_name varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL COMMENT '组名称';
ALTER TABLE crm_client_group MODIFY COLUMN code varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL COMMENT '识别码';
ALTER TABLE blade_email_template MODIFY COLUMN code varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL COMMENT '模版Code';
ALTER TABLE blade_message_template MODIFY COLUMN code varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL COMMENT '消息Code';
ALTER TABLE blade_user MODIFY COLUMN account varchar(45) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL COMMENT '账号';
ALTER TABLE blade_user MODIFY COLUMN password varchar(45) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL COMMENT '密码';
ALTER TABLE blade_user MODIFY COLUMN email varchar(45) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL COMMENT '邮箱';
ALTER TABLE blade_user MODIFY COLUMN phone varchar(45) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL COMMENT '手机';

-- 行情源品种表取消报价货币、基础货币的非空约束
ALTER TABLE market_symbol MODIFY COLUMN quote_currency varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL COMMENT '报价货币';
ALTER TABLE market_symbol MODIFY COLUMN base_currency varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL COMMENT '基础货币';

-- 创建交易延迟用户记录表
CREATE TABLE `trade_delay_user` (
  `id` bigint(20) AUTO_INCREMENT NOT NULL COMMENT '主健ID',
  `add_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '加入时间',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8mb4 COMMENT='交易延迟用户记录表';

-- 交易延迟用户【菜单配置】
INSERT INTO `blade_menu`(`id`, `parent_id`, `code`, `name`, `alias`, `path`, `source`, `sort`, `category`, `action`, `is_open`, `remark`, `is_deleted`)
VALUES ('1888799451862020097', 1783021516837888002, 'delayUser', '交易延迟用户', 'menu', '/core/delayUser', NULL, 1, 1, 0, 1, NULL, 0);
INSERT INTO `blade_menu`(`id`, `parent_id`, `code`, `name`, `alias`, `path`, `source`, `sort`, `category`, `action`, `is_open`, `remark`, `is_deleted`)
VALUES ('1888799451862020098', '1888799451862020097', 'delayUser_add', '新增', 'add', '/core/delayUser/add', 'plus', 1, 2, 1, 1, NULL, 0);
INSERT INTO `blade_menu`(`id`, `parent_id`, `code`, `name`, `alias`, `path`, `source`, `sort`, `category`, `action`, `is_open`, `remark`, `is_deleted`)
VALUES ('1888799451862020099', '1888799451862020097', 'delayUser_edit', '修改', 'edit', '/core/delayUser/edit', 'form', 2, 2, 2, 1, NULL, 0);
INSERT INTO `blade_menu`(`id`, `parent_id`, `code`, `name`, `alias`, `path`, `source`, `sort`, `category`, `action`, `is_open`, `remark`, `is_deleted`)
VALUES ('1888799451862020100', '1888799451862020097', 'delayUser_delete', '删除', 'delete', '/api/trade/delayUser/remove', 'delete', 3, 2, 3, 1, NULL, 0);
INSERT INTO `blade_menu`(`id`, `parent_id`, `code`, `name`, `alias`, `path`, `source`, `sort`, `category`, `action`, `is_open`, `remark`, `is_deleted`)
VALUES ('1888799451862020101', '1888799451862020097', 'delayUser_view', '查看', 'view', '/core/delayUser/view', 'file-text', 4, 2, 2, 1, NULL, 0);

-- 交易延迟用户【权限菜单配置】
INSERT INTO blade_scope_api
(id, menu_id, resource_code, scope_name, scope_path, scope_type, remark, create_user, create_dept, create_time, update_user, update_time, status, is_deleted)
VALUES(1889223947321348097, 1888799451862020097, 'core:delayUser:page', '交易延迟用户-列表', 'coreApi/delayUser/page', 2, '', 1123598821738675201, 1123598813738675201, '2025-02-11 16:04:24', 1123598821738675201, '2025-02-11 16:04:24', 1, 0);
INSERT INTO blade_scope_api
(id, menu_id, resource_code, scope_name, scope_path, scope_type, remark, create_user, create_dept, create_time, update_user, update_time, status, is_deleted)
VALUES(1889224315941949442, 1888799451862020097, 'core:delayUser:add', '交易延迟用户-添加', 'coreApi/delayUser/add', 2, '', 1123598821738675201, 1123598813738675201, '2025-02-11 16:05:52', 1123598821738675201, '2025-02-11 16:05:52', 1, 0);
INSERT INTO blade_scope_api
(id, menu_id, resource_code, scope_name, scope_path, scope_type, remark, create_user, create_dept, create_time, update_user, update_time, status, is_deleted)
VALUES(1889224538905972737, 1888799451862020097, 'core:delayUser:remove', '交易延迟用户-移除', 'coreApi/delayUser/remove', 2, '', 1123598821738675201, 1123598813738675201, '2025-02-11 16:06:45', 1123598821738675201, '2025-02-11 16:06:45', 1, 0);

-- 用户交易延迟(毫秒) 【系统参数配置】
INSERT INTO blade_param
(id, param_name, param_key, param_value, remark, create_user, create_dept, create_time, update_user, update_time, status, is_deleted)
VALUES(1888896966661840897, '用户交易延迟(毫秒)', 'trade.delay-time', '1000', NULL, 1123598821738675201, 1123598813738675201, '2025-02-10 18:25:06', 1123598821738675201, '2025-02-10 18:25:06', 1, 0);

-- 客户表添加基础认证字段
ALTER TABLE crm_client ADD is_base_auth int(1) DEFAULT 0 NULL COMMENT '是否基础认证';
ALTER TABLE crm_client CHANGE is_base_auth is_base_auth int(1) DEFAULT 0 NULL COMMENT '是否基础认证' AFTER is_bankcard_bind;
ALTER TABLE crm_client ADD identification_type varchar(32) NULL COMMENT '证件类型';
ALTER TABLE crm_client CHANGE identification_type identification_type varchar(32) NULL COMMENT '证件类型' AFTER address;
ALTER TABLE crm_client ADD identification_code varchar(64) NULL COMMENT '证件类型';
ALTER TABLE crm_client CHANGE identification_code identification_code varchar(64) NULL COMMENT '证件类型' AFTER identification_type;
ALTER TABLE crm_client ADD last_name varchar(64) NULL COMMENT '姓(姓氏)';
ALTER TABLE crm_client CHANGE last_name last_name varchar(64) NULL COMMENT '姓(姓氏)' AFTER identification_code;
ALTER TABLE crm_client ADD first_name varchar(64) NULL COMMENT '名(名字)';
ALTER TABLE crm_client CHANGE first_name first_name varchar(64) NULL COMMENT '名(名字)' AFTER last_name;

-- 去除用户表手机和邮箱唯一约束
ALTER TABLE blade_user DROP KEY unique_phone;
ALTER TABLE blade_user DROP KEY unique_email;

-- 交易额记录表
CREATE TABLE `license_trade_amount_records` (
  `id` bigint(20) AUTO_INCREMENT NOT NULL COMMENT '主健ID',
  `start_time` datetime NOT NULL COMMENT '开始时间',
  `end_time` datetime NOT NULL COMMENT '结束时间',
  `trade_count` INT NOT NULL COMMENT '交易次数',
  `trade_amount` DECIMAL(32,8) NOT NULL COMMENT '交易额',
  `sign` varchar(64) NOT NULL COMMENT 'Hash签名',
  `cipher_text` VARCHAR(1024) NOT NULL COMMENT '密文',
  `license_id` VARCHAR(64) NOT NULL COMMENT 'licenseID',
  `create_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8mb4 COMMENT='交易额记录表';

INSERT INTO `blade_menu`(`id`, `parent_id`, `code`, `name`, `alias`, `path`, `source`, `sort`, `category`, `action`, `is_open`, `remark`, `is_deleted`)
VALUES ('1894701363396419585', 1583756793239646210, 'tradeAmountRecords', '交易额记录表', 'menu', '/plugin/license/trade-amount-records', NULL, 1, 1, 0, 1, NULL, 0);
INSERT INTO `blade_menu`(`id`, `parent_id`, `code`, `name`, `alias`, `path`, `source`, `sort`, `category`, `action`, `is_open`, `remark`, `is_deleted`)
VALUES ('1894701363396419586', '1894701363396419585', 'tradeAmountRecords_add', '新增', 'add', '/plugin/license/trade-amount-records/add', 'plus', 1, 2, 1, 1, NULL, 0);
INSERT INTO `blade_menu`(`id`, `parent_id`, `code`, `name`, `alias`, `path`, `source`, `sort`, `category`, `action`, `is_open`, `remark`, `is_deleted`)
VALUES ('1894701363396419587', '1894701363396419585', 'tradeAmountRecords_edit', '修改', 'edit', '/plugin/license/trade-amount-records/edit', 'form', 2, 2, 2, 1, NULL, 0);
INSERT INTO `blade_menu`(`id`, `parent_id`, `code`, `name`, `alias`, `path`, `source`, `sort`, `category`, `action`, `is_open`, `remark`, `is_deleted`)
VALUES ('1894701363396419588', '1894701363396419585', 'tradeAmountRecords_delete', '删除', 'delete', '/api/blade-license/trade-amount-records/remove', 'delete', 3, 2, 3, 1, NULL, 0);
INSERT INTO `blade_menu`(`id`, `parent_id`, `code`, `name`, `alias`, `path`, `source`, `sort`, `category`, `action`, `is_open`, `remark`, `is_deleted`)
VALUES ('1894701363396419589', '1894701363396419585', 'tradeAmountRecords_view', '查看', 'view', '/plugin/license/trade-amount-records/view', 'file-text', 4, 2, 2, 1, NULL, 0);

-- 修改系统当前授权表
ALTER TABLE license_current_auth ADD last_export_id bigint(20) DEFAULT 0 NULL COMMENT '上次导出ID';
ALTER TABLE license_current_auth ADD last_export_time TIMESTAMP NULL COMMENT '上次导出时间';
ALTER TABLE license_current_auth CHANGE last_export_time last_export_time TIMESTAMP NULL COMMENT '上次导出时间' AFTER last_export_id;
ALTER TABLE license_current_auth ADD trade_count int NULL COMMENT '交易次数';
ALTER TABLE license_current_auth ADD trade_amount DECIMAL(32,8) NULL COMMENT '交易额';

-- 平台交易额记录
CREATE TABLE `license_platform_trade_amount` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主健ID',
  `start_time` datetime NOT NULL COMMENT '开始时间',
  `end_time` datetime NOT NULL COMMENT '结束时间',
  `trade_count` int(11) NOT NULL COMMENT '交易次数',
  `trade_amount` decimal(32,8) NOT NULL COMMENT '交易额',
  `sign` varchar(1024) NOT NULL COMMENT 'Hash签名',
  `license_id` varchar(64) NOT NULL COMMENT 'licenseID',
  `create_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8mb4 COMMENT='平台交易额记录';

INSERT INTO `blade_menu`(`id`, `parent_id`, `code`, `name`, `alias`, `path`, `source`, `sort`, `category`, `action`, `is_open`, `remark`, `is_deleted`)
VALUES ('1895409563259154433', 1583756793239646210, 'platformTradeAmount', '平台交易额记录', 'menu', '/license/platformTradeAmount', NULL, 1, 1, 0, 1, NULL, 0);
INSERT INTO `blade_menu`(`id`, `parent_id`, `code`, `name`, `alias`, `path`, `source`, `sort`, `category`, `action`, `is_open`, `remark`, `is_deleted`)
VALUES ('1895409563259154434', '1895409563259154433', 'platformTradeAmount_add', '新增', 'add', '/license/platformTradeAmount/add', 'plus', 1, 2, 1, 1, NULL, 0);
INSERT INTO `blade_menu`(`id`, `parent_id`, `code`, `name`, `alias`, `path`, `source`, `sort`, `category`, `action`, `is_open`, `remark`, `is_deleted`)
VALUES ('1895409563259154435', '1895409563259154433', 'platformTradeAmount_edit', '修改', 'edit', '/license/platformTradeAmount/edit', 'form', 2, 2, 2, 1, NULL, 0);
INSERT INTO `blade_menu`(`id`, `parent_id`, `code`, `name`, `alias`, `path`, `source`, `sort`, `category`, `action`, `is_open`, `remark`, `is_deleted`)
VALUES ('1895409563259154436', '1895409563259154433', 'platformTradeAmount_delete', '删除', 'delete', '/api/license/platformTradeAmount/remove', 'delete', 3, 2, 3, 1, NULL, 0);
INSERT INTO `blade_menu`(`id`, `parent_id`, `code`, `name`, `alias`, `path`, `source`, `sort`, `category`, `action`, `is_open`, `remark`, `is_deleted`)
VALUES ('1895409563259154437', '1895409563259154433', 'platformTradeAmount_view', '查看', 'view', '/license/platformTradeAmount/view', 'file-text', 4, 2, 2, 1, NULL, 0);

-- 日志新增客户端字段
ALTER TABLE blade_log_api ADD client varchar(64) NULL COMMENT '客户端';
ALTER TABLE blade_log_api CHANGE client client varchar(64) NULL COMMENT '客户端' AFTER params;
ALTER TABLE blade_log_error ADD client varchar(64) NULL COMMENT '客户端';
ALTER TABLE blade_log_error CHANGE client client varchar(64) NULL COMMENT '客户端' AFTER params;
ALTER TABLE blade_log_usual ADD client varchar(64) NULL COMMENT '客户端';
ALTER TABLE blade_log_usual CHANGE client client varchar(64) NULL COMMENT '客户端' AFTER params;

-- 客户端配置
INSERT INTO blade_client(id, client_id, client_secret, resource_ids, `scope`, authorized_grant_types, web_server_redirect_uri, authorities, access_token_validity, refresh_token_validity, additional_information, autoapprove, create_user, create_dept, create_time, update_user, update_time, status, is_deleted)
VALUES(1, 'trade-pc-manager', 'trade-pc-manager-secret', '', 'all', 'refresh_token,password,captcha', 'http://localhost:1888', '', 259200, 604800, NULL, '', 1123598821738675201, 1123598813738675201, '2025-03-05 17:38:24', 1123598821738675201, '2025-03-05 17:43:11', 1, 0);
INSERT INTO blade_client(id, client_id, client_secret, resource_ids, `scope`, authorized_grant_types, web_server_redirect_uri, authorities, access_token_validity, refresh_token_validity, additional_information, autoapprove, create_user, create_dept, create_time, update_user, update_time, status, is_deleted)
VALUES(2, 'trade-pc-client', 'trade-pc-client-secret', '', 'all', 'refresh_token,password,captcha', 'http://localhost:1888', '', 259200, 604800, NULL, '', 1123598821738675201, 1123598813738675201, '2025-03-05 17:38:57', 1123598821738675201, '2025-03-05 17:43:27', 1, 0);
INSERT INTO blade_client(id, client_id, client_secret, resource_ids, `scope`, authorized_grant_types, web_server_redirect_uri, authorities, access_token_validity, refresh_token_validity, additional_information, autoapprove, create_user, create_dept, create_time, update_user, update_time, status, is_deleted)
VALUES(3, 'trade-app-client', 'trade-app-client-secret', '', 'all', 'refresh_token,password,captcha', 'http://localhost:1888', '', 259200, 604800, NULL, '', 1123598821738675201, 1123598813738675201, '2025-03-05 17:39:45', 1123598821738675201, '2025-03-05 17:43:40', 1, 0);
INSERT INTO blade_client(id, client_id, client_secret, resource_ids, `scope`, authorized_grant_types, web_server_redirect_uri, authorities, access_token_validity, refresh_token_validity, additional_information, autoapprove, create_user, create_dept, create_time, update_user, update_time, status, is_deleted)
VALUES(4, 'trade-h5-client', 'trade-h5-client-secret', '', 'all', 'refresh_token,password,captcha', 'http://localhost:1888', '', 259200, 604800, NULL, '', 1123598821738675201, 1123598813738675201, '2025-03-05 17:40:52', 1123598821738675201, '2025-03-05 17:43:58', 1, 0);
INSERT INTO blade_client(id, client_id, client_secret, resource_ids, `scope`, authorized_grant_types, web_server_redirect_uri, authorities, access_token_validity, refresh_token_validity, additional_information, autoapprove, create_user, create_dept, create_time, update_user, update_time, status, is_deleted)
VALUES(5, 'saber-pc-system', 'saber-pc-system-secret', '', 'all', 'refresh_token,password,captcha', 'http://localhost:1888', '', 259200, 604800, NULL, '', 1123598821738675201, 1123598813738675201, '2025-03-05 17:45:06', 1123598821738675201, '2025-03-05 17:45:06', 1, 0);


-- 增加谷歌验证码
ALTER TABLE blade_user
ADD COLUMN `google_secret_key` VARCHAR(255) DEFAULT NULL COMMENT '谷歌验证秘钥',
ADD COLUMN `google_status` INT(2) DEFAULT '0' COMMENT '谷歌验证状态（0-未绑定；1-已绑定)';

-- 创建行情源配置表
CREATE TABLE `market_datasource` (
  `id` bigint(20) NOT NULL COMMENT '主健ID',
  `name` varchar(255) NOT NULL COMMENT '数据源名称',
  `code` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL COMMENT '数据源代码',
  `img_url` varchar(255) DEFAULT NULL COMMENT '图标',
  `connect_status` varchar(32) DEFAULT NULL COMMENT '连接状态',
  `symbols` varchar(255) DEFAULT NULL COMMENT '应用品种',
  `last_connect_time` timestamp NULL DEFAULT NULL COMMENT '上次连接时间',
  `sort` int(11) DEFAULT NULL COMMENT '优先级排序',
  `address` varchar(255) DEFAULT NULL COMMENT '连接地址',
  `conf_info` varchar(1024) DEFAULT NULL COMMENT '配置信息',
  `status` varchar(32) NOT NULL COMMENT '状态',
  `remark` varchar(1024) DEFAULT NULL COMMENT '备注',
  `create_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `code` (`code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='行情源配置';

ALTER TABLE market_datasource MODIFY id bigint NOT NULL AUTO_INCREMENT COMMENT '主健ID';
ALTER TABLE market_datasource AUTO_INCREMENT = 1;

ALTER TABLE market_datasource ADD ds_type varchar(64) NOT NULL COMMENT '行情源类型';
ALTER TABLE market_datasource CHANGE ds_type ds_type varchar(64) NOT NULL COMMENT '行情源类型' AFTER code;

ALTER TABLE market_datasource DROP COLUMN address;
ALTER TABLE market_datasource DROP COLUMN img_url;

-- 创建行情源订阅别名表
CREATE TABLE `market_datasource_sub_alias` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主健ID',
  `datasource_id` bigint(20) NOT NULL COMMENT '数据源ID',
  `subscribe` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL COMMENT '订阅symbol',
  `alias` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL COMMENT '别名',
  `create_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `unique_datasource_alias` (`datasource_id`, `alias`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='行情源订阅别名';

-- 行情数据源菜单
delete from blade_menu where id in (1906519348053073921, 1906519481025093634);
delete from blade_menu where id in (1906518447678611457);
delete from blade_menu where id in (1906518637449895937, 1914144789013565442);
INSERT INTO blade_menu (id, parent_id, code, name, alias, `path`, source, sort, category, `action`, is_open, component, remark, is_deleted) VALUES(1906518447678611457, 1793182050816131074, 'datasources:list', '数据源列表', 'list', '/datasources/list', 'iconfont iconicon_compile', 1, 1, 0, 1, NULL, '', 0);
INSERT INTO blade_menu (id, parent_id, code, name, alias, `path`, source, sort, category, `action`, is_open, component, remark, is_deleted) VALUES(1906519348053073921, 1906518447678611457, 'datasources:list:add', '新增', 'add', '/datasources/list/add', 'iconfont iconicon_compile', 1, 2, 0, 1, NULL, '', 0);
INSERT INTO blade_menu (id, parent_id, code, name, alias, `path`, source, sort, category, `action`, is_open, component, remark, is_deleted) VALUES(1906519481025093634, 1906518447678611457, 'datasources:list:edit', '编辑', 'edit', '/datasources/list/edit/:id', 'iconfont iconicon_compile', 2, 2, 0, 1, NULL, '', 0);
INSERT INTO blade_menu (id, parent_id, code, name, alias, `path`, source, sort, category, `action`, is_open, component, remark, is_deleted) VALUES(1906518637449895937, 1793182050816131074, 'datasources:history-price', '历史报价', 'history-price', '/datasources/history-price', 'iconfont iconicon_compile', 2, 1, 0, 1, NULL, '', 0);
INSERT INTO blade_menu (id, parent_id, code, name, alias, `path`, source, sort, category, `action`, is_open, component, remark, is_deleted) VALUES(1914144789013565442, 1793182050816131074, 'datasources:history-kline', '历史K线', 'history-kline', '/datasources/history-kline', 'iconfont iconicon_compile', 3, 1, 0, 1, NULL, '', 0);

-- 行情源和订阅别名接口权限配置
INSERT INTO blade_scope_api (id, menu_id, resource_code, scope_name, scope_path, scope_type, remark, create_user, create_dept, create_time, update_user, update_time, status, is_deleted) VALUES(1914197127740887041, 1793182050816131074, 'market:dataSource:detail', '行情数据源-详情', 'marketApi/dataSource/detail', 2, '', 1123598821738675201, 1123598813738675201, '2025-04-21 13:58:54', 1123598821738675201, '2025-04-21 13:59:08', 1, 0);
INSERT INTO blade_scope_api (id, menu_id, resource_code, scope_name, scope_path, scope_type, remark, create_user, create_dept, create_time, update_user, update_time, status, is_deleted) VALUES(1911671466199453698, 1793182050816131074, 'market:dataSource:list', '行情数据源-列表', '/marketApi/dataSource/list', 2, '', 1123598821738675201, 1123598813738675201, '2025-04-14 14:42:49', 1123598821738675201, '2025-04-14 14:42:49', 1, 0);
INSERT INTO blade_scope_api (id, menu_id, resource_code, scope_name, scope_path, scope_type, remark, create_user, create_dept, create_time, update_user, update_time, status, is_deleted) VALUES(1911671658122416129, 1793182050816131074, 'market:dataSource:submit', '行情数据源-新增或修改', '/marketApi/dataSource/submit', 2, '', 1123598821738675201, 1123598813738675201, '2025-04-14 14:43:35', 1123598821738675201, '2025-04-14 14:43:35', 1, 0);
INSERT INTO blade_scope_api (id, menu_id, resource_code, scope_name, scope_path, scope_type, remark, create_user, create_dept, create_time, update_user, update_time, status, is_deleted) VALUES(1911671658122416130, 1793182050816131074, 'market:dataSource:remove', '行情数据源-删除', '/marketApi/dataSource/remove', 2, '', 1123598821738675201, 1123598813738675201, '2025-04-14 14:43:35', 1123598821738675201, '2025-04-14 14:43:35', 1, 0);
INSERT INTO blade_scope_api (id, menu_id, resource_code, scope_name, scope_path, scope_type, remark, create_user, create_dept, create_time, update_user, update_time, status, is_deleted) VALUES(1911671835575029761, 1793182050816131074, 'market:dataSource:status', '行情数据源-启用/禁用', '/marketApi/dataSource/status', 2, '', 1123598821738675201, 1123598813738675201, '2025-04-14 14:44:17', 1123598821738675201, '2025-04-14 14:44:17', 1, 0);
INSERT INTO blade_scope_api (id, menu_id, resource_code, scope_name, scope_path, scope_type, remark, create_user, create_dept, create_time, update_user, update_time, status, is_deleted) VALUES(1911671995147325442, 1793182050816131074, 'market:dataSource:sort', '行情数据源-排序', '/marketApi/dataSource/sort', 2, '', 1123598821738675201, 1123598813738675201, '2025-04-14 14:44:55', 1123598821738675201, '2025-04-14 14:44:55', 1, 0);
INSERT INTO blade_scope_api (id, menu_id, resource_code, scope_name, scope_path, scope_type, remark, create_user, create_dept, create_time, update_user, update_time, status, is_deleted) VALUES(1911672229952851970, 1793182050816131074, 'market:dataSource:getTimeout', '行情数据源-查询超时时间', '/marketApi/dataSource/getTimeout', 2, '', 1123598821738675201, 1123598813738675201, '2025-04-14 14:45:51', 1123598821738675201, '2025-04-14 14:45:51', 1, 0);
INSERT INTO blade_scope_api (id, menu_id, resource_code, scope_name, scope_path, scope_type, remark, create_user, create_dept, create_time, update_user, update_time, status, is_deleted) VALUES(1911672434722967553, 1793182050816131074, 'market:dataSource:setTimeout', '行情数据源-设置超时时间', '/marketApi/dataSource/setTimeout', 2, '', 1123598821738675201, 1123598813738675201, '2025-04-14 14:46:40', 1123598821738675201, '2025-04-14 14:46:40', 1, 0);
INSERT INTO blade_scope_api (id, menu_id, resource_code, scope_name, scope_path, scope_type, remark, create_user, create_dept, create_time, update_user, update_time, status, is_deleted) VALUES(1911672693549273090, 1793182050816131074, 'market:dataSource:subAlias:list', '行情数据源-订阅别名列表', '/marketApi/dataSource/subAlias/list', 2, '', 1123598821738675201, 1123598813738675201, '2025-04-14 14:47:42', 1123598821738675201, '2025-04-14 14:47:42', 1, 0);
INSERT INTO blade_scope_api (id, menu_id, resource_code, scope_name, scope_path, scope_type, remark, create_user, create_dept, create_time, update_user, update_time, status, is_deleted) VALUES(1911672822645755906, 1793182050816131074, 'market:dataSource:subAlias:submit', '行情数据源-订阅别名新增或修改', '/marketApi/dataSource/subAlias/submit', 2, '', 1123598821738675201, 1123598813738675201, '2025-04-14 14:48:13', 1123598821738675201, '2025-04-14 14:49:00', 1, 0);
INSERT INTO blade_scope_api (id, menu_id, resource_code, scope_name, scope_path, scope_type, remark, create_user, create_dept, create_time, update_user, update_time, status, is_deleted) VALUES(1911672982335492098, 1793182050816131074, 'market:dataSource:subAlias:remove', '行情数据源-订阅别名删除', '/marketApi/dataSource/subAlias/remove', 2, '', 1123598821738675201, 1123598813738675201, '2025-04-14 14:48:51', 1123598821738675201, '2025-04-14 14:49:05', 1, 0);

-- [已废弃] 以下两条迁移与当前实际表结构冲突，已注释，勿执行
-- data_source_code 字段已恢复保留（存储行情源标识如 'mt5'）
-- sub_symbol 与 data_source_symbol 已同时存在于表中，无需重命名
-- ALTER TABLE trade_symbols DROP COLUMN data_source_code;
-- ALTER TABLE trade_symbols CHANGE data_source_symbol sub_symbol varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL COMMENT '订阅symbol';

-- 行情源类型字典
INSERT INTO blade_dict_biz (id, tenant_id, parent_id, code, dict_key, dict_value, sort, remark, is_sealed, is_deleted) VALUES(1915661941957517314, '000000', 0, 'market_datasource_type', '-1', '行情源类型', 666, '', 0, 0);
INSERT INTO blade_dict_biz (id, tenant_id, parent_id, code, dict_key, dict_value, sort, remark, is_sealed, is_deleted) VALUES(1915662545945681922, '000000', 1915661941957517314, 'market_datasource_type', 'PrimeXM', '{"key":"PRIMEXM","param":["host","port","username","password","senderCompId","targetCompId"],"icon":"upload/datasource/primexm.png"}', 1, '', 0, 0);
INSERT INTO blade_dict_biz (id, tenant_id, parent_id, code, dict_key, dict_value, sort, remark, is_sealed, is_deleted) VALUES(1915663042270257154, '000000', 1915661941957517314, 'market_datasource_type', 'MT5', '{"key":"MT5","param":["host","port","user","password"],"icon":"upload/datasource/mt5.png"}', 2, '', 0, 0);
INSERT INTO blade_dict_biz (id, tenant_id, parent_id, code, dict_key, dict_value, sort, remark, is_sealed, is_deleted) VALUES(1915663179012956161, '000000', 1915661941957517314, 'market_datasource_type', 'Binance', '{"key":"BINANCE","param":[],"icon":"upload/datasource/binance.png"}', 3, '', 0, 0);
-- [已删除] HUOBI 行情源已废弃，勿添加
-- INSERT INTO blade_dict_biz (...) VALUES(1915663381455233025, ... 'Huobi', ...);

-- 行情源超时切换
INSERT INTO blade_param (id, param_name, param_key, param_value, remark, create_user, create_dept, create_time, update_user, update_time, status, is_deleted) VALUES(1909158827451846658, '行情源超时切换', 'market.datasource.timeout', '5', NULL, 1123598821738675201, 1123598813738675201, '2025-04-07 16:18:30', 1123598821738675203, '2025-04-21 15:45:41', 1, 0);

-- 产品K线数据表
CREATE TABLE `market_symbol_kline` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主健ID',
  `symbol` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL COMMENT '交易品种',
  `kline_time` bigint(20) NOT NULL COMMENT 'K线时间',
  `kline_type` varchar(32) NOT NULL COMMENT 'K线类型',
  `open` decimal(24,8) DEFAULT NULL COMMENT '本阶段开盘价',
  `high` decimal(24,8) DEFAULT NULL COMMENT '本阶段最高价',
  `low` decimal(24,8) DEFAULT NULL COMMENT '本阶段最低价',
  `close` decimal(24,8) DEFAULT NULL COMMENT '本阶段收盘价',
  PRIMARY KEY (`id`),
  KEY `idx_symbol_type_time` (`symbol`,`kline_type`,`kline_time`)
) ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8mb4 COMMENT='产品K线数据';

------------------- 已更新 ---------------------

INSERT INTO blade_scope_api (id, menu_id, resource_code, scope_name, scope_path, scope_type, remark, create_user, create_dept, create_time, update_user, update_time, status, is_deleted)
VALUES(1935162009739649025, 1782968739495489538, 'core:accountGroup:clone', '交易账户组-克隆', '/coreApi/accountGroup/clone', 2, '', 1123598821738675201, 1123598813738675201, '2025-06-18 10:25:51', 1123598821738675201, '2025-06-18 10:25:51', 1, 0);

-- 业务线表修改
ALTER TABLE crm_client_group CHANGE is_kyc kyc_auth varchar(32) NOT NULL COMMENT 'KYC认证';
ALTER TABLE crm_client_group MODIFY COLUMN pay_way varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '支付方式';
ALTER TABLE crm_client_group ADD withdrawal_way varchar(255) NULL COMMENT '出金方式';
ALTER TABLE crm_client_group CHANGE withdrawal_way withdrawal_way varchar(255) NULL COMMENT '出金方式' AFTER pay_way;
ALTER TABLE crm_client_group ADD withdrawal_limit_count INT NULL COMMENT '出金申请次数';
ALTER TABLE crm_client_group CHANGE withdrawal_limit_count withdrawal_limit_count INT NULL COMMENT '出金申请次数' AFTER withdrawal_way;
ALTER TABLE crm_client_group ADD withdrawal_limit_money decimal(24,8) NULL COMMENT '出金金额（累计）';
ALTER TABLE crm_client_group CHANGE withdrawal_limit_money withdrawal_limit_money decimal(24,8) NULL COMMENT '出金金额（累计）' AFTER withdrawal_limit_count;
ALTER TABLE crm_client_group ADD withdrawal_limit_cycle INT NULL COMMENT '出金判断周期';
ALTER TABLE crm_client_group CHANGE withdrawal_limit_cycle withdrawal_limit_cycle INT NULL COMMENT '出金判断周期' AFTER withdrawal_limit_money;

-- trade_money_records 资金变更记录表新增订单号字段
ALTER TABLE trade_money_records ADD COLUMN order_no varchar(255) DEFAULT NULL COMMENT '订单号';
ALTER TABLE trade_money_records CHANGE order_no order_no varchar(255) DEFAULT NULL COMMENT '订单号' AFTER new_balance;

-- VTS 网站内容
CREATE TABLE `vts_website` (
  `id` bigint(64) NOT NULL COMMENT 'ID',
  `blog_type` varchar(255) DEFAULT NULL COMMENT '类型',
  `title_cn` varchar(512) DEFAULT NULL COMMENT '标题(中文)',
  `content_cn` text DEFAULT NULL COMMENT '内容(中文)',
  `title_en` varchar(500) DEFAULT NULL COMMENT '标题(英文)',
  `content_en` text DEFAULT NULL COMMENT '内容(英文)',
  `send_time` datetime DEFAULT NULL COMMENT '发送时间',
  `create_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='VTS网站内容';

INSERT INTO `blade_menu`(`id`, `parent_id`, `code`, `name`, `alias`, `path`, `source`, `sort`, `category`, `action`, `is_open`, `remark`, `is_deleted`)
VALUES ('1942877427503808514', 1123598815738675298, 'website', 'VTS网站内容', 'menu', '/resource/website', NULL, 1, 1, 0, 1, NULL, 0);
INSERT INTO `blade_menu`(`id`, `parent_id`, `code`, `name`, `alias`, `path`, `source`, `sort`, `category`, `action`, `is_open`, `remark`, `is_deleted`)
VALUES ('1942877427503808515', '1942877427503808514', 'website_add', '新增', 'add', '/resource/website/add', 'plus', 1, 2, 1, 1, NULL, 0);
INSERT INTO `blade_menu`(`id`, `parent_id`, `code`, `name`, `alias`, `path`, `source`, `sort`, `category`, `action`, `is_open`, `remark`, `is_deleted`)
VALUES ('1942877427503808516', '1942877427503808514', 'website_edit', '修改', 'edit', '/resource/website/edit', 'form', 2, 2, 2, 1, NULL, 0);
INSERT INTO `blade_menu`(`id`, `parent_id`, `code`, `name`, `alias`, `path`, `source`, `sort`, `category`, `action`, `is_open`, `remark`, `is_deleted`)
VALUES ('1942877427503808517', '1942877427503808514', 'website_delete', '删除', 'delete', '/api/vts/website/remove', 'delete', 3, 2, 3, 1, NULL, 0);
INSERT INTO `blade_menu`(`id`, `parent_id`, `code`, `name`, `alias`, `path`, `source`, `sort`, `category`, `action`, `is_open`, `remark`, `is_deleted`)
VALUES ('1942877427503808518', '1942877427503808514', 'website_view', '查看', 'view', '/resource/website/view', 'file-text', 4, 2, 2, 1, NULL, 0);

-- 调整美股排序到列表最后【2026-04-14】
UPDATE trade_symbols
SET sort_num = CASE symbol
  WHEN 'TSLA.NAS' THEN 308
  WHEN 'NVDA.NAS' THEN 309
  WHEN 'MSFT.NAS' THEN 310
  WHEN 'GOOG.NAS' THEN 311
  WHEN 'AAPL.NAS' THEN 312
  WHEN 'AMZN.NAS' THEN 313
END
WHERE symbol IN ('TSLA.NAS','NVDA.NAS','MSFT.NAS','GOOG.NAS','AAPL.NAS','AMZN.NAS');

-- 修复美股品种 symbol_conf_id 为空导致 trade-core 启动 NPE 问题【2026-04-14】
-- trade_symbols 里6个美股品种缺少 symbol_conf_id，导致账户组品种配置也为 NULL，启动时 NPE
UPDATE trade_symbols SET symbol_conf_id = 1848202215108427778
WHERE symbol IN ('TSLA.NAS','NVDA.NAS','MSFT.NAS','GOOG.NAS','AAPL.NAS','AMZN.NAS')
  AND symbol_conf_id IS NULL;

UPDATE trade_account_group_symbols SET symbol_conf_id = 1848202215108427778
WHERE symbols IN ('TSLA.NAS','NVDA.NAS','MSFT.NAS','GOOG.NAS','AAPL.NAS','AMZN.NAS')
  AND symbol_conf_id IS NULL
  AND is_deleted = 0;
