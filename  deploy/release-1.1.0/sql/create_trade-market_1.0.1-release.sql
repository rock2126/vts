-- 创建 trade-market 数据库
CREATE database if NOT EXISTS `trade-market` default character set utf8mb4 collate utf8mb4_general_ci;
use `trade-market`;


DROP TABLE IF EXISTS `market_data_source`;
CREATE TABLE `market_data_source` (
  `id` bigint(20) NOT NULL COMMENT '主健ID',
  `name` varchar(255) NOT NULL COMMENT '数据源名称',
  `code` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL COMMENT '数据源代码',
  `img_url` varchar(255) DEFAULT NULL COMMENT '图标',
  `sync_symbol_url` varchar(255) DEFAULT NULL COMMENT '同步品种数据URL',
  `sync_kline_url` varchar(255) DEFAULT NULL COMMENT '同步K线数据URL',
  `status` varchar(32) NOT NULL COMMENT '状态',
  `remark` varchar(1024) DEFAULT NULL COMMENT '备注',
  `create_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `code` (`code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='行情数据源';


DROP TABLE IF EXISTS `market_symbol`;
CREATE TABLE `market_symbol` (
  `id` bigint(20) NOT NULL COMMENT '主健ID',
  `data_source_code` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL COMMENT '数据源code',
  `symbol` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL COMMENT '品种代码',
  `name` varchar(64) NOT NULL COMMENT '品种名称',
  `base_currency` varchar(32) DEFAULT NULL COMMENT '基础货币',
  `quote_currency` varchar(32) DEFAULT NULL COMMENT '报价货币',
  `price_precision` int(11) NOT NULL COMMENT '价格精度',
  `status` varchar(32) NOT NULL COMMENT '状态',
  `remark` varchar(1024) DEFAULT NULL COMMENT '备注',
  `create_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `data_source_code` (`data_source_code`,`symbol`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='数据源产品';


DROP TABLE IF EXISTS `market_symbol_kline`;
CREATE TABLE `market_symbol_kline` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主健ID',
  `data_source_code` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL COMMENT '数据源code',
  `symbol` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL COMMENT '交易品种',
  `kline_time` bigint(20) NOT NULL COMMENT 'K线时间',
  `kline_type` varchar(32) NOT NULL COMMENT 'K线类型',
  `amount` decimal(24,8) DEFAULT NULL COMMENT '以基础币种计量的交易量',
  `count` decimal(24,8) DEFAULT NULL COMMENT '交易次数',
  `open` decimal(24,8) DEFAULT NULL COMMENT '本阶段开盘价',
  `close` decimal(24,8) DEFAULT NULL COMMENT '本阶段收盘价',
  `low` decimal(24,8) DEFAULT NULL COMMENT '本阶段最低价',
  `high` decimal(24,8) DEFAULT NULL COMMENT '本阶段最高价',
  `vol` decimal(24,8) DEFAULT NULL COMMENT '以报价币种计量的交易量',
  PRIMARY KEY (`id`),
  KEY `idx_code_symbol_type_time` (`data_source_code`,`symbol`,`kline_type`,`kline_time`)
) ENGINE=InnoDB AUTO_INCREMENT=5515616 DEFAULT CHARSET=utf8mb4 COMMENT='产品K线数据';


DROP TABLE IF EXISTS `market_symbol_price`;
CREATE TABLE `market_symbol_price` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主健ID',
  `data_source_code` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL COMMENT '数据源code',
  `symbol` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL COMMENT '交易品种',
  `buy` decimal(24,8) DEFAULT NULL COMMENT '买一价',
  `buy_size` decimal(24,8) DEFAULT NULL COMMENT '买一量',
  `sell` decimal(24,8) DEFAULT NULL COMMENT '卖一价',
  `sell_size` decimal(24,8) DEFAULT NULL COMMENT '卖一量',
  `is_clear` int(1) NOT NULL DEFAULT '1' COMMENT '是否定期清理',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='产品实时报价';

