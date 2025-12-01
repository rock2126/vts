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
	String OUTBOUND_CHANNEL = "mqttOutboundChannel2";

	/**
	 * 入站通道，消费者，发布的 bean 名称
	 */
	String INPUT_CHANNEL = "mqttInputChannel2";

	/**
	 * 唯一消费锁，缓存名称
	 */
	String CACHE_NAME_CONSUMPTION_LOCK = "blade:plugin:mqtt:unique-consumption-lock";

}
