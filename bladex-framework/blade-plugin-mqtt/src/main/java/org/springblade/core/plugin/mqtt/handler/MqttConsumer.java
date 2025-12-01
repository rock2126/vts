package org.springblade.core.plugin.mqtt.handler;

import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springblade.core.plugin.mqtt.props.MqttProperties;
import org.springblade.core.tool.utils.Func;
import org.springblade.core.plugin.mqtt.constant.MqttConstant;
import org.springblade.core.plugin.mqtt.util.MqttUtil;
import org.springblade.core.plugin.mqtt.vo.TopicPackageData;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.integration.annotation.ServiceActivator;
import org.springframework.integration.mqtt.support.MqttHeaders;
import org.springframework.messaging.Message;
import org.springframework.messaging.MessageHandler;
import org.springframework.messaging.MessageHeaders;
import org.springframework.messaging.MessagingException;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

/**
 * 主题业务消息处理
 */
@Slf4j
// 控制是否开启加载，只有属性值为true才加载
@ConditionalOnProperty(value = MqttProperties.PROPERTIES_PREFIX + ".enabled", havingValue = "true")
@Component
public class MqttConsumer implements MessageHandler {

	@Resource
	private MqttConsumerServiceFactory factoryForStrategy;

	@ServiceActivator(inputChannel = MqttConstant.INPUT_CHANNEL)
	@Override
	public void handleMessage(Message<?> message) throws MessagingException {
		MessageHeaders headers = message.getHeaders();
		// 获取主题
		String topic = headers.get(MqttHeaders.RECEIVED_TOPIC).toString();
		String payload = message.getPayload().toString();

		TopicPackageData topicPackageData = null;
		try {
			topicPackageData = JSONObject.parseObject(payload, TopicPackageData.class);
		} catch (Exception e) {
		}
		if (Func.isEmpty(topicPackageData) || Func.isEmpty(topicPackageData.getHeader())) {
			log.error("MQTT消息监听，Headers[id:{}, timestamp: {}, topic:{}]，消息非JSON格式或缺少必要字段，消息内容={}",
					headers.getId(), headers.getTimestamp(), topic, payload);
			throw new MessagingException("消息非JSON格式或缺少必要字段");
		}
		// 业务主题
		String serviceName = MqttUtil.getBusinessServiceName(topic);

//		log.info("MQTT消息监听，租户[{}], 全局流水号[{}], Headers[id:{}, timestamp: {}, topic:{}]，消息内容：{}",
//				topicPackageData.getHeader().getTenantId(), topicPackageData.getHeader().getFlowId(), headers.getId(), headers.getTimestamp(), topic, payload);
		// 获取服务类，并消费消息
		boolean flag = factoryForStrategy.getStrategy(topicPackageData.getHeader(), serviceName)
				.handle(headers.getId(), topic, topicPackageData.getHeader(), topicPackageData.getBody());

//		log.debug("MQTT消息监听，租户[{}], 全局流水号[{}], Headers[id:{}, timestamp: {}, topic:{}]，处理结果={}",
//				topicPackageData.getHeader().getTenantId(), topicPackageData.getHeader().getFlowId(), headers.getId(), headers.getTimestamp(), topic, flag);
	}

}
