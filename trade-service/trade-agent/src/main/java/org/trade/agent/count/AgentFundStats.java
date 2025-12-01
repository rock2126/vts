package org.trade.agent.count;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class AgentFundStats {
	private Long userId;
	private BigDecimal totalDeposit;
	private BigDecimal totalWithdrawal;

	public AgentFundStats() {
		this.totalDeposit = BigDecimal.ZERO;
		this.totalWithdrawal = BigDecimal.ZERO;
	}
}
