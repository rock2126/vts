package org.springblade.core.plugin.mqtt.util;

import lombok.extern.slf4j.Slf4j;
import org.springblade.core.plugin.mqtt.config.MqttConfiguration;
import org.springblade.core.plugin.mqtt.constant.MqttConstant;
import org.springblade.core.plugin.mqtt.props.MqttProperties;
import org.springblade.core.tool.utils.Func;
import org.springblade.core.tool.utils.SpringUtil;
import org.springframework.integration.mqtt.inbound.MqttPahoMessageDrivenChannelAdapter;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/**
 * mqtt工具类
 */
@Slf4j
public class MqttUtil {


	/**
	 * mqtt属性
	 */
	private static MqttProperties properties;

	/**
	 * mqtt配置类
	 */
	private static MqttConfiguration mqttConfiguration;

	public static MqttProperties getProperties() {
		if (Func.isEmpty(properties)) {
			properties = SpringUtil.getBean(MqttProperties.class);
		}
		return properties;
	}

	private static MqttConfiguration getMqttConfig() {
		if (Func.isEmpty(mqttConfiguration)) {
			mqttConfiguration = SpringUtil.getBean(MqttConfiguration.class);
		}
		return mqttConfiguration;
	}

	/**
	 * 插件是否启用
	 *
	 * @return
	 */
	public static boolean enabledPlugin() {
		return Func.toBoolean(SpringUtil.getContext().getEnvironment().getProperty(MqttProperties.PROPERTIES_PREFIX + ".enabled"), Boolean.FALSE);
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
		if (!MqttUtil.enabledPlugin()) {
			log.warn("MQTT插件，操作失败，原因：插件未启用");
			return false;
		}
		String clientId = getMqttConfig().getClientId();
		log.info("MQTT插件，主题订阅，消费者[{}]，订阅主题:{}", clientId, topics);
		if (Func.isEmpty(topics)) {
			return false;
		}

		MqttPahoMessageDrivenChannelAdapter adapter = getMqttConfig().getAdapter();

		// 获取当前的 主题， 排除已添加主题
		List<String> topicList = null;
		String[] currentTopics = adapter.getTopic();
		if (Func.isNotEmpty(currentTopics)) {
			List<String> currentTopicList = Arrays.stream(currentTopics).collect(Collectors.toList());
			// 对比差集，求出最新变化量（未订阅部分）
			topicList = topics.stream().filter(item -> !currentTopicList.contains(item)).collect(Collectors.toList());
		} else {
			topicList = topics.stream().collect(Collectors.toList());
		}

		if (Func.isEmpty(topicList)) {
			log.debug("MQTT插件，主题订阅，操作成功，消费者[{}]，主题已订阅，无需再次订阅", clientId);
			return true;
		}


		for (String topic : topicList) {
			adapter.addTopic(topic, getProperties().getQos());
		}
		log.info("MQTT插件，主题订阅，操作成功，消费者[{}]，实际订阅主题:{}", clientId, topicList);
		return true;
	}

	/**
	 * 移除主题
	 *
	 * @param topic 真实主题，通过 getRealTopic 方法获取
	 * @return ture删除成功，false失败
	 */
	public static boolean removeListenTopic(String topic) {
		return removeListenTopic(Arrays.asList(topic));
	}

	/**
	 * 移除主题
	 *
	 * @param topics 真实主题，通过 getRealTopic 方法获取
	 * @return ture删除成功，false失败
	 */
	public static boolean removeListenTopic(List<String> topics) {
		if (!MqttUtil.enabledPlugin()) {
			log.warn("MQTT插件，操作失败，原因：插件未启用");
			return false;
		}
		String clientId = getMqttConfig().getClientId();
		log.info("MQTT插件，取消订阅，消费者[{}]，取消主题:{}", clientId, topics);
		if (Func.isEmpty(topics)) {
			return false;
		}

		MqttPahoMessageDrivenChannelAdapter adapter = getMqttConfig().getAdapter();

		String[] currentTopics = adapter.getTopic();
		if (Func.isEmpty(currentTopics)) {
			log.warn("MQTT插件，取消订阅，操作成功，消费者[{}]，当前未监听任何主题。", clientId);
			return true;
		} else {
			List<String> currentTopicList = Arrays.stream(currentTopics).collect(Collectors.toList());
			// 对比交集，求出交叉部分（被订阅部分）
			List<String> topicList = topics.stream().filter(item -> currentTopicList.contains(item)).collect(Collectors.toList());
			if (Func.isNotEmpty(topicList)) {
				for (String topic: topicList) {
					adapter.removeTopic(topic);
				}
				log.info("MQTT插件，取消订阅，操作成功，消费者[{}]，移除主题[{}]", clientId, topics);
			}
			log.warn("MQTT插件，取消订阅，操作成功，消费者[{}]，未订阅主题[{}]", clientId, topics);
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
		if (!MqttUtil.enabledPlugin()) {
			log.warn("MQTT插件，操作失败，原因：插件未启用");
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
		// 未设置前缀、主题未空、不包括当前分隔符
		if (!MqttUtil.enabledPlugin()) {
			log.warn("MQTT插件，操作失败，原因：插件未启用");
			return receiveTopic;
		}

		// 判断是否符合默认规则
		if (receiveTopic.contains(MqttConstant.TOPIC_SEPARATOR)) {
			return receiveTopic.split(MqttConstant.TOPIC_SEPARATOR)[1];
		}
		return null;
	}

	/**
	 * 获取业务主题
	 *
	 * @param receiveTopic
	 * @return
	 */
	public static String getBusinessTopic(String receiveTopic) {
		if (!MqttUtil.enabledPlugin()) {
			log.warn("MQTT插件，操作失败，原因：插件未启用");
			return receiveTopic;
		}
		// 未设置前缀、主题未空、不包括当前分隔符
		if (Func.isEmpty(getProperties().getEnvPrefix()) || Func.isEmpty(receiveTopic) || !receiveTopic.contains(MqttConstant.TOPIC_SEPARATOR)) {
			return receiveTopic;
		}
		return receiveTopic.split(MqttConstant.TOPIC_SEPARATOR)[2];
	}

}
