package org.trade.agent.count;

import lombok.Data;

@Data
public class AgentClosureRelation {
	private Long ancestor;    // 上级代理商ID
	private Long descendant;  // 后代ID（包含自身）
	private Long depth;
}
