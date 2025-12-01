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
	 * 发送同步MQTT消息
	 * @param wsInfoSync
	 */
	@Override
	public void sendSyncMQTT(WsInfoSyncVO wsInfoSync) {
		// header :消息请求头
		TopicHeader topicHeader = new TopicHeader();
		topicHeader.setFlowId(String.valueOf(System.currentTimeMillis()));
		topicHeader.setMsgId("trade");
		topicHeader.setTenantId("000000");
		topicHeader.setUserId(AuthUtil.getUserId() != null ? String.valueOf(System.currentTimeMillis()) : null);

		String receiveTopic = MqttUtil.getRealTopic("message_topic_trade", "");
		getMqttProducerService().sendToMqtt("000000", receiveTopic, new TopicPackageData(topicHeader, wsInfoSync));
	}
}
