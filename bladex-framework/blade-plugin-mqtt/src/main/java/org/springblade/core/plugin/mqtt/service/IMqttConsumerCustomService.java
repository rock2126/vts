package org.springblade.core.plugin.mqtt.service;


import java.util.UUID;

/**
 * @Description 自定义主题服务类
 * @Author zhaoxz
 * @Data 2021/12/26
 */
public interface IMqttConsumerCustomService {

	/**
	 * 业务处理
	 *
	 * @param uuid    mqtt消息头ID
	 * @param topic   MQ主题名称
	 * @param content 消息
	 * @return
	 */
	boolean handle(UUID uuid, String topic, Object content);

}
