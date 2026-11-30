package org.springblade.core.plugin.mqtt.handler;

import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springblade.core.plugin.mqtt.annotation.MqttUniqueConsumptionLock;
import org.springblade.core.plugin.mqtt.constant.MqttConstant;
import org.springblade.core.plugin.mqtt.service.IMqttConsumerCustomService;
import org.springblade.core.plugin.mqtt.service.IMqttConsumerService;
import org.springblade.core.plugin.mqtt.vo.TopicPackageData;
import org.springblade.core.tool.utils.Func;
import org.springframework.integration.mqtt.support.MqttHeaders;
import org.springframework.messaging.Message;
import org.springframework.messaging.MessageHandler;
import org.springframework.messaging.MessageHeaders;
import org.springframework.messaging.MessagingException;

import java.util.UUID;

/**
 * 主题业务消息处理
 */
@Slf4j
public class MqttConsumerMessageHandler implements MessageHandler {

	/**
	 * 服务类策略
	 */
	private MqttConsumerServiceFactory serviceFactory;

	/**
	 * 消费锁
	 */
	private MqttUCLockHandle lockHandle;

	/**
	 * 构造函数
	 *
	 * @param serviceFactory
	 * @param lockHandle
	 */
	public MqttConsumerMessageHandler(MqttConsumerServiceFactory serviceFactory, MqttUCLockHandle lockHandle) {
		this.serviceFactory = serviceFactory;
		this.lockHandle = lockHandle;
	}

	/**
	 * 消息消费
	 *
	 * @param message
	 * @throws MessagingException
	 */
	@Override
	public void handleMessage(Message<?> message) throws MessagingException {
		MessageHeaders headers = message.getHeaders();
		// 获取主题
		String topic = headers.get(MqttHeaders.RECEIVED_TOPIC).toString();
		String payload = message.getPayload().toString();
		log.debug("MQTT receive id={} topic={} receivedAt={} chars={}", headers.getId(), topic, headers.getTimestamp(), payload.length());

		boolean flag;
		// 根据主题中是否包含指定分隔符，判断是否为自定义主题
		if (topic.contains(MqttConstant.TOPIC_SEPARATOR)) {
			flag = standardTopicMessage(headers.getId(), topic, payload);
		} else {
			flag = customTopicMessage(headers.getId(), topic, payload);
		}
		log.debug("MQTT插件，消息监听，Headers[id:{}, topic:{}]，处理完成，结果[{}]", headers.getId(), topic, flag);
	}

	/**
	 * 标准主题消息
	 *
	 * @param uuid
	 * @param topic
	 * @param payload
	 * @throws MessagingException
	 */
	public boolean standardTopicMessage(UUID uuid, String topic, String payload) throws MessagingException {
		// 解析消息格式
		TopicPackageData topicPackageData = JSONObject.parseObject(payload, TopicPackageData.class);
		if (Func.isEmpty(topicPackageData) || Func.isEmpty(topicPackageData.getHeader())) {
			log.warn("MQTT插件，消息监听，Headers[id:{}, topic:{}]，消息非JSON格式或缺少必要字段", uuid, topic);
			throw new MessagingException("消息非JSON格式或缺少必要字段");
		}

		// 获取服务类
		IMqttConsumerService service = serviceFactory.getStrategy(topicPackageData.getHeader(), topic);
		if (service == null) {
			log.error("MQTT插件，消息监听，Headers[id:{}, topic:{}]，未知消息，抛弃", uuid, topic);
			return false;
		}

		// 判断处理方法上是否具有消费锁注解，有但是竟锁失败不执行处理；
		MqttUniqueConsumptionLock lock = lockHandle.getMethodLockAnnotation(service.getClass(), "handle");
		if (lock != null && !lockHandle.tryLock(topicPackageData.getHeader(), lock)) {
			log.debug("MQTT插件，消息监听，Headers[id:{}, topic:{}]，竟锁失败，抛弃", uuid, topic);
			return false;
		}

		return service.handle(uuid, topic, topicPackageData.getHeader(), topicPackageData.getBody());
	}

	/**
	 * 自定义主题消息
	 *
	 * @param uuid
	 * @param topic
	 * @param content
	 */
	public boolean customTopicMessage(UUID uuid, String topic, String content) throws MessagingException {
		// 获取服务类
		IMqttConsumerCustomService service = serviceFactory.getCustomStrategy(topic);
		if (service == null) {
			log.warn("MQTT插件，消息监听，Headers[id:{}, topic:{}]，未知消息，抛弃", uuid, topic);
			return false;
		}

		// 判断处理方法上是否具有消费锁注解，有但是竟锁失败不执行处理；
		MqttUniqueConsumptionLock lock = lockHandle.getMethodLockAnnotation(service.getClass(), "handle");
		if (lock != null && !lockHandle.tryLock(content, lock)) {
			log.debug("MQTT插件，消息监听，Headers[id:{}, topic:{}]，竟锁失败，抛弃", uuid, topic);
			return false;
		}

		return service.handle(uuid, topic, content);
	}

}
