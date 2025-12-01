package org.springblade.core.plugin.mqtt.vo;

import lombok.Data;

/**
 * MQTT 主题消息头
 */
@Data
public class TopicHeader {

	/**
	 * 全局流水号，全局唯一
	 */
	private String flowId;

	/**
	 * 租户ID
	 */
	private String tenantId;

	/**
	 * 发送者ID
	 */
	private String userId;


	/**
	 * 消息ID（分类/编号）
	 */
	private String msgId;

	public TopicHeader() {
	}

	public TopicHeader(String flowId, String tenantId, String userId, String msgId) {
		this.flowId = flowId;
		this.tenantId = tenantId;
		this.userId = userId;
		this.msgId = msgId;
	}
}
