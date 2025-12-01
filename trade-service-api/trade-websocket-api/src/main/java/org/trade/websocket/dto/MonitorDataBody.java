package org.trade.websocket.dto;

import lombok.Data;

@Data
public class MonitorDataBody {
	private boolean targetStatus;
	private String tenantId;
}
