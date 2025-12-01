package org.trade.agent.service.strategy;

import org.trade.agent.context.BaseRecord;
import org.trade.agent.entity.RebateConfigEntity;

import java.math.BigDecimal;

/**
 * 盈亏百分比计算策略
 */
public class ProfitLossPercentageStrategy implements RebateStrategy {
	/**
	 * 用户需要亏钱才返佣
	 * @param currentConfig
	 * @param subConfig
	 * @param record
	 * @return
	 */
	@Override
	public BigDecimal calculate(RebateConfigEntity currentConfig, RebateConfigEntity subConfig, BaseRecord record) {
		BigDecimal currentRate = currentConfig.getRebateValue();
		BigDecimal subRate = subConfig != null ? subConfig.getRebateValue() : BigDecimal.ZERO;
		return currentRate.subtract(subRate).multiply(record.getRealizedProfitLoss());
	}
}
