# blade-develop 代码生成器

### 建表语句 SQL
```
CREATE TABLE `blade_datasource` (
  `id` bigint(20) NOT NULL COMMENT '主键',
  `category` int(2) DEFAULT '1' COMMENT '数据源类型',
  `name` varchar(100) DEFAULT NULL COMMENT '名称',
  `driver_class` varchar(100) DEFAULT NULL COMMENT '驱动类',
  `url` varchar(500) DEFAULT NULL COMMENT '连接地址',
  `username` varchar(50) DEFAULT NULL COMMENT '用户名',
  `password` varchar(50) DEFAULT NULL COMMENT '密码',
  `sharding_config` longtext COMMENT '分库分表配置',
  `remark` varchar(255) DEFAULT NULL COMMENT '备注',
  `create_user` bigint(20) DEFAULT NULL COMMENT '创建人',
  `create_dept` bigint(20) DEFAULT NULL COMMENT '创建部门',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  `update_user` bigint(20) DEFAULT NULL COMMENT '修改人',
  `update_time` datetime DEFAULT NULL COMMENT '修改时间',
  `status` int(2) DEFAULT NULL COMMENT '状态',
  `is_deleted` int(2) DEFAULT NULL COMMENT '是否已删除',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='数据源配置表';

CREATE TABLE `blade_code` (
  `id` bigint(20) NOT NULL COMMENT '主键',
  `model_id` bigint(20) DEFAULT NULL COMMENT '数据模型主键',
  `service_name` varchar(64) DEFAULT NULL COMMENT '服务名称',
  `code_name` varchar(64) DEFAULT NULL COMMENT '模块名称',
  `table_name` varchar(64) DEFAULT NULL COMMENT '表名',
  `table_prefix` varchar(64) DEFAULT NULL COMMENT '表前缀',
  `pk_name` varchar(32) DEFAULT NULL COMMENT '主键名',
  `package_name` varchar(500) DEFAULT NULL COMMENT '后端包名',
  `template_type` varchar(32) DEFAULT NULL COMMENT '模版类型',
  `author` varchar(32) DEFAULT NULL COMMENT '作者信息',
  `sub_model_id` varchar(32) DEFAULT NULL COMMENT '子表模型主键',
  `sub_fk_id` varchar(32) DEFAULT NULL COMMENT '子表绑定外键',
  `tree_id` varchar(32) DEFAULT NULL COMMENT '树主键字段',
  `tree_pid` varchar(32) DEFAULT NULL COMMENT '树父主键字段',
  `tree_name` varchar(64) DEFAULT NULL COMMENT '树名称字段',
  `base_mode` int(2) DEFAULT NULL COMMENT '基础业务模式',
  `wrap_mode` int(2) DEFAULT NULL COMMENT '包装器模式',
  `feign_mode` int(2) DEFAULT NULL COMMENT '远程调用模式',
  `code_style` varchar(32) DEFAULT NULL COMMENT '代码风格',
  `api_path` varchar(2000) DEFAULT NULL COMMENT '后端路径',
  `web_path` varchar(2000) DEFAULT NULL COMMENT '前端路径',
  `is_deleted` int(2) DEFAULT '0' COMMENT '是否已删除',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='代码生成表';

CREATE TABLE `blade_model` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键',
  `datasource_id` bigint(20) DEFAULT NULL COMMENT '数据源主键',
  `model_name` varchar(50) DEFAULT NULL COMMENT '模型名称',
  `model_code` varchar(50) DEFAULT NULL COMMENT '模型编号',
  `model_table` varchar(100) DEFAULT NULL COMMENT '物理表名',
  `model_class` varchar(100) DEFAULT NULL COMMENT '模型类名',
  `model_remark` varchar(500) DEFAULT NULL COMMENT '模型备注',
  `create_user` bigint(20) DEFAULT NULL COMMENT '创建人',
  `create_dept` bigint(20) DEFAULT NULL COMMENT '创建部门',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  `update_user` bigint(20) DEFAULT NULL COMMENT '修改人',
  `update_time` datetime DEFAULT NULL COMMENT '修改时间',
  `status` int(2) DEFAULT NULL COMMENT '状态',
  `is_deleted` int(2) DEFAULT NULL COMMENT '是否已删除',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=1815205031060029443 DEFAULT CHARSET=utf8mb4 COMMENT='数据模型表';

CREATE TABLE `blade_model_prototype` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键',
  `model_id` bigint(20) DEFAULT NULL COMMENT '模型主键',
  `jdbc_name` varchar(50) DEFAULT NULL COMMENT '物理列名',
  `jdbc_type` varchar(20) DEFAULT NULL COMMENT '物理类型',
  `jdbc_comment` varchar(500) DEFAULT NULL COMMENT '注释说明',
  `property_type` varchar(20) DEFAULT NULL COMMENT '实体类型',
  `property_entity` varchar(500) DEFAULT NULL COMMENT '实体类型引用',
  `property_name` varchar(50) DEFAULT NULL COMMENT '实体列名',
  `is_list` int(2) DEFAULT NULL COMMENT '列表显示',
  `is_form` int(2) DEFAULT NULL COMMENT '表单显示',
  `is_row` int(2) DEFAULT NULL COMMENT '独占一行',
  `component_type` varchar(50) DEFAULT NULL COMMENT '组件类型',
  `dict_code` varchar(50) DEFAULT NULL COMMENT '字典编码',
  `is_required` int(2) DEFAULT NULL COMMENT '是否必填',
  `is_query` int(2) DEFAULT NULL COMMENT '查询配置',
  `query_type` varchar(50) DEFAULT NULL COMMENT '查询配置',
  `create_user` bigint(20) DEFAULT NULL COMMENT '创建人',
  `create_dept` bigint(20) DEFAULT NULL COMMENT '创建部门',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  `update_user` bigint(20) DEFAULT NULL COMMENT '修改人',
  `update_time` datetime DEFAULT NULL COMMENT '修改时间',
  `status` int(2) DEFAULT NULL COMMENT '状态',
  `is_deleted` int(2) DEFAULT NULL COMMENT '是否已删除',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=1815205137716985858 DEFAULT CHARSET=utf8mb4 COMMENT='数据原型表';
```

