package org.springblade.core.plugin.mqtt.service;


import org.springblade.core.plugin.mqtt.vo.TopicHeader;

import java.util.UUID;

/**
 * @Description 业务处理服务策略接口类
 * @Author zhaoxz
 * @Data 2021/12/26
 */
public interface IMqttConsumerService {
	/**
	 * 业务处理
	 *
	 * @param uuid        mqtt消息头ID
	 * @param topic       MQ主题名称
	 * @param topicHeader MQ消息头
	 * @param topicBody   MQ消息体
	 * @return
	 */
	boolean handle(UUID uuid, String topic, TopicHeader topicHeader, Object topicBody);

}
