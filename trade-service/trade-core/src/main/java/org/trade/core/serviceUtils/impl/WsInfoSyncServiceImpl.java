package org.trade.core.serviceUtils.impl;

import com.alibaba.fastjson2.JSON;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springblade.common.constant.RabbitMqConstant;
import org.springblade.core.plugin.mqtt.service.impl.MqttProducerService;
import org.springblade.core.plugin.mqtt.util.MqttUtil;
import org.springblade.core.plugin.mqtt.vo.TopicHeader;
import org.springblade.core.plugin.mqtt.vo.TopicPackageData;
import org.springblade.core.secure.utils.AuthUtil;
import org.springblade.core.tool.utils.SpringUtil;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;
import org.trade.core.serviceUtils.IWsInfoSyncService;
import org.trade.core.vo.ws.WsInfoSyncVO;

/**
 * Websocket 信息同步 服务类
 * 同时通过 RabbitMQ 和 MQTT 两条通道推送，确保 trade-websocket 无论监听哪条通道都能收到
 */
@Slf4j
@Service
@AllArgsConstructor
public class WsInfoSyncServiceImpl implements IWsInfoSyncService {

	private final RabbitTemplate rabbitTemplate;

	/** 懒加载 MQTT Producer（可选依赖，启动时不一定存在） */
	private MqttProducerService getMqttProducerService() {
		try {
			return SpringUtil.getBean(MqttProducerService.class);
		} catch (Exception e) {
			return null;
		}
	}

	/**
	 * 发送同步消息：RabbitMQ（主） + MQTT（辅）
	 * @param wsInfoSync
	 */
	@Override
	public void sendSyncMQTT(WsInfoSyncVO wsInfoSync) {
		// 1. RabbitMQ（持久化，可靠）
		try {
			rabbitTemplate.convertAndSend(
				RabbitMqConstant.WS_SYNC_EXCHANGE,
				RabbitMqConstant.WS_TRADE_SYNC_QUEUE,
				JSON.toJSONString(wsInfoSync)
			);
		} catch (Exception e) {
			log.error("RabbitMQ发送WS同步消息失败 accountId={}, type={}, error={}",
				wsInfoSync.getAccountId(), wsInfoSync.getType(), e.getMessage());
		}

		// 2. MQTT（兼容原有监听，低延迟广播）
		try {
			MqttProducerService mqttProducerService = getMqttProducerService();
			if (mqttProducerService != null) {
				TopicHeader topicHeader = new TopicHeader();
				topicHeader.setFlowId(String.valueOf(System.currentTimeMillis()));
				topicHeader.setMsgId("trade");
				topicHeader.setTenantId("000000");
				topicHeader.setUserId(AuthUtil.getUserId() != null ? String.valueOf(AuthUtil.getUserId()) : null);
				String receiveTopic = MqttUtil.getRealTopic("message_topic_trade", "");
				mqttProducerService.sendToMqtt("000000", receiveTopic, new TopicPackageData(topicHeader, wsInfoSync));
			}
		} catch (Exception e) {
			log.warn("MQTT发送WS同步消息失败（非致命） accountId={}, error={}",
				wsInfoSync.getAccountId(), e.getMessage());
		}
	}
}
