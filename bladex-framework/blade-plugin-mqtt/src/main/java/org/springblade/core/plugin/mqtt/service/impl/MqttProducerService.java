package org.springblade.core.plugin.mqtt.service.impl;

import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.springblade.core.plugin.mqtt.config.MqttConfiguration.MqttProducer;
import org.springblade.core.plugin.mqtt.service.IMqttProducerService;
import org.springblade.core.plugin.mqtt.util.MqttUtil;
import org.springblade.core.plugin.mqtt.vo.TopicPackageData;
import org.springblade.core.tool.constant.BladeConstant;
import org.springblade.core.tool.utils.Func;
import org.springblade.core.tool.utils.SpringUtil;
import org.springframework.stereotype.Service;


/**
 * MQTT消息发送 服务类
 */
@Slf4j
@Service
public class MqttProducerService implements IMqttProducerService {

	/**
	 * 消息发送者
	 * 避免不开启配置时，无法注入，直接bean获取
	 */
	private MqttProducer mqttProducer;

	public MqttProducer getMqttProducer() {
		if (Func.isEmpty(mqttProducer)) {
			mqttProducer = SpringUtil.getBean(MqttProducer.class);
		}
		return mqttProducer;
	}


	/**
	 * 指定topic进行消息发送
	 *
	 * @param topic   真实主题名称
	 * @param message 消息内容
	 */
	@Override
	public boolean sendToMqtt(String currentTenantId, String topic, TopicPackageData message) {
		if (!MqttUtil.enabledPlugin() || Func.isEmpty(topic) || !checkDataValidate(currentTenantId, topic, message)) {
			return false;
		}

		getMqttProducer().sendToMqtt(topic, MqttUtil.getProperties().getQos(), JSON.toJSONString(message));
		return true;
	}

	@Override
	public boolean sendToMqtt(String topic, String content) {
		if (!MqttUtil.enabledPlugin() || Func.isEmpty(topic)) {
			return false;
		}

		getMqttProducer().sendToMqtt(topic, MqttUtil.getProperties().getQos(), content);
		return true;
	}

	/**
	 * 指定topic进行消息发送
	 *
	 * @param topic   消息发送的主题
	 * @param qos     0:表示的是订阅者没收到消息不会再次发送,消息会丢失;
	 *                1:表示的是会尝试重试,一直到接收到消息,但这种情况可能导致订阅者收到多次重复消息;
	 *                2:相比多了一次去重的动作,确保订阅者收到的消息有一次
	 * @param message
	 */
	@Override
	public boolean sendToMqtt(String currentTenantId, String topic, int qos, TopicPackageData message) {
		if (!MqttUtil.enabledPlugin() || Func.isEmpty(topic) || !checkDataValidate(currentTenantId, topic, message)) {
			return false;
		}
		getMqttProducer().sendToMqtt(topic, qos, JSON.toJSONString(message));
		return true;
	}

	@Override
	public boolean sendToMqtt(String topic, int qos, String content) {
		if (!MqttUtil.enabledPlugin() || Func.isEmpty(topic)) {
			return false;
		}
		getMqttProducer().sendToMqtt(topic, qos, content);
		return true;
	}

	/**
	 * 检查数据有效性
	 * 校验字段完整性、租户一致性
	 *
	 * @param currentTenantId
	 * @param topic
	 * @param message
	 * @return
	 */
	private boolean checkDataValidate(String currentTenantId, String topic, TopicPackageData message) {

		if (Func.isEmpty(message) || Func.isEmpty(message.getHeader()) || Func.isAnyBlank(message.getHeader().getFlowId(), message.getHeader().getTenantId())) {
			log.error("MQTT消息发送，主题[{}]，数据[{}]，校验失败，原因：非法JSON格式或缺少必要字段！", topic, message);
			return false;
		}
		// 校验租户，避免跨租户出现问题（排除管理租户）
		if (Func.isNotEmpty(currentTenantId) && !BladeConstant.ADMIN_TENANT_ID.equalsIgnoreCase(currentTenantId) && !message.getHeader().getTenantId().equals(currentTenantId)) {
			log.error("MQTT消息发送，主题[{}]，数据[{}]，校验失败，原因：非管理租户不允许跨租户发送", topic, message);
			return false;
		}
		return true;
	}


}
