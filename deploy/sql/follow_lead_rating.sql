-- 带单人评级统计表
-- 由定时任务每日计算，存储带单人的关键指标和分期收益率
CREATE TABLE IF NOT EXISTS `follow_lead_rating` (
  `id`               BIGINT        NOT NULL COMMENT '主键',
  `lead_id`          BIGINT        NOT NULL COMMENT '带单人ID',
  `trade_account_id` BIGINT        NOT NULL COMMENT '交易账户ID',
  `rating_date`      DATE          NOT NULL COMMENT '统计日期',
  -- 总收益率
  `total_return`     DECIMAL(20,4) DEFAULT NULL COMMENT '总收益率(%)',
  -- 分期收益率
  `return_week`      DECIMAL(20,4) DEFAULT NULL COMMENT '近一周收益率(%)',
  `return_month`     DECIMAL(20,4) DEFAULT NULL COMMENT '近一月收益率(%)',
  `return_quarter`   DECIMAL(20,4) DEFAULT NULL COMMENT '近一季度收益率(%)',
  `return_half_year` DECIMAL(20,4) DEFAULT NULL COMMENT '近半年收益率(%)',
  `return_year`      DECIMAL(20,4) DEFAULT NULL COMMENT '近一年收益率(%)',
  -- 关键指标
  `max_drawdown`     DECIMAL(20,4) DEFAULT NULL COMMENT '最大回撤(%)',
  `sharpe_ratio`     DECIMAL(20,4) DEFAULT NULL COMMENT '夏普比率',
  `recovery_factor`  DECIMAL(20,4) DEFAULT NULL COMMENT '恢复系数',
  `volatility`       DECIMAL(20,4) DEFAULT NULL COMMENT '收益波动率(%，年化)',
  `win_rate`         DECIMAL(20,4) DEFAULT NULL COMMENT '胜率(%)',
  `create_time`      DATETIME      DEFAULT NULL COMMENT '创建时间',
  `update_time`      DATETIME      DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_lead_rating_date` (`lead_id`, `rating_date`),
  KEY `idx_trade_account_id` (`trade_account_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='带单人评级统计表';
