-- 创建 license-client 数据库
CREATE database if NOT EXISTS `license-client` default character set utf8mb4 collate utf8mb4_general_ci;
use `license-client`;


DROP TABLE IF EXISTS `license_current_auth`;
CREATE TABLE `license_current_auth` (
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
  `secret_type` int(11) DEFAULT NULL COMMENT '密钥类型',
  `public_key` text COMMENT '公钥',
  `encrypt_lic` text COMMENT '密文授权字符串',
  `available` int(11) DEFAULT '1' COMMENT '可用状态',
  `last_export_id` bigint(20) DEFAULT '0' COMMENT '上次导出ID',
  `last_export_time` timestamp NULL DEFAULT NULL COMMENT '上次导出时间',
  `trade_count` int(11) DEFAULT NULL COMMENT '交易次数',
  `trade_amount` decimal(32,8) DEFAULT NULL COMMENT '交易额',
  PRIMARY KEY (`id`) USING BTREE,
  KEY `tenant_id` (`tenant_id`,`is_deleted`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 ROW_FORMAT=DYNAMIC COMMENT='系统当前授权';


DROP TABLE IF EXISTS `license_tenant`;
CREATE TABLE `license_tenant` (
  `id` bigint(20) NOT NULL COMMENT '主键',
  `tenant_id` varchar(12) DEFAULT '000000' COMMENT '租户ID',
  `create_user` bigint(20) DEFAULT NULL COMMENT '创建人',
  `create_dept` bigint(20) DEFAULT NULL COMMENT '创建部门',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  `update_user` bigint(20) DEFAULT NULL COMMENT '修改人',
  `update_time` datetime DEFAULT NULL COMMENT '修改时间',
  `status` int(11) DEFAULT NULL COMMENT '状态',
  `is_deleted` int(11) DEFAULT NULL COMMENT '是否已删除',
  `license_type` varchar(32) DEFAULT NULL COMMENT 'license类型',
  `validate_date` datetime DEFAULT NULL COMMENT '有效期',
  `limit_dept` int(11) DEFAULT NULL COMMENT '机构限制',
  `limit_tenant_id` varchar(12) DEFAULT NULL COMMENT '授权租户ID',
  `license_params` varchar(500) DEFAULT NULL COMMENT 'license参数',
  `remark` varchar(255) DEFAULT NULL COMMENT '备注',
  PRIMARY KEY (`id`) USING BTREE,
  KEY `tenant_id` (`tenant_id`,`is_deleted`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 ROW_FORMAT=DYNAMIC COMMENT='租户授权管理';


DROP TABLE IF EXISTS `license_trade_amount_records`;
CREATE TABLE `license_trade_amount_records` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主健ID',
  `start_time` datetime NOT NULL COMMENT '开始时间',
  `end_time` datetime NOT NULL COMMENT '结束时间',
  `trade_count` int(11) NOT NULL COMMENT '交易次数',
  `trade_amount` decimal(32,8) NOT NULL COMMENT '交易额',
  `cipher_text` varchar(1024) NOT NULL COMMENT '密文',
  `sign` varchar(64) NOT NULL COMMENT 'Hash签名',
  `license_id` varchar(64) NOT NULL COMMENT 'licenseID',
  `create_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=461 DEFAULT CHARSET=utf8mb4 COMMENT='交易额记录表';

