package org.trade.websocket.dto;

import lombok.Data;

/**
 * 系统事件回调
 */
@Data
public class SystemEventCallbackBody {
	/**
	 * 事件类型
	 */
	private String eventType;

	/**
	 * 事件内容
	 */
	private Object eventData;

	public SystemEventCallbackBody() {
	}

	public SystemEventCallbackBody(String eventType, Object body) {
	}
}
