package org.trade.agent.service.strategy;

import org.trade.agent.context.BaseRecord;
import org.trade.agent.entity.RebateConfigEntity;

import java.math.BigDecimal;

/**
 * 净入金计算策略
 */
public class NetDepositPercentageStrategy implements RebateStrategy {
	/**
	 * 净入金=入金-出金，如果出现负数，不返佣
	 * @param currentConfig
	 * @param subConfig
	 * @param record
	 * @return
	 */
	@Override
	public BigDecimal calculate(RebateConfigEntity currentConfig, RebateConfigEntity subConfig, BaseRecord record) {
		BigDecimal currentRate = currentConfig != null ? currentConfig.getRebateValue() : BigDecimal.ZERO;
		BigDecimal subRate = subConfig != null ? subConfig.getRebateValue() : BigDecimal.ZERO;
		BigDecimal netDeposit = record != null ? record.getNetDeposit() : BigDecimal.ZERO;
		return currentRate.subtract(subRate).multiply(netDeposit);
	}
}
