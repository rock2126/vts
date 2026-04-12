package org.springblade.core.plugin.mqtt.props;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * @Description MQ配置信息
 * @Author zhaoxz
 * @Data 2021/12/16
 */
@Data
@ConfigurationProperties(MqttProperties.PROPERTIES_PREFIX)
public class MqttProperties {
	public static final String PROPERTIES_PREFIX = "blade.plugin.mqtt";

	/**
	 * 是否开启 MQTT 插件
	 */
	private boolean enabled;

	/**
	 * ip地址
	 */
	private String host;

	/**
	 * 用户名
	 */
	private String user;

	/**
	 * 密码
	 */
	private String passwd;

	/**
	 * 环境前缀
	 */
	private String envPrefix;

	/**
	 * 消费者，超时时间，单位：毫秒
	 */
	private long inboundCompletionTimeout = 5000;

	/**
	 * 生产者，超时时间，单位：毫秒
	 */
	private long outboundCompletionTimeout = 3000;

	/**
	 * 生产者，默认推送主题，不支持多个
	 */
	private String outboundDefaultTopic;

	/**
	 * 消费者，默认监听主题，多个逗号分隔
	 */
	private String inboundTopic;

	/**
	 * 心跳时间，单位：秒
	 */
	private int keepAliveInterval = 60;

	/**
	 * 自动重连
	 */
	private Boolean automaticReconnect = Boolean.TRUE;

	/**
	 * 消费者断线后自动重连间隔，单位：毫秒，默认 10 秒
	 */
	private long recoveryInterval = 10000;

	/**
	 * 消息接收策略，0/1/2，
	 * 0:订阅者没收到消息不会再次发送,消息会丢失;
	 * 1:会尝试重试,一直到接收到消息,但这种情况可能导致订阅者收到多次重复消息;
	 * 2:相比多了一次去重的动作,确保订阅者收到的消息有一次
	 */
	private int qos = 1;

	/**
	 * 最大在途消息数（默认 10，行情场景需调大）
	 */
	private int maxInflight = 1000;

}

