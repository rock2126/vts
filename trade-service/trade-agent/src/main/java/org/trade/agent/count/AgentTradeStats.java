package org.trade.agent.count;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class AgentTradeStats {
	private Long userId;
	private BigDecimal totalRealizedProfitLoss;
	private BigDecimal totalHandlingFees;
	/**
	 * 交易量
	 */
	private BigDecimal totalTradeVolume;
}
