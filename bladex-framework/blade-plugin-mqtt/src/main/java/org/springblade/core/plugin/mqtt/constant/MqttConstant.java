package org.springblade.core.plugin.mqtt.constant;

/**
 * @Description 定义MQTT常量
 * @Author zhaoxz
 * @Data 2021/12/24
 */
public interface MqttConstant {
	/**
	 * 主题前缀与主题分隔符，不建议变动
	 */
	String TOPIC_SEPARATOR = "@@";

	/**
	 * 出站通道 ，生产者，发布的 bean 名称
	 */
	String OUTBOUND_CHANNEL = "mqttOutboundChannel";

	/**
	 * 入站通道，消费者，发布的 bean 名称
	 */
	String INPUT_CHANNEL = "mqttInputChannel";

	/**
	 * 未知主题消息 服务
	 */
	String SERVICE_RECEIVE_UNKNOWN_TOPIC = "receiveUnknownTopic";

	/**
	 * 默认消息接收策略
	 */
	Integer DEFAULT_QOS = 1;

}
