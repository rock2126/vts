package org.trade.websocket.dto;

import lombok.Data;

/**
 * 频道订阅  消息体
 */
@Data
public class SubscribeBody {

	/**
	 * 频道信息，支持多个逗号分隔
	 */
	private String topic;

	/**
	 * 是否取消订阅
	 */
	private boolean cancel;
}
