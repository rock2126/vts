-- 创建 trade-websocket 数据库
CREATE database if NOT EXISTS `trade-websocket` default character set utf8mb4 collate utf8mb4_general_ci;
use `trade-websocket`;


DROP TABLE IF EXISTS `trade_websocket_client_info`;
CREATE TABLE `trade_websocket_client_info` (
  `id` bigint(20) NOT NULL COMMENT '主键',
  `tenant_id` varchar(12) DEFAULT '000000' COMMENT '租户ID',
  `create_user` bigint(20) DEFAULT NULL COMMENT '创建人',
  `create_dept` bigint(20) DEFAULT NULL COMMENT '创建部门',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  `update_user` bigint(20) DEFAULT NULL COMMENT '修改人',
  `update_time` datetime DEFAULT NULL COMMENT '修改时间',
  `status` int(11) DEFAULT NULL COMMENT '状态，1已连接',
  `is_deleted` int(11) DEFAULT NULL COMMENT '是否已删除',
  `user_id` bigint(20) DEFAULT NULL COMMENT '用户ID',
  `user_name` varchar(256) DEFAULT NULL COMMENT '用户名称',
  `session_num` int(11) DEFAULT NULL COMMENT '会话数量',
  PRIMARY KEY (`id`) USING BTREE,
  KEY `tenant_id` (`tenant_id`,`is_deleted`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 ROW_FORMAT=DYNAMIC COMMENT='客户端信息';

