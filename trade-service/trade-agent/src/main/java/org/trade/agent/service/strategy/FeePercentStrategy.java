package org.trade.agent.service.strategy;

import org.springframework.stereotype.Component;
import org.trade.agent.context.BaseRecord;
import org.trade.agent.entity.RebateConfigEntity;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * 手续费百分比计算策略
 */
@Component
public class FeePercentStrategy implements RebateStrategy {

	private static final BigDecimal HUNDRED = BigDecimal.valueOf(100);
	private static final int PRECISION_SCALE = 6;

	@Override
	public BigDecimal calculate(RebateConfigEntity currentConfig, RebateConfigEntity subConfig, BaseRecord record) {
		BigDecimal handlingFee = record != null && record.getHandlingFees() != null
			? record.getHandlingFees().abs()
			: BigDecimal.ZERO;
		BigDecimal currentRate = currentConfig != null && currentConfig.getRebateValue() != null
			? currentConfig.getRebateValue()
			: BigDecimal.ZERO;
		BigDecimal subRate = subConfig != null && subConfig.getRebateValue() != null
			? subConfig.getRebateValue()
			: BigDecimal.ZERO;
		BigDecimal rate = currentRate.subtract(subRate);
		if (rate.compareTo(BigDecimal.ZERO) <= 0 || handlingFee.compareTo(BigDecimal.ZERO) <= 0) {
			return BigDecimal.ZERO;
		}
		return handlingFee.multiply(rate).divide(HUNDRED, PRECISION_SCALE, RoundingMode.DOWN);
	}
}
