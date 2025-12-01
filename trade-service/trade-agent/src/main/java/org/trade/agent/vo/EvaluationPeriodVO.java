package org.trade.agent.vo;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class EvaluationPeriodVO {
	private LocalDateTime currentStartTime;
	private LocalDateTime currentEndTime;
	private LocalDateTime nextStartTime;
	private LocalDateTime nextEndTime;
	private Long daysUntilNext;
}
