package org.springblade.core.plugin.mqtt.service;


import org.springblade.core.plugin.mqtt.vo.TopicPackageData;

/**
 * @Description MQTT消息发送 服务类
 * @Author zhaoxz
 * @Date 2021/12/26
 */
public interface IMqttProducerService {

	/**
	 * 指定topic进行消息发送
	 *
	 * @param topic   真实主题
	 * @param message 消息内容
	 */
	boolean sendToMqtt(String currentTenantId, String topic, TopicPackageData message);

	/**
	 * 指定topic进行消息发送
	 *
	 * @param topic   主题
	 * @param content 内容
	 * @return
	 */
	boolean sendToMqtt(String topic, String content);

	/**
	 * 指定topic进行消息发送
	 *
	 * @param topic   真实主题
	 * @param qos
	 * @param message
	 */
	boolean sendToMqtt(String currentTenantId, String topic, int qos, TopicPackageData message);

	/**
	 * 指定topic进行消息发送
	 *
	 * @param topic   真实主题
	 * @param qos
	 * @param content
	 */
	boolean sendToMqtt(String topic, int qos, String content);

}
