package org.springblade.plugin.message.sender;

import lombok.extern.slf4j.Slf4j;
import org.springblade.core.plugin.mqtt.service.impl.MqttProducerService;
import org.springblade.core.plugin.mqtt.util.MqttUtil;
import org.springblade.core.plugin.mqtt.vo.TopicHeader;
import org.springblade.core.plugin.mqtt.vo.TopicPackageData;
import org.springblade.core.secure.utils.AuthUtil;
import org.springblade.core.tool.utils.BeanUtil;
import org.springblade.core.tool.utils.Func;
import org.springblade.core.tool.utils.SpringUtil;
import org.springblade.plugin.message.entity.MqMessage;
import org.springblade.plugin.message.params.ServeMessageParams;
import org.springblade.plugin.message.vo.MqMessageVO;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Slf4j
@Component("websocketMqttSender")
@ConditionalOnProperty(
		name = "message.type.name",
		havingValue = "websocketMqttSender"
)
public class WebsocketMqttSender implements IMqSender{

	/**
	 * 站内通知
	 */
	private String MSG_TYPE = "notice";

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
	 * 发送普通消息
	 *
	 * @param receiveUserId 接收人id
	 * @param mqMessageVO   mq消息实体
	 */
	@Override
	public void sendSingleMsg(Long receiveUserId, MqMessageVO mqMessageVO) {
		log.info("websocket plugin message. receiveUserId:{}, content:{}", receiveUserId, mqMessageVO);
		// 构建消息头
		TopicHeader topicHeader = new TopicHeader(Func.toStr(mqMessageVO.getMessageLogId()),
			AuthUtil.getTenantId() != null && !AuthUtil.getTenantId().trim().equals("") ? AuthUtil.getTenantId() : "000000",
			Func.toStr(AuthUtil.getUserId() > 0 ? AuthUtil.getUserId() : null, "system"),
			MSG_TYPE);
		// 构建消息体，写入指定人接收
		Map<String, Object> topicBody = new HashMap<>();
		topicBody.put("isAll", "1"); // 0时，公共频道接收
		topicBody.put("userId", receiveUserId);
		topicBody.putAll(BeanUtil.toMap(mqMessageVO));

		getMqttProducerService().sendToMqtt(AuthUtil.getTenantId(), MqttUtil.getRealTopic("message_topic_notice", ""), new TopicPackageData(topicHeader, topicBody));
	}

	/**
	 * 发送群消息  支持多选部门
	 *
	 * @param receiveGroupId 接收群id
	 * @param userSet        所有接收人
	 * @param mqMessageVO    mq消息实体
	 */
	@Override
	public void sendGroupMsg(List<Long> receiveGroupId, Set<Long> userSet, MqMessageVO mqMessageVO) {
		log.info("websocket plugin message. receiveGroupId:{}, userSet:{}, content:{}", receiveGroupId, userSet, mqMessageVO);
		// 构建消息头
		TopicHeader topicHeader = new TopicHeader(Func.toStr(mqMessageVO.getMessageLogId()),
			AuthUtil.getTenantId() != null && !AuthUtil.getTenantId().trim().equals("") ? AuthUtil.getTenantId() : "000000",
			Func.toStr(AuthUtil.getUserId() > 0 ? AuthUtil.getUserId() : null, "system"),
			MSG_TYPE);
		// 构建消息体，写入指定人接收
		Map<String, Object> topicBody = new HashMap<>();
		topicBody.put("isAll", "1"); // 0时，公共频道接收
		topicBody.put("userId", Func.join(userSet));
		topicBody.putAll(BeanUtil.toMap(mqMessageVO));

		getMqttProducerService().sendToMqtt(AuthUtil.getTenantId(), MqttUtil.getRealTopic("message_topic_notice", ""), new TopicPackageData(topicHeader, topicBody));
	}

	/**
	 * 发送服务端可靠消息
	 *
	 * @param msgParam
	 */
	@Override
	public Boolean sendServeMsg(ServeMessageParams msgParam) {
		return false;
	}

	/**
	 * 重新投递消息
	 *
	 * @param mqMessage mq消息实体
	 * @return 是否成功
	 */
	@Override
	public Boolean resendServeMsg(MqMessage mqMessage) {
		return false;
	}
}
