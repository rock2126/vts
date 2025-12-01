package org.trade.core.serviceUtils.impl;

import lombok.extern.slf4j.Slf4j;
import org.springblade.common.vo.WsMsgVO;
import org.springblade.core.plugin.mqtt.service.impl.MqttProducerService;
import org.springblade.core.plugin.mqtt.util.MqttUtil;
import org.springblade.core.plugin.mqtt.vo.TopicHeader;
import org.springblade.core.plugin.mqtt.vo.TopicPackageData;
import org.springblade.core.secure.utils.AuthUtil;
import org.springblade.core.tool.utils.SpringUtil;
import org.springframework.stereotype.Service;
import org.trade.core.serviceUtils.IWsMsgService;

/**
 * Websocket 消息 服务类
 */
@Slf4j
@Service
public class WsMsgServiceImpl implements IWsMsgService {

	/**
	 * mqtt消息发送
	 */
	private MqttProducerService MqttProducerService;
	private MqttProducerService getMqttProducerService() {
		if (MqttProducerService == null) {
			MqttProducerService = SpringUtil.getBean(MqttProducerService.class);
		}
		return MqttProducerService;
	}

	/**
	 * 发送消息MQTT消息
	 * @param wsMsgVO
	 */
	@Override
	public void sendMsgMQTT(WsMsgVO wsMsgVO) {
		// header :消息请求头
		TopicHeader topicHeader = new TopicHeader();
		topicHeader.setFlowId(String.valueOf(System.currentTimeMillis()));
		topicHeader.setMsgId("msg");
		topicHeader.setTenantId("000000");
		topicHeader.setUserId(AuthUtil.getUserId() != null ? String.valueOf(System.currentTimeMillis()) : null);

		String receiveTopic = MqttUtil.getRealTopic("message_topic_msg", "");
		getMqttProducerService().sendToMqtt("000000", receiveTopic, new TopicPackageData(topicHeader, wsMsgVO));
	}
}
