package org.springblade.core.plugin.mqtt.service.impl;

import lombok.extern.slf4j.Slf4j;
import org.springblade.core.plugin.mqtt.service.IMqttConsumerService;
import org.springblade.core.plugin.mqtt.vo.TopicHeader;
import org.springframework.stereotype.Component;

import java.util.UUID;

import static org.springblade.core.plugin.mqtt.constant.MqttConstant.SERVICE_RECEIVE_UNKNOWN_TOPIC;

/**
 * @Description 接收到未知主题消息 服务类
 * @Author zhaoxz
 * @Data 2021/12/26
 */
@Slf4j
@Component(SERVICE_RECEIVE_UNKNOWN_TOPIC)
public class MqttConsumerUnknownService implements IMqttConsumerService {

	/**
	 * 业务处理
	 *
	 * @return
	 */
	@Override
	public boolean handle(UUID uuid, String topic, TopicHeader mqttMessageHeader, Object mqttMessageBody) {
		log.warn("[未知消息], 租户[{}], UUID[{}], 全局流水号[{}], 主题[{}] 不进行处理", mqttMessageHeader.getTenantId(), uuid, mqttMessageHeader.getFlowId(), topic);
		return true;
	}

}
