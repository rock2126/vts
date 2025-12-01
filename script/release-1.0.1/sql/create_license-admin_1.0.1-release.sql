-- 创建 license-admin 数据库
CREATE database if NOT EXISTS `license-admin` default character set utf8mb4 collate utf8mb4_general_ci;
use `license-admin`;


DROP TABLE IF EXISTS `license_platform`;
CREATE TABLE `license_platform` (
  `id` bigint(20) NOT NULL COMMENT '主键',
  `tenant_id` varchar(12) DEFAULT '000000' COMMENT '租户ID',
  `create_user` bigint(20) DEFAULT NULL COMMENT '创建人',
  `create_dept` bigint(20) DEFAULT NULL COMMENT '创建部门',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  `update_user` bigint(20) DEFAULT NULL COMMENT '修改人',
  `update_time` datetime DEFAULT NULL COMMENT '修改时间',
  `status` int(11) DEFAULT NULL COMMENT '状态',
  `is_deleted` int(11) DEFAULT NULL COMMENT '是否已删除',
  `license_id` varchar(64) DEFAULT NULL COMMENT 'licenseID',
  `machine_sn` text,
  `validate_date` datetime DEFAULT NULL COMMENT '有效期',
  `license_type` varchar(32) DEFAULT NULL COMMENT 'license类型',
  `license_params` varchar(500) DEFAULT NULL COMMENT 'license参数',
  `remark` varchar(255) DEFAULT NULL COMMENT '备注',
  `project_name` varchar(255) DEFAULT NULL COMMENT '项目名称',
  `secret_type` int(11) DEFAULT NULL COMMENT '密钥类型',
  `public_key` text CHARACTER SET utf8 COMMENT '公钥',
  `private_key` text COMMENT '私钥',
  `grace_period` int(11) DEFAULT '0' COMMENT '宽限天数',
  `audit_status` varchar(12) DEFAULT '1' COMMENT '审核状态',
  `audit_comment` varchar(255) DEFAULT NULL COMMENT '审核意见',
  `remote_check_enable` varchar(2) DEFAULT NULL COMMENT '远程授权',
  PRIMARY KEY (`id`) USING BTREE,
  KEY `tenant_id` (`tenant_id`,`is_deleted`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 ROW_FORMAT=DYNAMIC COMMENT='平台授权管理';


DROP TABLE IF EXISTS `license_platform_trade_amount`;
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
) ENGINE=InnoDB AUTO_INCREMENT=139 DEFAULT CHARSET=utf8mb4 COMMENT='平台交易额记录';

