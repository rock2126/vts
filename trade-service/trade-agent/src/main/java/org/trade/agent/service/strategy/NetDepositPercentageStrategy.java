package org.trade.agent.service.strategy;

import org.springframework.stereotype.Component;
import org.trade.agent.context.BaseRecord;
import org.trade.agent.entity.RebateConfigEntity;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * 净入金百分比计算策略
 */
@Component
public class NetDepositPercentageStrategy implements RebateStrategy {

	private static final BigDecimal HUNDRED = BigDecimal.valueOf(100);
	private static final int PRECISION_SCALE = 6;

	/**
	 * 净入金 = 入金 - 出金，净入金 <= 0 时不返佣
	 */
	@Override
	public BigDecimal calculate(RebateConfigEntity currentConfig, RebateConfigEntity subConfig, BaseRecord record) {
		BigDecimal currentRate = currentConfig != null && currentConfig.getRebateValue() != null
			? currentConfig.getRebateValue()
			: BigDecimal.ZERO;
		BigDecimal subRate = subConfig != null && subConfig.getRebateValue() != null
			? subConfig.getRebateValue()
			: BigDecimal.ZERO;
		BigDecimal netDeposit = record != null && record.getNetDeposit() != null
			? record.getNetDeposit()
			: BigDecimal.ZERO;
		BigDecimal diffRate = currentRate.subtract(subRate);
		if (diffRate.compareTo(BigDecimal.ZERO) <= 0 || netDeposit.compareTo(BigDecimal.ZERO) <= 0) {
			return BigDecimal.ZERO;
		}
		return netDeposit.multiply(diffRate).divide(HUNDRED, PRECISION_SCALE, RoundingMode.DOWN);
	}
}