### 初始化数据 SQL 【基础模版数据】
```
-- 数据源配置表
INSERT INTO blade_datasource
(id, category, name, driver_class, url, username, password, sharding_config, remark, create_user, create_dept, create_time, update_user, update_time, status, is_deleted)
VALUES(1161483357481541634, 1, 'mysql', 'com.mysql.cj.jdbc.Driver', 'jdbc:mysql://192.168.5.60:3306/stellux-db-1.0.1?useSSL=false&useUnicode=true&characterEncoding=utf-8&zeroDateTimeBehavior=convertToNull&transformedBitIsBoolean=true&tinyInt1isBit=false&allowMultiQueries=true&serverTimezone=GMT%2B8&allowPublicKeyRetrieval=true', 'root', '121513797', '', 'mysql', 1123598821738675201, 1123598813738675201, '2020-08-08 12:20:06', 1123598821738675201, '2024-07-15 09:39:45', 1, 0);
INSERT INTO blade_datasource
(id, category, name, driver_class, url, username, password, sharding_config, remark, create_user, create_dept, create_time, update_user, update_time, status, is_deleted)
VALUES(1161483504353484802, 1, 'postgresql', 'org.postgresql.Driver', 'jdbc:postgresql://127.0.0.1:5432/bladex', 'postgres', '123456', NULL, 'postgresql', 1123598821738675201, 1123598813738675201, '2020-08-08 12:20:02', 1123598821738675201, '2020-08-08 12:20:02', 1, 0);
INSERT INTO blade_datasource
(id, category, name, driver_class, url, username, password, sharding_config, remark, create_user, create_dept, create_time, update_user, update_time, status, is_deleted)
VALUES(1161483594023510018, 1, 'oracle', 'oracle.jdbc.OracleDriver', 'jdbc:oracle:thin:@127.0.0.1:1521:orcl', 'BLADEX', 'BLADEX', NULL, 'oracle', 1123598821738675201, 1123598813738675201, '2020-08-08 12:20:03', 1123598821738675201, '2020-08-08 12:20:03', 1, 0);
INSERT INTO blade_datasource
(id, category, name, driver_class, url, username, password, sharding_config, remark, create_user, create_dept, create_time, update_user, update_time, status, is_deleted)
VALUES(1161483594023510020, 1, 'sqlserver', 'com.microsoft.sqlserver.jdbc.SQLServerDriver', 'jdbc:sqlserver://127.0.0.1:1433;DatabaseName=bladex', 'bladex', 'bladex', NULL, 'sqlserver', 1123598821738675201, 1123598813738675201, '2020-08-08 12:20:03', 1123598821738675201, '2020-08-08 12:20:03', 1, 0);
```

### 清理数据 SQL 【全部清理】
```
truncate table blade_datasource;
truncate table blade_code;
truncate table blade_model;
truncate table blade_model_prototype;
```