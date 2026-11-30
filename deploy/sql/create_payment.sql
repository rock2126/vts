CREATE TABLE `payment_callback_log` (
  `id` bigint(20) NOT NULL COMMENT '主健ID',
  `event_key` char(64) CHARACTER SET ascii COLLATE ascii_bin DEFAULT NULL,
  `retry_count` int NOT NULL DEFAULT 0,
  `callback_type` tinyint(4) DEFAULT NULL COMMENT '1为充值回调，2为提币回调,3为订单回调',
  `channel_no` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin DEFAULT NULL COMMENT '渠道编号',
  `order_no` varchar(128) DEFAULT NULL COMMENT '订单号标识',
  `symbol` varchar(128) DEFAULT NULL COMMENT '币种标识',
  `address` varchar(128) DEFAULT NULL COMMENT '充值地址',
  `amount` decimal(24,8) unsigned DEFAULT '0.00000000' COMMENT '充值金额',
  `status` int(2) DEFAULT '1' COMMENT '1初始化状态2已处理，3处理失败',
  `txid` varchar(32) DEFAULT NULL COMMENT '交易哈希值',
  `memo` varchar(255) DEFAULT NULL,
  `block_height` varchar(1024) DEFAULT NULL COMMENT '区块高度',
  `block_time` int(11) DEFAULT NULL,
  `data_body` longtext COMMENT '原始数据报文体',
  `create_time` timestamp NULL DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `is_deleted` int(1) NOT NULL DEFAULT '0' COMMENT '是否删除',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_callback_event` (`event_key`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='充提提币订单回调日志表';


CREATE TABLE `payment_channel_config` (
  `id` bigint(20) NOT NULL COMMENT '主健ID',
  `funds_type` int(2) DEFAULT NULL COMMENT '资金类型(1入金2出金)',
  `exchange_rate_id` bigint(20) DEFAULT NULL COMMENT '平台汇率ID',
  `channel_no_value` varchar(255) DEFAULT NULL COMMENT '支付通号编号值，用于和渠道接口交互参数',
  `channel_reveal_name` varchar(255) DEFAULT NULL,
  `channel_no` varchar(128) NOT NULL COMMENT '支付通道编号',
  `channel_type` varchar(255) DEFAULT NULL,
  `channel_name` varchar(128) DEFAULT NULL COMMENT '渠道名称',
  `collection_type` int(2) NOT NULL COMMENT '收款类型（1表示充提币模式，2表示订单模式）',
  `payment_type` int(2) DEFAULT '1',
  `symbol` varchar(100) NOT NULL DEFAULT '' COMMENT '出入金币种',
  `base_currency` varchar(64) NOT NULL COMMENT '基准货币',
  `channel_sort` smallint(2) DEFAULT '0' COMMENT '渠道排序',
  `user_single_least_fee` decimal(20,6) DEFAULT NULL COMMENT '客户单笔最低手续费',
  `user_single_fixed_fee` decimal(20,6) DEFAULT NULL COMMENT '客户单笔固定费用',
  `user_trade_percentage_fee` decimal(20,6) DEFAULT NULL COMMENT '客户交易百分比手续费',
  `user_exchange_difference_percentage` decimal(20,2) DEFAULT NULL COMMENT '汇差百分比',
  `channel_single_fixed_fee` decimal(20,6) DEFAULT NULL COMMENT '渠道单笔固定手续费',
  `channel_trade_percentage_fee` decimal(20,6) DEFAULT NULL COMMENT '渠道交易百分比手续费',
  `channel_single_least_fee` decimal(20,6) DEFAULT NULL COMMENT '渠道交易单笔最低手续费',
  `channel_settlement_currency` varchar(20) DEFAULT 'USDT' COMMENT '渠道结算货币(基准）',
  `channel_exchange_rate` decimal(20,4) DEFAULT NULL COMMENT '渠道汇率',
  `single_amount_min` decimal(24,8) DEFAULT NULL COMMENT '单笔入金限制起始金额 ',
  `single_amount_max` decimal(24,8) DEFAULT NULL COMMENT '单笔入金限制最大金额 ',
  `status` int(2) NOT NULL DEFAULT '0' COMMENT '开关状态，1打开，0关闭',
  `notice` varchar(500) DEFAULT NULL COMMENT '出入金须知',
  `explanation` varchar(500) DEFAULT NULL COMMENT '出入金说明',
  `channel_menchant_no` varchar(255) DEFAULT NULL COMMENT '商户号',
  `channel_api_key` varchar(255) DEFAULT NULL COMMENT '商户秘钥',
  `channel_api_url` varchar(255) DEFAULT NULL COMMENT '渠道网关URL',
  `channel_icon` varchar(500) DEFAULT NULL COMMENT '渠道图标',
  `remark` varchar(1024) DEFAULT NULL COMMENT '备注',
  `create_time` timestamp NULL DEFAULT NULL COMMENT '创建时间',
  `update_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `is_deleted` int(1) NOT NULL DEFAULT '0' COMMENT '是否删除',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='出入金渠道管理配置表';



CREATE TABLE `payment_channel_language` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主健ID',
  `channel_id` bigint(20) DEFAULT NULL COMMENT '渠道ID',
  `explanation` varchar(1024) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin DEFAULT NULL COMMENT '出入金说明',
  `notice` varchar(1024) DEFAULT NULL COMMENT '出入金须知',
  `language` varchar(20) DEFAULT '0.0000' COMMENT '兑换比例',
  `default_flag` int(2) DEFAULT '0' COMMENT '1是默认语言，0不是',
  `remark` varchar(1024) DEFAULT NULL COMMENT '备注',
  `create_time` timestamp NULL DEFAULT NULL COMMENT '创建时间',
  `update_time` timestamp NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `is_deleted` int(1) DEFAULT '0' COMMENT '是否删除',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=1902241800511721475 DEFAULT CHARSET=utf8mb4 COMMENT='汇率日志表';


CREATE TABLE `payment_deposit_fill_order` (
  `id` bigint(20) NOT NULL COMMENT '主健ID',
  `fill_order_no` varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin DEFAULT NULL COMMENT '补单订单号',
  `user_order_no` varchar(128) DEFAULT NULL COMMENT '用户订单号（来自入金表的订单号）',
  `channel_order_no` varchar(128) DEFAULT NULL COMMENT '渠道订单号（回调的订单号）',
  `symbol` varchar(255) DEFAULT NULL,
  `base_currency` varchar(255) DEFAULT NULL,
  `account` varchar(128) DEFAULT NULL COMMENT '客户账户号（8位）',
  `voucher_picture` text COMMENT '凭证图片多张用逗号隔开',
  `trade_account_id` bigint(20) DEFAULT NULL COMMENT '交易账户ID',
  `channel_name` varchar(255) DEFAULT NULL,
  `channel_type` varchar(20) DEFAULT NULL COMMENT '支付渠道类型Cpay Apay',
  `channel_reveal_name` varchar(200) DEFAULT NULL,
  `base_order_amount` decimal(24,8) DEFAULT NULL,
  `exchange_rate` decimal(24,8) DEFAULT NULL,
  `order_amount` decimal(24,8) unsigned zerofill DEFAULT NULL COMMENT '订单金额',
  `base_receipt_amount` decimal(24,8) DEFAULT NULL COMMENT '补单后金额',
  `actual_amount` decimal(24,8) DEFAULT NULL COMMENT '实际转入金额',
  `status` int(2) DEFAULT '1' COMMENT '补单状态（1待回调 2已到账）',
  `remark` varchar(1024) DEFAULT NULL COMMENT '备注',
  `trading_account` varchar(100) DEFAULT NULL COMMENT '入金交易账号',
  `create_time` timestamp NULL DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '创建时间',
  `receipt_time` timestamp NULL DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP,
  `update_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `is_deleted` int(1) NOT NULL DEFAULT '0' COMMENT '是否删除',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='入金补单表';



CREATE TABLE `payment_deposit_order` (
  `id` bigint(20) NOT NULL COMMENT '主健ID',
  `order_no` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin DEFAULT NULL COMMENT '订单编号',
  `channel_order_no` varchar(128) DEFAULT NULL COMMENT '渠头订单编号',
  `user_id` bigint(20) DEFAULT NULL COMMENT '用户ID',
  `account` varchar(128) DEFAULT NULL COMMENT '客户账户',
  `trade_account_id` bigint(20) DEFAULT NULL COMMENT '交易账户ID',
  `group_code` varchar(128) DEFAULT NULL COMMENT '账户组code',
  `group_name` varchar(255) DEFAULT NULL COMMENT '交易账户组名称',
  `channel_reveal_name` varchar(200) DEFAULT NULL COMMENT '通道名称',
  `symbol` varchar(255) DEFAULT NULL COMMENT '交易品种',
  `user_name` varchar(255) DEFAULT NULL,
  `bank_name` varchar(255) DEFAULT NULL,
  `base_currency` varchar(255) DEFAULT NULL COMMENT '基准货币单位',
  `address` varchar(255) DEFAULT NULL COMMENT '充值地址',
  `channel_no` varchar(255) DEFAULT NULL COMMENT '支付通道编号',
  `channel_name` varchar(255) DEFAULT NULL COMMENT '渠道名称',
  `channel_no_value` varchar(255) DEFAULT NULL COMMENT '支付通道字典值',
  `qr_code` text COMMENT '充值二维码地址',
  `handling_fee` decimal(20,8) DEFAULT '0.00000000' COMMENT '手续费法币',
  `base_handling_fee` decimal(20,8) DEFAULT '0.00000000' COMMENT '手续费（基准货币）',
  `channel_id` bigint(20) DEFAULT NULL COMMENT '渠道ID',
  `payment_type` int(2) DEFAULT '1',
  `channel_type` varchar(20) DEFAULT '' COMMENT '支付渠道类型（Apay,Cpay)',
  `base_order_amount` decimal(20,8) DEFAULT '0.00000000' COMMENT '出金金额，基谁货币单位',
  `channel_handling_fee` decimal(20,8) DEFAULT '0.00000000',
  `order_amount` decimal(24,8) DEFAULT '0.00000000' COMMENT '订单金额（出金法币）',
  `exchange_difference_percentage` decimal(20,8) DEFAULT '0.00000000' COMMENT '汇差收取百分比',
  `exchange_difference_fee` decimal(24,8) DEFAULT '0.00000000' COMMENT '汇差收费费用',
  `base_receipt_amount` decimal(24,8) DEFAULT NULL,
  `receipt_amount` decimal(24,8) DEFAULT '0.00000000' COMMENT '到账金额',
  `exchange_rate` decimal(20,8) DEFAULT '0.00000000' COMMENT '平台汇率',
  `channel_account_amount` decimal(24,8) DEFAULT '0.00000000' COMMENT ' 渠道入账金额',
  `channel_settlement_currency` varchar(255) DEFAULT NULL COMMENT '渠道结算货币基准',
  `user_single_least_fee` decimal(20,6) DEFAULT NULL,
  `user_single_fixed_fee` decimal(20,6) DEFAULT NULL,
  `user_trade_percentage_fee` decimal(20,6) DEFAULT NULL,
  `channel_single_fixed_fee` decimal(20,6) DEFAULT NULL,
  `channel_trade_percentage_fee` decimal(20,6) DEFAULT NULL,
  `channel_single_least_fee` decimal(20,6) DEFAULT NULL,
  `certificate_url` varchar(500) DEFAULT NULL,
  `certificate_status` int(2) DEFAULT '0',
  `channel_exchange_rate` decimal(20,8) DEFAULT '0.00000000' COMMENT '渠道结算汇率',
  `txid` varchar(255) DEFAULT NULL COMMENT '交易哈希',
  `balance` decimal(24,8) DEFAULT NULL COMMENT '入金后余额',
  `address_status` int(11) DEFAULT NULL COMMENT '地址状态1失效，0正常',
  `release_status` int(2) DEFAULT '1' COMMENT '1占用，2释放',
  `status` int(2) DEFAULT '1' COMMENT '订单状态（1待支付 2支付成功3支付失败）',
  `remark` varchar(1024) DEFAULT NULL COMMENT '备注',
  `receipt_time` timestamp NULL DEFAULT NULL COMMENT '到账时间',
  `create_time` timestamp NULL DEFAULT NULL COMMENT '创建时间',
  `update_time` timestamp NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `is_deleted` int(1) DEFAULT '0' COMMENT '是否删除',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='入金订单表';


CREATE TABLE `payment_exchange_rate` (
  `id` bigint(20) NOT NULL COMMENT '主健ID',
  `currency_name` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL COMMENT '货币名称',
  `currency_code` varchar(128) NOT NULL COMMENT '货币编号',
  `base_currency` varchar(128) NOT NULL COMMENT '基准货币',
  `exchange_ratio` decimal(24,8) unsigned NOT NULL DEFAULT '0.00000000' COMMENT '兑换比例',
  `currency_symbol` varchar(100) NOT NULL COMMENT '货币符号',
  `remark` varchar(1024) DEFAULT NULL COMMENT '备注',
  `create_time` timestamp NULL DEFAULT NULL COMMENT '创建时间',
  `update_time` timestamp NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `is_deleted` int(1) NOT NULL DEFAULT '0' COMMENT '是否删除',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='汇率管理表';


CREATE TABLE `payment_exchange_rate_log` (
  `id` bigint(20) NOT NULL COMMENT '主健ID',
  `exchange_rate_id` bigint(20) DEFAULT NULL COMMENT '汇率表主键ID',
  `currency_name` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin DEFAULT NULL COMMENT '货币名称',
  `currency_code` varchar(128) DEFAULT NULL COMMENT '货币简称',
  `base_currency` varchar(128) DEFAULT NULL COMMENT '基准货币',
  `exchange_ratio` decimal(20,4) unsigned DEFAULT '0.0000' COMMENT '兑换比例',
  `currency_symbol` varchar(100) DEFAULT NULL COMMENT '货币符号',
  `modifier` varchar(255) DEFAULT NULL,
  `remark` varchar(1024) DEFAULT NULL COMMENT '备注',
  `create_time` timestamp NULL DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` timestamp NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `is_deleted` int(1) DEFAULT '0' COMMENT '是否删除',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='汇率日志表';


CREATE TABLE `payment_receive_resource` (
  `id` bigint(20) NOT NULL COMMENT '主健ID',
  `channel_id` bigint(255) DEFAULT NULL,
  `channel_no` varchar(20) DEFAULT NULL COMMENT '支付通道编号（类型）',
  `channel_no_value` varchar(255) DEFAULT NULL COMMENT '支付通道编号值（类型值）',
  `symbol` varchar(50) DEFAULT NULL COMMENT '币种',
  `weight` int(2) DEFAULT NULL COMMENT '渠头订单编号',
  `account` varchar(128) DEFAULT NULL COMMENT '客户账户',
  `name` varchar(20) DEFAULT NULL COMMENT '交易账户ID',
  `bank_name` varchar(128) DEFAULT NULL COMMENT '账户组code',
  `payment_code` varchar(255) DEFAULT NULL,
  `total_limit_amount` decimal(24,8) DEFAULT '0.00000000',
  `day_limit_amount` decimal(24,8) DEFAULT '0.00000000' COMMENT '总限额',
  `status` int(2) DEFAULT '0' COMMENT '0空闲，1占用，2禁用，3自动停用',
  `remark` varchar(1024) DEFAULT NULL COMMENT '备注',
  `create_time` timestamp NULL DEFAULT NULL,
  `update_time` timestamp NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `is_deleted` int(1) DEFAULT '0' COMMENT '是否删除',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='入金订单表';



CREATE TABLE `payment_recharge_address` (
  `id` bigint(20) NOT NULL COMMENT '主健ID',
  `wallet_id` varchar(255) DEFAULT NULL,
  `trade_account_id` bigint DEFAULT NULL,
  `symbol` varchar(255) DEFAULT NULL COMMENT '币种标识',
  `channel_no` varchar(255) DEFAULT NULL COMMENT '支付通道编号（用于区分是哪个链的钱包地址)',
  `user_id` bigint(20) DEFAULT NULL COMMENT '用户ID',
  `qr_code` varchar(1024) DEFAULT NULL COMMENT '二维码base64',
  `address` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin DEFAULT NULL COMMENT '钱包充值地址',
  `status` int(2) DEFAULT '1' COMMENT '1表示生效，0表示失效',
  `create_time` timestamp NULL DEFAULT NULL COMMENT '创建时间',
  `update_time` timestamp NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `is_deleted` int(1) DEFAULT '0' COMMENT '是否删除',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户充值地址表';



CREATE TABLE `payment_withdrawal_address` (
  `id` bigint(20) NOT NULL COMMENT '主健ID',
  `user_id` bigint(20) DEFAULT NULL COMMENT '账户ID',
  `channel_id` bigint(20) DEFAULT NULL COMMENT '渠道ID',
  `address` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin DEFAULT NULL COMMENT '钱包充值地址',
  `channel_name` varchar(100) DEFAULT NULL COMMENT '渠道显示名称',
  `symbol` varchar(50) DEFAULT NULL COMMENT '币种标识',
  `remark` varchar(255) DEFAULT NULL COMMENT '备注',
  `create_time` timestamp NULL DEFAULT NULL COMMENT '创建时间',
  `update_time` timestamp NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `is_deleted` int(1) DEFAULT '0' COMMENT '是否删除',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户出金地址管理表';



CREATE TABLE `payment_withdrawal_bank` (
  `id` bigint(20) NOT NULL COMMENT '主健ID',
  `user_name` varchar(255) DEFAULT NULL COMMENT '姓名',
  `bank_card` varchar(255) DEFAULT NULL COMMENT '订单编号',
  `bank_name` varchar(255) DEFAULT NULL COMMENT '渠头订单编号',
  `user_id` bigint(128) DEFAULT NULL,
  `remark` varchar(1024) DEFAULT NULL COMMENT '备注',
  `create_time` timestamp NULL DEFAULT NULL COMMENT '创建时间',
  `update_time` timestamp NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `is_deleted` int(1) DEFAULT '0' COMMENT '是否删除',
  PRIMARY KEY (`id`),
  UNIQUE KEY `idex` (`bank_card`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='入金订单表';



CREATE TABLE `payment_withdrawal_order` (
  `id` bigint(20) NOT NULL COMMENT '主健ID',
  `funds_status` tinyint NOT NULL DEFAULT 1 COMMENT '0扣款待核对，1扣款已确认',
  `order_no` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin DEFAULT NULL COMMENT '订单编号',
  `channel_order_no` varchar(128) DEFAULT NULL COMMENT '渠道订单编号',
  `user_id` bigint(20) DEFAULT NULL COMMENT '用户ID',
  `trade_account_id` bigint(20) DEFAULT NULL COMMENT '交易账户ID',
  `user_name` varchar(255) DEFAULT NULL,
  `bank_name` varchar(255) DEFAULT NULL,
  `payment_type` int(2) DEFAULT '1',
  `account` varchar(128) DEFAULT NULL COMMENT '客户账户',
  `channel_reveal_name` varchar(100) DEFAULT NULL COMMENT '通道名称',
  `channel_no_value` varchar(255) DEFAULT NULL,
  `channel_no` varchar(255) DEFAULT NULL,
  `group_code` varchar(128) DEFAULT NULL COMMENT '账户组code',
  `group_name` varchar(128) DEFAULT NULL COMMENT '账号组名称',
  `symbol` varchar(255) DEFAULT NULL COMMENT '交易品种',
  `base_currency` varchar(255) DEFAULT NULL COMMENT '基准货币单位',
  `channel_type` varchar(20) DEFAULT '' COMMENT '支付渠道类型（Apay,Cpay)',
  `channel_name` varchar(255) DEFAULT NULL,
  `channel_id` bigint(20) DEFAULT NULL COMMENT '渠道ID',
  `handling_fee` decimal(24,8) DEFAULT '0.00000000' COMMENT '手续费法币',
  `base_handling_fee` decimal(24,8) DEFAULT '0.00000000' COMMENT '平台手续费基准货币',
  `base_order_amount` decimal(24,8) DEFAULT '0.00000000' COMMENT '订单金额基准货币',
  `order_amount` decimal(24,8) DEFAULT '0.00000000' COMMENT '订单金额法币',
  `base_receipt_amount` decimal(24,8) DEFAULT '0.00000000' COMMENT '实际到账金额，基准货币',
  `receipt_amount` decimal(24,8) DEFAULT '0.00000000' COMMENT '到账金额法币',
  `channel_handling_fee` decimal(24,8) DEFAULT NULL,
  `exchange_difference_percentage` decimal(20,8) DEFAULT '0.00000000' COMMENT '汇率收取百分比',
  `exchange_difference_fee` decimal(20,8) DEFAULT '0.00000000' COMMENT '汇差收费基准货币',
  `channel_exchange_rate` decimal(20,8) DEFAULT '0.00000000' COMMENT '渠道汇率',
  `exchange_rate` decimal(20,8) DEFAULT NULL COMMENT '兑换汇率',
  `txid` varchar(255) DEFAULT NULL COMMENT '交易哈希',
  `address` varchar(200) DEFAULT NULL COMMENT '转账地址',
  `balance` decimal(24,8) DEFAULT NULL COMMENT '出金后余额',
  `approver` varchar(200) DEFAULT NULL COMMENT '审批人',
  `approver_time` timestamp NULL DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '审批时间',
  `status` int(2) DEFAULT '0' COMMENT '订单状态（0待审核，1审核通过 2拒绝 3已到账 4失败）',
  `remark` varchar(1024) DEFAULT NULL COMMENT '备注',
  `receipt_time` timestamp NULL DEFAULT NULL COMMENT '到账时间',
  `create_time` timestamp NULL DEFAULT NULL COMMENT '创建时间',
  `update_time` timestamp NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `is_deleted` int(1) DEFAULT '0' COMMENT '是否删除',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='出金订单管理表';


-- Apply before deploying trade-core and trade-payment. No credentials, rates, or money are changed.
CREATE TABLE IF NOT EXISTS trade_payment_posting (
  order_no varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL,
  operation_type varchar(16) NOT NULL,
  account_id bigint NOT NULL,
  amount decimal(24,8) NOT NULL,
  completed tinyint NOT NULL DEFAULT 0,
  create_time timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (order_no, operation_type)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='支付资金操作幂等凭据，与余额变更同事务';

CREATE TABLE IF NOT EXISTS payment_deposit_receipt (
  receipt_key char(64) CHARACTER SET ascii COLLATE ascii_bin NOT NULL,
  order_no varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL,
  create_time timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (receipt_key)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='链上入金交易与业务订单绑定';

