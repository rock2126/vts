package org.springblade.core.plugin.mqtt.util;

import lombok.extern.slf4j.Slf4j;
import org.springblade.core.plugin.mqtt.config.MqttConfiguration;
import org.springblade.core.plugin.mqtt.constant.MqttConstant;
import org.springblade.core.plugin.mqtt.props.MqttProperties;
import org.springblade.core.tool.utils.Func;
import org.springblade.core.tool.utils.SpringUtil;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.integration.mqtt.inbound.MqttPahoMessageDrivenChannelAdapter;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

import static org.springblade.core.plugin.mqtt.constant.MqttConstant.DEFAULT_QOS;

/**
 * mqtt工具类
 */
@Slf4j
@Component
public class MqttUtil {

	/**
	 * mqtt属性
	 */
	private static MqttProperties properties;

	public static MqttProperties getProperties() {
		if (Func.isEmpty(properties)) {
			properties = SpringUtil.getBean(MqttProperties.class);
		}
		return properties;
	}

	/**
	 * mqtt配置类
	 */
	private static MqttConfiguration mqttConfiguration;

	private static MqttConfiguration getMqttConfig() {
		if (Func.isEmpty(mqttConfiguration)) {
			mqttConfiguration = SpringUtil.getBean(MqttConfiguration.class);
		}
		return mqttConfiguration;
	}

	/**
	 * 添加主题
	 *
	 * @param topic
	 * @return ture添加成功，false失败
	 */
	public static boolean addListenTopic(String topic) {
		return addListenTopic(Arrays.asList(topic));
	}


	/**
	 * 添加主题
	 *
	 * @param topics
	 * @return ture添加成功，false失败
	 */
	public static boolean addListenTopic(List<String> topics) {
		if (getProperties() == null || !getProperties().isEnabled()) {
			log.warn("MQTT插件模块，订阅失败，原因：插件未启用");
			return false;
		}
		String clientId = getMqttConfig().getClientId();
		MqttPahoMessageDrivenChannelAdapter adapter = getMqttConfig().getAdapter();
		log.info("MQTT插件模块，客户端[{}]，消费者，订阅主题:{}", clientId, topics);
		if (Func.isEmpty(topics)) {
			log.debug("MQTT插件模块，客户端[{}]，消费者，订阅主题为空！", clientId);
			return false;
		}
		if (adapter == null) {
			log.error("MQTT插件模块，客户端[{}]，消费者，未绑定或未初始化，无法添加订阅！", clientId);
			return false;
		}

		List<String> topicList = null;
		// 获取当前的 主题， 排除已添加主题
		String[] currentTopics = adapter.getTopic();
		if (Func.isNotEmpty(currentTopics)) {
			List<String> currentTopicList = Arrays.stream(currentTopics).collect(Collectors.toList());
			// 对比差集，求出最新变化量
			topicList = topics.stream().filter(item -> !currentTopicList.contains(item)).collect(Collectors.toList());
		} else {
			topicList = topics.stream().collect(Collectors.toList());
		}

		if (Func.isEmpty(topicList)) {
			log.debug("MQTT插件模块，客户端[{}]，消费者，主题已订阅，无需再次订阅！", clientId);
			return true;
		}

		log.debug("MQTT插件模块，客户端[{}]，消费者，订阅差异化主题:{}", clientId, topicList);
		for (String topic : topicList) {
			adapter.addTopic(topic, Func.toInt(getProperties().getQos(), DEFAULT_QOS));
		}
		return true;
	}

	/**
	 * 移除主题
	 *
	 * @param topic 真实主题，通过 getRealTopic 方法获取
	 * @return ture删除成功，false失败
	 */
	public static boolean removeListenTopic(String topic) {
		if (getProperties() == null || !getProperties().isEnabled()) {
			log.warn("MQTT插件模块，订阅失败，原因：插件未启用");
			return false;
		}
		String clientId = getMqttConfig().getClientId();
		MqttPahoMessageDrivenChannelAdapter adapter = getMqttConfig().getAdapter();
		log.info("MQTT插件模块，客户端[{}]，消费者，取消订阅主题:{}", clientId, topic);
		if (Func.isEmpty(topic)) {
			log.debug("MQTT插件模块，客户端[{}]，消费者，取消订阅主题为空", clientId);
			return false;
		}
		if (adapter == null) {
			log.error("MQTT插件模块，客户端[{}]，消费者，未进行注册！", clientId);
			return false;
		}

		String[] currentTopics = adapter.getTopic();
		if (Func.isNotEmpty(currentTopics)) {
			// 对比差集，求出最新变化量
			boolean isExist = Arrays.stream(currentTopics).anyMatch(item -> item.equals(topic));
			if (isExist) {
				adapter.removeTopic(topic);
				log.debug("MQTT插件模块，客户端[{}]，消费者，主题[{}]移除完成", clientId, topic);
			} else {
				log.debug("MQTT插件模块，客户端[{}]，消费者，主题[{}]当前未监听或已移除", clientId, topic);
			}
		} else {
			log.debug("MQTT插件模块，客户端[{}]，消费者，当前未监听任何主题。", clientId);
		}
		return true;
	}

	/**
	 * 获取真实发送的前缀
	 *
	 * @param topic 业务主题前缀，方式
	 * @return
	 */
	public static String getRealTopic(String serviceName, String topic) {
		if (getProperties() == null || !getProperties().isEnabled()) {
			log.warn("MQTT插件模块，真实主题名称获取失败，原因：插件未启用");
			return null;
		}
		if (Func.isEmpty(getProperties().getEnvPrefix()) || Func.isEmpty(serviceName)) {
			return topic;
		}
		// 前缀 分隔符  服务名 分隔符 具体主题
		if (Func.isNotEmpty(topic)) {
			return String.format("%s%s%s%s%s", getProperties().getEnvPrefix(), MqttConstant.TOPIC_SEPARATOR, serviceName, MqttConstant.TOPIC_SEPARATOR, topic);
		}
		return String.format("%s%s%s", getProperties().getEnvPrefix(), MqttConstant.TOPIC_SEPARATOR, serviceName);
	}

	/**
	 * 业务服务类名称
	 *
	 * @param receiveTopic 接收消息的主题名称
	 * @return
	 */
	public static String getBusinessServiceName(String receiveTopic) {
		if (getProperties() == null || !getProperties().isEnabled()) {
			log.warn("MQTT插件模块，业务服务类获取失败，原因：插件未启用");
			return null;
		}
		// 未设置前缀、主题未空、不包括当前分隔符
		if (Func.isEmpty(getProperties().getEnvPrefix()) || Func.isEmpty(receiveTopic) || !receiveTopic.contains(MqttConstant.TOPIC_SEPARATOR)) {
			return receiveTopic;
		}
		return receiveTopic.split(MqttConstant.TOPIC_SEPARATOR)[1];
	}

	/**
	 * 获取业务主题
	 * @param receiveTopic
	 * @return
	 */
	public static String getBusinessTopic(String receiveTopic) {
		if (getProperties() == null || !getProperties().isEnabled()) {
			log.warn("MQTT插件模块，业务服务类获取失败，原因：插件未启用");
			return null;
		}
		// 未设置前缀、主题未空、不包括当前分隔符
		if (Func.isEmpty(getProperties().getEnvPrefix()) || Func.isEmpty(receiveTopic) || !receiveTopic.contains(MqttConstant.TOPIC_SEPARATOR)) {
			return receiveTopic;
		}
		return receiveTopic.split(MqttConstant.TOPIC_SEPARATOR)[2];
	}

}
