-- 创建 blade-develop 数据库
CREATE database if NOT EXISTS `blade-develop` default character set utf8mb4 collate utf8mb4_general_ci;
use `blade-develop`;

DROP TABLE IF EXISTS `blade_code`;
CREATE TABLE `blade_code` (
  `id` bigint(20) DEFAULT NULL,
  `model_id` bigint(20) DEFAULT NULL,
  `service_name` varchar(64) DEFAULT NULL,
  `code_name` varchar(64) DEFAULT NULL,
  `table_name` varchar(64) DEFAULT NULL,
  `table_prefix` varchar(64) DEFAULT NULL,
  `pk_name` varchar(32) DEFAULT NULL,
  `package_name` varchar(500) DEFAULT NULL,
  `template_type` varchar(32) DEFAULT NULL,
  `author` varchar(32) DEFAULT NULL,
  `sub_model_id` varchar(32) DEFAULT NULL,
  `sub_fk_id` varchar(32) DEFAULT NULL,
  `tree_id` varchar(32) DEFAULT NULL,
  `tree_pid` varchar(32) DEFAULT NULL,
  `tree_name` varchar(64) DEFAULT NULL,
  `base_mode` int(2) DEFAULT NULL,
  `wrap_mode` int(2) DEFAULT NULL,
  `feign_mode` int(2) DEFAULT NULL,
  `code_style` varchar(32) DEFAULT NULL,
  `api_path` varchar(2000) DEFAULT NULL,
  `web_path` varchar(2000) DEFAULT NULL,
  `is_deleted` int(2) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;


DROP TABLE IF EXISTS `blade_datasource`;
CREATE TABLE `blade_datasource` (
  `id` bigint(20) DEFAULT NULL,
  `category` int(2) DEFAULT NULL,
  `name` varchar(100) DEFAULT NULL,
  `driver_class` varchar(100) DEFAULT NULL,
  `url` varchar(500) DEFAULT NULL,
  `username` varchar(50) DEFAULT NULL,
  `password` varchar(50) DEFAULT NULL,
  `sharding_config` longtext,
  `remark` varchar(255) DEFAULT NULL,
  `create_user` bigint(20) DEFAULT NULL,
  `create_dept` bigint(20) DEFAULT NULL,
  `create_time` datetime DEFAULT NULL,
  `update_user` bigint(20) DEFAULT NULL,
  `update_time` datetime DEFAULT NULL,
  `status` int(2) DEFAULT NULL,
  `is_deleted` int(2) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;


DROP TABLE IF EXISTS `blade_model`;
CREATE TABLE `blade_model` (
  `id` bigint(20) DEFAULT NULL,
  `datasource_id` bigint(20) DEFAULT NULL,
  `model_name` varchar(50) DEFAULT NULL,
  `model_code` varchar(50) DEFAULT NULL,
  `model_table` varchar(100) DEFAULT NULL,
  `model_class` varchar(100) DEFAULT NULL,
  `model_remark` varchar(500) DEFAULT NULL,
  `create_user` bigint(20) DEFAULT NULL,
  `create_dept` bigint(20) DEFAULT NULL,
  `create_time` datetime DEFAULT NULL,
  `update_user` bigint(20) DEFAULT NULL,
  `update_time` datetime DEFAULT NULL,
  `status` int(2) DEFAULT NULL,
  `is_deleted` int(2) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;


DROP TABLE IF EXISTS `blade_model_prototype`;
CREATE TABLE `blade_model_prototype` (
  `id` bigint(20) DEFAULT NULL,
  `model_id` bigint(20) DEFAULT NULL,
  `jdbc_name` varchar(50) DEFAULT NULL,
  `jdbc_type` varchar(20) DEFAULT NULL,
  `jdbc_comment` varchar(500) DEFAULT NULL,
  `property_type` varchar(20) DEFAULT NULL,
  `property_entity` varchar(500) DEFAULT NULL,
  `property_name` varchar(50) DEFAULT NULL,
  `is_list` int(2) DEFAULT NULL,
  `is_form` int(2) DEFAULT NULL,
  `is_row` int(2) DEFAULT NULL,
  `component_type` varchar(50) DEFAULT NULL,
  `dict_code` varchar(50) DEFAULT NULL,
  `is_required` int(2) DEFAULT NULL,
  `is_query` int(2) DEFAULT NULL,
  `query_type` varchar(50) DEFAULT NULL,
  `create_user` bigint(20) DEFAULT NULL,
  `create_dept` bigint(20) DEFAULT NULL,
  `create_time` datetime DEFAULT NULL,
  `update_user` bigint(20) DEFAULT NULL,
  `update_time` datetime DEFAULT NULL,
  `status` int(2) DEFAULT NULL,
  `is_deleted` int(2) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
