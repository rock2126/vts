package org.trade.agent.service.strategy;

import org.springframework.stereotype.Component;
import org.trade.agent.context.BaseRecord;
import org.trade.agent.entity.RebateConfigEntity;

import java.math.BigDecimal;

/**
 * 固定金额计算策略
 */
@Component
public class FixedAmountStrategy implements RebateStrategy {

	@Override
	public BigDecimal calculate(RebateConfigEntity currentConfig, RebateConfigEntity subConfig, BaseRecord record) {
		BigDecimal currentValue = currentConfig != null && currentConfig.getRebateValue() != null
			? currentConfig.getRebateValue()
			: BigDecimal.ZERO;
		BigDecimal subValue = subConfig != null && subConfig.getRebateValue() != null
			? subConfig.getRebateValue()
			: BigDecimal.ZERO;
		BigDecimal tradeVolume = record != null && record.getTradeVolume() != null
			? record.getTradeVolume()
			: BigDecimal.ZERO;
		BigDecimal diff = currentValue.subtract(subValue);
		if (diff.compareTo(BigDecimal.ZERO) <= 0 || tradeVolume.compareTo(BigDecimal.ZERO) <= 0) {
			return BigDecimal.ZERO;
		}
		return diff.multiply(tradeVolume);
	}
}
