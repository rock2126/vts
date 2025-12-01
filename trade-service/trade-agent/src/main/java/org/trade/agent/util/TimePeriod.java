package org.trade.agent.util;

import lombok.AllArgsConstructor;
import lombok.Data;
import org.trade.agent.enums.StatisticPeriodEnum;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
public class TimePeriod {
	private StatisticPeriodEnum periodType;
	private LocalDateTime startTime;
	private LocalDateTime endTime;
	private boolean active;
}
