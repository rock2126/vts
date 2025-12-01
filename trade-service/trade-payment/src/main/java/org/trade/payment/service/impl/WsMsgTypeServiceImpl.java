package org.trade.payment.service.impl;

import com.alibaba.fastjson2.JSON;
import lombok.extern.slf4j.Slf4j;
import org.springblade.common.vo.WsMsgVO;
import org.springblade.core.plugin.mqtt.service.IMqttProducerService;
import org.springblade.core.plugin.mqtt.service.impl.MqttProducerService;
import org.springblade.core.plugin.mqtt.util.MqttUtil;
import org.springblade.core.plugin.mqtt.vo.TopicHeader;
import org.springblade.core.plugin.mqtt.vo.TopicPackageData;
import org.springblade.core.secure.utils.AuthUtil;
import org.springblade.core.tool.utils.SpringUtil;
import org.springframework.stereotype.Service;
import org.trade.payment.common.IWsMsgTypeService;

import javax.annotation.Resource;

/**
 * Websocket 消息类型 服务类
 */
@Slf4j
@Service
public class WsMsgTypeServiceImpl implements IWsMsgTypeService {

	@Resource
	private IMqttProducerService mqttProducerService;

	/**
	 * 发送消息类型MQTT消息
	 *
	 * @param wsMsgVO
	 */
	@Override
	public void sendMsgTypeMQTT(WsMsgVO wsMsgVO) {
		// header :消息请求头
		TopicHeader topicHeader = new TopicHeader();
		topicHeader.setFlowId(String.valueOf(System.currentTimeMillis()));
		topicHeader.setMsgId("msg");
		topicHeader.setTenantId("000000");
		topicHeader.setUserId(AuthUtil.getUserId() != null ? String.valueOf(System.currentTimeMillis()) : null);
		String receiveTopic = MqttUtil.getRealTopic("message_topic_msg", "");
		mqttProducerService.sendToMqtt("000000", receiveTopic, new TopicPackageData(topicHeader, wsMsgVO));
		log.info("websocket消息推送成功={}", JSON.toJSON(wsMsgVO));
	}
}
