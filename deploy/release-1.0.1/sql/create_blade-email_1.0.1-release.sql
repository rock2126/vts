-- 创建 blade-email 数据库
CREATE database if NOT EXISTS `blade-email` default character set utf8mb4 collate utf8mb4_general_ci;
use `blade-email`;

DROP TABLE IF EXISTS `blade_email_config`;
CREATE TABLE `blade_email_config` (
  `id` bigint(64) NOT NULL COMMENT 'ID',
  `tenant_id` varchar(12) DEFAULT NULL COMMENT '租户ID',
  `receive_type` int(2) DEFAULT NULL COMMENT '接收服务器类型',
  `receive_host` varchar(50) DEFAULT NULL COMMENT '接收服务器地址',
  `receive_port` int(5) DEFAULT NULL COMMENT '接收服务器端口',
  `receive_ssl` int(2) DEFAULT '1' COMMENT '接收服务器是否开启SSL',
  `user_name` varchar(64) DEFAULT NULL COMMENT '邮箱地址',
  `password` varchar(64) DEFAULT NULL COMMENT '密码',
  `smtp_host` varchar(50) DEFAULT NULL COMMENT 'SMTP服务器',
  `smtp_port` int(5) DEFAULT '465' COMMENT 'SMTP端口',
  `smtp_ssl` int(2) DEFAULT '1' COMMENT 'SMTP是否开启SSL',
  `timeout` varchar(12) DEFAULT '3000' COMMENT '超时时间',
  `init_status` int(2) DEFAULT '0' COMMENT '初始化状态',
  `create_user` bigint(64) DEFAULT NULL COMMENT '创建人',
  `create_dept` bigint(64) DEFAULT NULL COMMENT '创建部门',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  `update_time` datetime DEFAULT NULL COMMENT '修改时间',
  `update_user` bigint(64) DEFAULT NULL COMMENT '修改人',
  `status` int(2) NOT NULL COMMENT '状态',
  `is_deleted` int(2) NOT NULL COMMENT '是否删除：关联字典yes_no',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 ROW_FORMAT=DYNAMIC COMMENT='我的邮箱配置';


DROP TABLE IF EXISTS `blade_email_inbox`;
CREATE TABLE `blade_email_inbox` (
  `id` bigint(64) NOT NULL COMMENT 'ID',
  `tenant_id` varchar(12) DEFAULT NULL COMMENT '租户ID',
  `cof_mail_id` bigint(64) DEFAULT NULL COMMENT '所属邮箱标识',
  `u_id` varchar(500) DEFAULT NULL COMMENT '邮件服务器标识',
  `subject` varchar(500) DEFAULT NULL COMMENT '主题',
  `from_user` varchar(500) DEFAULT NULL COMMENT '发件人',
  `to_user` blob COMMENT '收件人',
  `cc_user` blob COMMENT '抄送人',
  `bcc_user` blob COMMENT '密送人',
  `content` longblob COMMENT '邮件内容',
  `attach_info` blob COMMENT '附件信息',
  `send_time` datetime DEFAULT NULL COMMENT '收件时间',
  `create_user` bigint(64) DEFAULT NULL COMMENT '创建人',
  `create_dept` bigint(64) DEFAULT NULL COMMENT '创建部门',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  `update_time` datetime DEFAULT NULL COMMENT '修改时间',
  `update_user` bigint(64) DEFAULT NULL COMMENT '修改人',
  `status` int(2) DEFAULT NULL COMMENT '状态',
  `is_deleted` int(2) DEFAULT NULL COMMENT '是否删除：关联字典yes_no',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 ROW_FORMAT=DYNAMIC COMMENT='收件箱';


DROP TABLE IF EXISTS `blade_email_outbox`;
CREATE TABLE `blade_email_outbox` (
  `id` bigint(64) NOT NULL COMMENT 'ID',
  `tenant_id` varchar(12) DEFAULT NULL COMMENT '租户ID',
  `cof_mail_id` bigint(64) DEFAULT NULL COMMENT '所属邮箱标识',
  `subject` varchar(500) DEFAULT NULL COMMENT '主题',
  `from_user` varchar(500) DEFAULT NULL COMMENT '发件人',
  `to_user` varchar(2000) DEFAULT NULL COMMENT '收件人',
  `cc_user` varchar(2000) DEFAULT NULL COMMENT '抄送人',
  `bcc_user` varchar(2000) DEFAULT NULL COMMENT '密送人',
  `content` text COMMENT '邮件内容',
  `attach_info` blob COMMENT '附件信息',
  `create_user` bigint(64) DEFAULT NULL COMMENT '创建人',
  `create_dept` bigint(64) DEFAULT NULL COMMENT '创建部门',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  `update_time` datetime DEFAULT NULL COMMENT '修改时间',
  `update_user` bigint(64) DEFAULT NULL COMMENT '修改人',
  `status` int(2) DEFAULT NULL COMMENT '状态',
  `is_deleted` int(2) DEFAULT NULL COMMENT '是否删除：关联字典yes_no',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 ROW_FORMAT=DYNAMIC COMMENT='发件箱';


DROP TABLE IF EXISTS `blade_email_plat_address`;
CREATE TABLE `blade_email_plat_address` (
  `id` bigint(64) NOT NULL COMMENT 'ID',
  `tenant_id` varchar(12) DEFAULT NULL COMMENT '租户ID',
  `name` varchar(64) DEFAULT NULL COMMENT '名称',
  `group_desc` varchar(128) DEFAULT NULL COMMENT '描述',
  `group_element` varchar(2000) DEFAULT NULL COMMENT '成员',
  `create_user` bigint(64) DEFAULT NULL COMMENT '创建人',
  `create_dept` bigint(64) DEFAULT NULL COMMENT '创建部门',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  `update_time` datetime DEFAULT NULL COMMENT '修改时间',
  `update_user` bigint(64) DEFAULT NULL COMMENT '修改人',
  `status` int(2) DEFAULT NULL COMMENT '状态',
  `is_deleted` int(2) DEFAULT NULL COMMENT '是否删除：关联字典yes_no',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 ROW_FORMAT=DYNAMIC COMMENT='邮件收件人组配置';


DROP TABLE IF EXISTS `blade_email_plat_from`;
CREATE TABLE `blade_email_plat_from` (
  `id` bigint(64) NOT NULL COMMENT 'ID',
  `tenant_id` varchar(12) DEFAULT NULL COMMENT '租户ID',
  `email_name` varchar(64) DEFAULT NULL COMMENT '邮箱名称',
  `user_name` varchar(64) DEFAULT NULL COMMENT '邮箱地址',
  `password` varchar(64) DEFAULT NULL COMMENT '密码',
  `host` varchar(50) DEFAULT NULL COMMENT '邮箱服务器',
  `port` int(5) DEFAULT '465' COMMENT '邮件发送端口',
  `enable_ssl` int(2) DEFAULT '1' COMMENT '是否开启ssl，关联字典yes_no',
  `timeout` int(5) DEFAULT '3000' COMMENT '超时时间',
  `create_user` bigint(64) DEFAULT NULL COMMENT '创建人',
  `create_dept` bigint(64) DEFAULT NULL COMMENT '创建部门',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  `update_time` datetime DEFAULT NULL COMMENT '修改时间',
  `update_user` bigint(64) DEFAULT NULL COMMENT '修改人',
  `status` int(2) NOT NULL COMMENT '状态',
  `is_deleted` int(2) NOT NULL COMMENT '是否删除：关联字典yes_no',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 ROW_FORMAT=DYNAMIC COMMENT='平台发件人';


DROP TABLE IF EXISTS `blade_email_strategy`;
CREATE TABLE `blade_email_strategy` (
  `id` bigint(64) NOT NULL COMMENT 'ID',
  `code` varchar(255) DEFAULT NULL COMMENT '策略code',
  `template_id` bigint(64) DEFAULT NULL COMMENT '模版ID',
  `tenant_id` varchar(12) DEFAULT NULL COMMENT '租户ID',
  `subject` varchar(128) DEFAULT NULL COMMENT '邮件主题',
  `sender_id` bigint(64) DEFAULT NULL COMMENT '邮件发送人Id',
  `to_id` varchar(1000) DEFAULT NULL COMMENT '收件人id',
  `cc_id` varchar(1000) DEFAULT NULL COMMENT '抄送人id',
  `bcc_to_id` varchar(1000) DEFAULT NULL COMMENT '密送人id',
  `type` int(2) DEFAULT NULL COMMENT '发送类型，0短信，1邮件',
  `create_user` bigint(64) DEFAULT NULL COMMENT '创建人',
  `create_dept` bigint(64) DEFAULT NULL COMMENT '创建部门',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  `update_time` datetime DEFAULT NULL COMMENT '修改时间',
  `update_user` bigint(64) DEFAULT NULL COMMENT '修改人',
  `status` int(2) DEFAULT NULL COMMENT '状态',
  `is_deleted` int(2) DEFAULT NULL COMMENT '是否删除：关联字典yes_no',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 ROW_FORMAT=DYNAMIC COMMENT='邮件发送策略';


DROP TABLE IF EXISTS `blade_email_template`;
CREATE TABLE `blade_email_template` (
  `id` bigint(64) NOT NULL COMMENT 'ID',
  `tenant_id` varchar(12) DEFAULT NULL COMMENT '租户ID',
  `code` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL COMMENT '模版Code',
  `name` varchar(64) DEFAULT NULL COMMENT '模版名称',
  `remark` varchar(128) DEFAULT NULL COMMENT '模版描述',
  `content` varchar(5000) DEFAULT NULL COMMENT '模版内容',
  `language` varchar(128) DEFAULT NULL COMMENT '语言',
  `send_switch` int(2) NOT NULL COMMENT '发送开关',
  `create_user` bigint(64) DEFAULT NULL COMMENT '创建人',
  `create_dept` bigint(64) DEFAULT NULL COMMENT '创建部门',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  `update_time` datetime DEFAULT NULL COMMENT '修改时间',
  `update_user` bigint(64) DEFAULT NULL COMMENT '修改人',
  `status` int(2) DEFAULT NULL COMMENT '状态',
  `is_deleted` int(2) DEFAULT NULL COMMENT '是否删除：关联字典yes_no',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE KEY `unique_code_language` (`code`,`language`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 ROW_FORMAT=DYNAMIC COMMENT='邮件内容模版';

