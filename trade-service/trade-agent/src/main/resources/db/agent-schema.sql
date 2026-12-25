-- Idempotent MySQL 8.0 DDL for VTS trade-agent (19 agent_* tables)
-- Preserves 6-decimal monetary/commission precision (e.g. 0.0004 * 10 = 0.0040)
-- and enforces commission idempotency on (order_no, agent_id, rebate_type).
-- Enum columns store the exact MyBatis-Plus @EnumValue (INT codes / lowercase level_mode strings).

CREATE TABLE IF NOT EXISTS `agent_settings` (
  `id` BIGINT NOT NULL,
  `level_mode` VARCHAR(32) NOT NULL DEFAULT 'multiple' COMMENT 'LevelTypeEnum: single / multiple / single,multiple',
  `settlement_account` INT NOT NULL DEFAULT 1 COMMENT 'SettlementAccountEnum: 0=MT, 1=PLATFORM(平台钱包)',
  `withdraw_frequency` INT NOT NULL DEFAULT 0 COMMENT 'WithdrawFrequencyEnum: 0=DAYONE, 1=WEEKONE, 2=MONTHONE',
  `withdraw_audit_mode` INT NOT NULL DEFAULT 1 COMMENT 'WithdrawAuditModeEnum: 0=AUTOAUDIT, 1=MANUALAUDIT',
  `max_auto_audit_amount` DECIMAL(20, 6) DEFAULT 0.000000,
  `min_withdraw_amount` DECIMAL(20, 6) DEFAULT 0.000000,
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='代理商全局系统设置表';

CREATE TABLE IF NOT EXISTS `agent_users` (
  `id` BIGINT NOT NULL,
  `level_id` BIGINT DEFAULT NULL,
  `level_name` VARCHAR(64) DEFAULT NULL,
  `agent_name` VARCHAR(128) DEFAULT NULL,
  `user_type` INT NOT NULL DEFAULT 1 COMMENT '1=普通客户, 2=代理商',
  `agent_id` BIGINT DEFAULT NULL COMMENT '0=顶级代理, NULL=未绑代, >0=直属上级代理ID',
  `user_uid` VARCHAR(64) DEFAULT NULL,
  `password` VARCHAR(255) DEFAULT NULL,
  `user_name` VARCHAR(128) DEFAULT NULL,
  `first_name` VARCHAR(64) DEFAULT NULL,
  `last_name` VARCHAR(64) DEFAULT NULL,
  `email` VARCHAR(128) DEFAULT NULL,
  `phone_area_code` VARCHAR(32) DEFAULT NULL,
  `phone` VARCHAR(64) DEFAULT NULL,
  `money` DECIMAL(20, 6) NOT NULL DEFAULT 0.000000 COMMENT '可用钱包余额(USD)',
  `frozen_money` DECIMAL(20, 6) NOT NULL DEFAULT 0.000000 COMMENT '提现审核冻结余额(USD)',
  `remark` VARCHAR(512) DEFAULT NULL,
  `level_mode` VARCHAR(32) DEFAULT NULL COMMENT 'LevelTypeEnum: single / multiple / single,multiple',
  `invitation_code` VARCHAR(64) DEFAULT NULL,
  `bind_time` DATETIME DEFAULT NULL,
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `is_deleted` TINYINT NOT NULL DEFAULT 0,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_agent_users_uid` (`user_uid`),
  KEY `idx_agent_users_agent_id` (`agent_id`),
  KEY `idx_agent_users_level_id` (`level_id`),
  KEY `idx_agent_users_phone` (`phone`),
  KEY `idx_agent_users_email` (`email`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='代理商与客户档案表';

CREATE TABLE IF NOT EXISTS `agent_users_closure` (
  `id` BIGINT NOT NULL,
  `ancestor` BIGINT NOT NULL,
  `descendant` BIGINT NOT NULL,
  `depth` BIGINT NOT NULL DEFAULT 0,
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `is_deleted` TINYINT NOT NULL DEFAULT 0,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_closure_ancestor_descendant` (`ancestor`, `descendant`),
  KEY `idx_closure_descendant_depth` (`descendant`, `depth`),
  KEY `idx_closure_ancestor_depth` (`ancestor`, `depth`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='代理商层级关系闭包表';

CREATE TABLE IF NOT EXISTS `agent_level_config` (
  `id` BIGINT NOT NULL,
  `level_name` VARCHAR(64) NOT NULL,
  `trade_volume` DECIMAL(20, 6) DEFAULT 0.000000,
  `user_count` INT DEFAULT 0,
  `net_deposit` DECIMAL(20, 6) DEFAULT 0.000000,
  `net_value` DECIMAL(20, 6) DEFAULT 0.000000,
  `level_index` INT NOT NULL DEFAULT 1,
  `evaluation_period` INT NOT NULL DEFAULT 0 COMMENT 'EvaluationPeriodEnum: 0=MONTHLY, 1=SEMIANNUALLY, 2=QUARTERLY, 3=CUMULATIVE',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `is_deleted` TINYINT NOT NULL DEFAULT 0,
  PRIMARY KEY (`id`),
  KEY `idx_level_config_index` (`level_index`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='代理商等级配置表';

CREATE TABLE IF NOT EXISTS `agent_rebate_config` (
  `id` BIGINT NOT NULL,
  `level_id` BIGINT NOT NULL,
  `account_group_id` BIGINT NOT NULL DEFAULT -1,
  `account_group_name` VARCHAR(128) NOT NULL DEFAULT '*',
  `symbol` VARCHAR(128) NOT NULL DEFAULT '*',
  `rebate_type` INT NOT NULL COMMENT 'RebateTypeEnum: 0=FIXED_AMOUNT, 1=NET_DEPOSIT_PERCENTAGE, 2=FEE_PERCENTAGE, 3=PROFIT_LOSS_PERCENTAGE',
  `sort_index` INT NOT NULL DEFAULT 0,
  `statistic_period` INT NOT NULL DEFAULT 0 COMMENT 'StatisticPeriodEnum: 0=DAY, 1=WEEK, 2=MONTH, 3=QUARTER, 4=REAL_TIME',
  `rebate_value` DECIMAL(20, 6) NOT NULL DEFAULT 0.000000,
  `remark` VARCHAR(255) DEFAULT NULL,
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `is_deleted` TINYINT NOT NULL DEFAULT 0,
  PRIMARY KEY (`id`),
  KEY `idx_rebate_config_level` (`level_id`, `is_deleted`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='代理等级返佣配置表';

CREATE TABLE IF NOT EXISTS `agent_common_multi_level_config` (
  `id` BIGINT NOT NULL,
  `account_group_id` BIGINT NOT NULL DEFAULT -1,
  `account_group_name` VARCHAR(128) NOT NULL DEFAULT '*',
  `symbol` VARCHAR(128) NOT NULL DEFAULT '*',
  `sort_index` INT NOT NULL DEFAULT 0,
  `rebate_type` INT NOT NULL COMMENT 'RebateTypeEnum: 0=FIXED_AMOUNT, 1=NET_DEPOSIT_PERCENTAGE, 2=FEE_PERCENTAGE, 3=PROFIT_LOSS_PERCENTAGE',
  `statistic_period` INT NOT NULL DEFAULT 0 COMMENT 'StatisticPeriodEnum: 0=DAY, 1=WEEK, 2=MONTH, 3=QUARTER, 4=REAL_TIME',
  `rebate_value` DECIMAL(20, 6) NOT NULL DEFAULT 0.000000,
  `remark` VARCHAR(255) DEFAULT NULL,
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `is_deleted` TINYINT NOT NULL DEFAULT 0,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='公共多层级返佣模板配置表';

CREATE TABLE IF NOT EXISTS `agent_multi_level_config` (
  `id` BIGINT NOT NULL,
  `agent_id` BIGINT NOT NULL,
  `account_group_id` BIGINT NOT NULL DEFAULT -1,
  `account_group_name` VARCHAR(128) NOT NULL DEFAULT '*',
  `symbol` VARCHAR(128) NOT NULL DEFAULT '*',
  `sort_index` INT NOT NULL DEFAULT 0,
  `rebate_type` INT NOT NULL COMMENT 'RebateTypeEnum: 0=FIXED_AMOUNT, 1=NET_DEPOSIT_PERCENTAGE, 2=FEE_PERCENTAGE, 3=PROFIT_LOSS_PERCENTAGE',
  `statistic_period` INT NOT NULL DEFAULT 0 COMMENT 'StatisticPeriodEnum: 0=DAY, 1=WEEK, 2=MONTH, 3=QUARTER, 4=REAL_TIME',
  `rebate_value` DECIMAL(20, 6) NOT NULL DEFAULT 0.000000,
  `remark` VARCHAR(255) DEFAULT NULL,
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `is_deleted` TINYINT NOT NULL DEFAULT 0,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_multi_level_agent_dim` (`agent_id`, `account_group_id`, `symbol`, `rebate_type`),
  KEY `idx_multi_level_agent` (`agent_id`, `is_deleted`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='代理专属多层级返佣配置表';

CREATE TABLE IF NOT EXISTS `agent_invitation` (
  `id` BIGINT NOT NULL,
  `account_group_name` VARCHAR(128) DEFAULT NULL,
  `account_group_id` BIGINT DEFAULT NULL,
  `agent_id` BIGINT NOT NULL,
  `remark` VARCHAR(255) DEFAULT NULL,
  `invitation_code` VARCHAR(64) NOT NULL,
  `user_type` INT DEFAULT 1,
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `is_deleted` TINYINT NOT NULL DEFAULT 0,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_invitation_code` (`invitation_code`),
  KEY `idx_invitation_agent` (`agent_id`, `is_deleted`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='代理商推广邀请码表';

CREATE TABLE IF NOT EXISTS `agent_commission_records` (
  `id` BIGINT NOT NULL,
  `user_id` BIGINT NOT NULL,
  `agent_id` BIGINT NOT NULL,
  `user_name` VARCHAR(128) DEFAULT NULL,
  `user_uid` VARCHAR(64) DEFAULT NULL,
  `order_no` VARCHAR(128) NOT NULL,
  `trade_account_id` BIGINT DEFAULT NULL,
  `symbol` VARCHAR(64) DEFAULT NULL,
  `trade_direction` INT DEFAULT NULL COMMENT '1=BUY, 2=SELL',
  `trade_volume` DECIMAL(20, 6) DEFAULT 0.000000,
  `handling_fee` DECIMAL(20, 6) DEFAULT 0.000000,
  `realized_profit_loss` DECIMAL(20, 6) DEFAULT 0.000000,
  `net_deposit` DECIMAL(20, 6) DEFAULT 0.000000,
  `rebate_customer` VARCHAR(128) DEFAULT NULL,
  `rebate_commission` DECIMAL(20, 6) NOT NULL DEFAULT 0.000000,
  `rebate_type` INT NOT NULL COMMENT 'RebateTypeEnum: 0=FIXED_AMOUNT, 1=NET_DEPOSIT_PERCENTAGE, 2=FEE_PERCENTAGE, 3=PROFIT_LOSS_PERCENTAGE',
  `open_time` DATETIME DEFAULT NULL,
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `close_time` DATETIME DEFAULT NULL,
  `settlement_time` DATETIME DEFAULT NULL,
  `level_mode` VARCHAR(32) DEFAULT NULL,
  `settlement_status` INT NOT NULL DEFAULT 0 COMMENT '0=未结算, 1=已结算',
  `order_time` DATETIME DEFAULT NULL,
  `statistic_period` INT DEFAULT NULL COMMENT 'StatisticPeriodEnum: 0=DAY, 1=WEEK, 2=MONTH, 3=QUARTER, 4=REAL_TIME',
  `rebate_value` DECIMAL(20, 6) DEFAULT 0.000000,
  `account_group_name` VARCHAR(128) DEFAULT NULL,
  `is_deleted` TINYINT NOT NULL DEFAULT 0,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_commission_order_agent_type` (`order_no`, `agent_id`, `rebate_type`),
  KEY `idx_commission_agent_status` (`agent_id`, `settlement_status`),
  KEY `idx_commission_order_time` (`order_time`, `settlement_status`),
  KEY `idx_commission_close_time` (`close_time`),
  KEY `idx_commission_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='代理商返佣明细表';

CREATE TABLE IF NOT EXISTS `agent_withdrawal_record` (
  `id` BIGINT NOT NULL,
  `user_uid` VARCHAR(64) DEFAULT NULL,
  `agent_id` BIGINT NOT NULL,
  `user_name` VARCHAR(128) DEFAULT NULL,
  `trade_account_id` BIGINT DEFAULT NULL,
  `amount` DECIMAL(20, 6) NOT NULL DEFAULT 0.000000,
  `withdrawal_time` DATETIME DEFAULT NULL,
  `remaining_balance` DECIMAL(20, 6) DEFAULT 0.000000,
  `review_method` INT DEFAULT NULL,
  `status` INT NOT NULL DEFAULT 0 COMMENT '0=待处理, 1=成功, 2=拒绝',
  `transaction_type` INT NOT NULL COMMENT '1=转入, 2=提现',
  `remark` VARCHAR(1024) DEFAULT NULL,
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `is_deleted` TINYINT NOT NULL DEFAULT 0,
  PRIMARY KEY (`id`),
  KEY `idx_withdrawal_agent_time` (`agent_id`, `withdrawal_time`),
  KEY `idx_withdrawal_status_type` (`status`, `transaction_type`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='代理商钱包流水与提现记录表';

CREATE TABLE IF NOT EXISTS `agent_trade_records` (
  `id` BIGINT NOT NULL,
  `user_id` BIGINT NOT NULL,
  `trade_account_id` BIGINT DEFAULT NULL,
  `trade_group_name` VARCHAR(128) DEFAULT NULL,
  `trade_direction` INT DEFAULT NULL COMMENT '1=BUY, 2=SELL',
  `trade_volume` DECIMAL(20, 6) DEFAULT 0.000000,
  `realized_profit_loss` DECIMAL(20, 6) DEFAULT 0.000000,
  `handling_fees` DECIMAL(20, 6) DEFAULT 0.000000,
  `status` INT NOT NULL DEFAULT 0 COMMENT '0=待算佣, 1=已处理',
  `order_no` VARCHAR(128) DEFAULT NULL,
  `symbol` VARCHAR(64) DEFAULT NULL,
  `open_time` DATETIME DEFAULT NULL,
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `is_deleted` TINYINT NOT NULL DEFAULT 0,
  PRIMARY KEY (`id`),
  KEY `idx_trade_records_status` (`status`, `create_time`),
  KEY `idx_trade_records_user` (`user_id`, `create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='同步平仓交易记录表';

CREATE TABLE IF NOT EXISTS `agent_fund_records` (
  `id` BIGINT NOT NULL,
  `user_id` BIGINT NOT NULL,
  `transaction_type` INT NOT NULL COMMENT '0=入金, 1=出金',
  `trade_account_id` BIGINT DEFAULT NULL,
  `amount` DECIMAL(20, 6) NOT NULL DEFAULT 0.000000,
  `receipt_time` DATETIME DEFAULT NULL,
  `remark` VARCHAR(255) DEFAULT NULL,
  `status` INT NOT NULL DEFAULT 0,
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `is_deleted` TINYINT NOT NULL DEFAULT 0,
  PRIMARY KEY (`id`),
  KEY `idx_fund_records_user_time` (`user_id`, `create_time`),
  KEY `idx_fund_records_status` (`status`, `create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='同步客户真实出入金记录表';

CREATE TABLE IF NOT EXISTS `agent_account_group` (
  `id` BIGINT NOT NULL,
  `group_code` VARCHAR(64) DEFAULT NULL,
  `group_name` VARCHAR(128) DEFAULT NULL,
  `remark` VARCHAR(255) DEFAULT NULL,
  `is_simulate` TINYINT NOT NULL DEFAULT 0,
  `is_deleted` TINYINT NOT NULL DEFAULT 0,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='同步交易账户组表';

CREATE TABLE IF NOT EXISTS `agent_account_group_symbols` (
  `id` BIGINT NOT NULL,
  `account_group_id` BIGINT NOT NULL,
  `symbols` VARCHAR(255) DEFAULT NULL,
  `status` INT DEFAULT 1,
  `is_deleted` TINYINT NOT NULL DEFAULT 0,
  PRIMARY KEY (`id`),
  KEY `idx_ags_group_id` (`account_group_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='同步账户组交易品种关联表';

CREATE TABLE IF NOT EXISTS `agent_trade_account` (
  `id` BIGINT NOT NULL,
  `user_id` BIGINT NOT NULL,
  `account_group_id` BIGINT DEFAULT NULL,
  `name` VARCHAR(128) DEFAULT NULL,
  `money` DECIMAL(20, 6) DEFAULT 0.000000,
  `currency_unit` VARCHAR(16) DEFAULT 'USD',
  `status` VARCHAR(32) DEFAULT 'ENABLE',
  `remark` VARCHAR(255) DEFAULT NULL,
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `is_deleted` TINYINT NOT NULL DEFAULT 0,
  PRIMARY KEY (`id`),
  KEY `idx_trade_account_user` (`user_id`, `is_deleted`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='同步交易账户表';

CREATE TABLE IF NOT EXISTS `agent_trade_symbol_group` (
  `id` BIGINT NOT NULL,
  `parent_id` BIGINT DEFAULT 0,
  `group_name` VARCHAR(128) NOT NULL,
  `remark` VARCHAR(255) DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='同步交易品种分组表';

CREATE TABLE IF NOT EXISTS `agent_trade_symbols` (
  `id` BIGINT NOT NULL,
  `symbol` VARCHAR(64) NOT NULL,
  `alias` VARCHAR(128) DEFAULT NULL,
  `symbol_group_id` BIGINT DEFAULT NULL,
  `symbol_decimal` INT DEFAULT 2,
  `status` INT DEFAULT 1,
  `classify` VARCHAR(64) DEFAULT NULL,
  `img_url` VARCHAR(512) DEFAULT NULL,
  `remark` VARCHAR(255) DEFAULT NULL,
  `is_deleted` TINYINT NOT NULL DEFAULT 0,
  PRIMARY KEY (`id`),
  KEY `idx_trade_symbols_symbol` (`symbol`),
  KEY `idx_trade_symbols_group` (`symbol_group_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='同步交易品种表';

CREATE TABLE IF NOT EXISTS `agent_user_statistics` (
  `id` BIGINT NOT NULL,
  `agent_id` BIGINT NOT NULL,
  `trade_volume` INT DEFAULT 0,
  `total_deposit` DECIMAL(20, 6) DEFAULT 0.000000,
  `total_withdrawal` DECIMAL(20, 6) DEFAULT 0.000000,
  `net_deposit` DECIMAL(20, 6) DEFAULT 0.000000,
  PRIMARY KEY (`id`),
  KEY `idx_user_statistics_agent` (`agent_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='代理商用户统计表';

CREATE TABLE IF NOT EXISTS `agent_client` (
  `id` BIGINT NOT NULL,
  `client_id` VARCHAR(64) NOT NULL,
  `client_secret` VARCHAR(255) DEFAULT NULL,
  `resource_ids` VARCHAR(255) DEFAULT NULL,
  `scope` VARCHAR(255) DEFAULT NULL,
  `authorized_grant_types` VARCHAR(255) DEFAULT NULL,
  `web_server_redirect_uri` VARCHAR(255) DEFAULT NULL,
  `authorities` VARCHAR(255) DEFAULT NULL,
  `access_token_validity` INT DEFAULT NULL,
  `refresh_token_validity` INT DEFAULT NULL,
  `additional_information` VARCHAR(4096) DEFAULT NULL,
  `autoapprove` VARCHAR(255) DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='代理商客户端配置表';
