package org.trade.websocket.dto;

import lombok.Data;

/**
 * 定向 websocket 频道订阅消息
 */
@Data
public class DirectedBody {
	/**
	 * 主题名称
	 */
	private String topic;
	/**
	 * 业务信息
	 */
	private Object data;
}
