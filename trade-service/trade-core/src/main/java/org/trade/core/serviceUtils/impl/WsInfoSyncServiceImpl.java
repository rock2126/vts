package org.trade.core.serviceUtils.impl;

import lombok.extern.slf4j.Slf4j;
import org.springblade.core.plugin.mqtt.service.impl.MqttProducerService;
import org.springblade.core.plugin.mqtt.util.MqttUtil;
import org.springblade.core.plugin.mqtt.vo.TopicHeader;
import org.springblade.core.plugin.mqtt.vo.TopicPackageData;
import org.springblade.core.secure.utils.AuthUtil;
import org.springblade.core.tool.utils.SpringUtil;
import org.springframework.stereotype.Service;
import org.trade.core.serviceUtils.IWsInfoSyncService;
import org.trade.core.vo.ws.WsInfoSyncVO;

/**
 * Websocket 信息同步 服务类
 */
@Slf4j
@Service
public class WsInfoSyncServiceImpl implements IWsInfoSyncService {

	private MqttProducerService mqttProducerService;

	private MqttProducerService getMqttProducerService() {
		if (mqttProducerService == null) {
			mqttProducerService = SpringUtil.getBean(MqttProducerService.class);
		}
		return mqttProducerService;
	}

	@Override
	public void sendSyncMQTT(WsInfoSyncVO wsInfoSync) {
		TopicHeader topicHeader = new TopicHeader();
		topicHeader.setFlowId(String.valueOf(System.currentTimeMillis()));
		topicHeader.setMsgId("trade");
		topicHeader.setTenantId("000000");
		topicHeader.setUserId(AuthUtil.getUserId() != null ? String.valueOf(AuthUtil.getUserId()) : null);
		String receiveTopic = MqttUtil.getRealTopic("message_topic_trade", "");
		getMqttProducerService().sendToMqtt("000000", receiveTopic, new TopicPackageData(topicHeader, wsInfoSync));
	}
}
