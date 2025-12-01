package org.springblade.core.plugin.mqtt.vo;

import lombok.Data;

@Data
public class TopicPackageData {
	/**
	 * 消息头
	 */
	private TopicHeader header;

	/**
	 * 消息体
	 */
	private Object body;

	public TopicPackageData() {
	}

	public TopicPackageData(TopicHeader header, Object body) {
		this.header = header;
		this.body = body;
	}
}
