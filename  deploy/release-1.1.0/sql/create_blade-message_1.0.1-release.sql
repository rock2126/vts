-- 创建 blade-message 数据库
CREATE database if NOT EXISTS `blade-message` default character set utf8mb4 collate utf8mb4_general_ci;
use `blade-message`;


DROP TABLE IF EXISTS `blade_message`;
CREATE TABLE `blade_message` (
  `id` bigint(64) NOT NULL AUTO_INCREMENT,
  `message_log_id` bigint(64) DEFAULT NULL COMMENT '消息发送记录id',
  `type` int(2) DEFAULT NULL COMMENT '类型 1单发 2群发 3审批通知',
  `title` varchar(64) DEFAULT NULL COMMENT '标题',
  `content` varchar(255) DEFAULT NULL COMMENT '内容',
  `grade` int(11) DEFAULT '20' COMMENT '消息等级',
  `receive_user` bigint(64) DEFAULT NULL COMMENT '接收人',
  `create_user` bigint(64) DEFAULT NULL COMMENT '创建人',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  `read_time` datetime DEFAULT NULL COMMENT '已读时间',
  `is_read` int(2) DEFAULT '1' COMMENT '是否已读 0已读 1未读',
  `status` int(2) DEFAULT NULL COMMENT '状态',
  `is_deleted` int(2) DEFAULT NULL COMMENT '是否已删除',
  `create_dept` bigint(64) DEFAULT NULL,
  `update_user` bigint(64) DEFAULT NULL,
  `update_time` datetime DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=1901925079715733507 DEFAULT CHARSET=utf8mb4 COMMENT='消息详情表';


DROP TABLE IF EXISTS `blade_message_log`;
CREATE TABLE `blade_message_log` (
  `id` bigint(11) NOT NULL,
  `title` varchar(64) DEFAULT NULL COMMENT '标题',
  `content` varchar(255) DEFAULT NULL COMMENT '内容',
  `receive_user` bigint(11) DEFAULT NULL COMMENT '接收人',
  `receive_group` varchar(1000) DEFAULT NULL COMMENT '接收角色',
  `type` int(2) DEFAULT NULL COMMENT '类型 1单发 2群发',
  `grade` int(11) DEFAULT '20' COMMENT '消息等级',
  `create_user` bigint(11) DEFAULT NULL COMMENT '创建人',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  `status` int(2) DEFAULT NULL,
  `update_user` bigint(64) DEFAULT NULL,
  `update_time` datetime DEFAULT NULL,
  `create_dept` bigint(64) DEFAULT NULL,
  `is_deleted` int(2) DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='消息发送记录';


DROP TABLE IF EXISTS `blade_message_template`;
CREATE TABLE `blade_message_template` (
  `id` bigint(20) NOT NULL COMMENT '主健ID',
  `code` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL COMMENT '消息Code',
  `type` varchar(32) NOT NULL COMMENT '消息类型',
  `title` varchar(255) NOT NULL COMMENT '标题',
  `content` varchar(1024) NOT NULL COMMENT '内容',
  `grade` varchar(32) NOT NULL COMMENT '消息等级',
  `language` varchar(128) NOT NULL COMMENT '语言',
  `send_switch` int(2) NOT NULL COMMENT '发送开关',
  `is_save` int(2) NOT NULL COMMENT '是否保存',
  `remark` varchar(1024) DEFAULT NULL COMMENT '备注',
  `create_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `unique_code_language` (`code`,`language`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='消息模版';

