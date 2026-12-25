package org.trade.agent.service.strategy;

import org.springframework.stereotype.Component;
import org.trade.agent.context.BaseRecord;
import org.trade.agent.entity.RebateConfigEntity;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * 盈亏百分比计算策略
 */
@Component
public class ProfitLossPercentageStrategy implements RebateStrategy {

	private static final BigDecimal HUNDRED = BigDecimal.valueOf(100);
	private static final int PRECISION_SCALE = 6;

	/**
	 * 仅在客户净亏损（realizedProfitLoss < 0）时按绝对值计提返佣；盈利或持平不返佣
	 */
	@Override
	public BigDecimal calculate(RebateConfigEntity currentConfig, RebateConfigEntity subConfig, BaseRecord record) {
		BigDecimal currentRate = currentConfig != null && currentConfig.getRebateValue() != null
			? currentConfig.getRebateValue()
			: BigDecimal.ZERO;
		BigDecimal subRate = subConfig != null && subConfig.getRebateValue() != null
			? subConfig.getRebateValue()
			: BigDecimal.ZERO;
		BigDecimal pnl = record != null && record.getRealizedProfitLoss() != null
			? record.getRealizedProfitLoss()
			: BigDecimal.ZERO;
		BigDecimal diffRate = currentRate.subtract(subRate);
		if (diffRate.compareTo(BigDecimal.ZERO) <= 0 || pnl.compareTo(BigDecimal.ZERO) >= 0) {
			return BigDecimal.ZERO;
		}
		return pnl.abs().multiply(diffRate).divide(HUNDRED, PRECISION_SCALE, RoundingMode.DOWN);
	}
}
