package org.trade.agent.count;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class AgentCommissionTotal {
	private Long userId;
	private BigDecimal totalCommission;
}
