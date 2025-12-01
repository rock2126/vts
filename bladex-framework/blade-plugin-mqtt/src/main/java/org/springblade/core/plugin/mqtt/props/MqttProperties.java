package org.springblade.core.plugin.mqtt.props;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

/**
 * @Description MQ配置信息
 * @Author zhaoxz
 * @Data 2021/12/16
 */
@Data
@Configuration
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
	 * 超时时间
	 */
	private String inboundCompletionTimeout;

	private String outboundCompletionTimeout;

	/**
	 * 推送消息 连接服务器客户端ID
	 */
	private String clientId;

	/**
	 * 推送消息，默认主题，不支持多个
	 */
	private String outboundDefaultTopic;

	/**
	 * 监听消息，主题，多个逗号分隔
	 */
	private String inboundTopic;

	private String keepAliveInterval;
	/**
	 * 自动重连
	 */
	private Boolean automaticReconnect;
	/**
	 * 消息接收策略
	 */
	private String qos;

}
