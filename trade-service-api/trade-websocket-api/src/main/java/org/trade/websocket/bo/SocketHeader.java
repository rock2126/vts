package org.trade.websocket.bo;

import lombok.Data;

/**
 * websocket 消息头
 */
@Data
public class SocketHeader {
	/**
	 * 流水号
	 */
	protected String flowId;
	/**
	 * 消息类型
	 */
	protected String msgId;
	/**
	 * 租户ID
	 */
	protected String tenantId;
	/**
	 * 用户ID
	 */
	protected String userId;

	public SocketHeader() {
	}

	public SocketHeader(String flowId, String msgId, String tenantId, String userId) {
		this.flowId = flowId;
		this.msgId = msgId;
		this.tenantId = tenantId;
		this.userId = userId;
	}
}
