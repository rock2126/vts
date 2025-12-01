package org.trade.websocket.server.utils;

import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springblade.core.plugin.mqtt.service.IMqttProducerService;
import org.springblade.core.plugin.mqtt.util.MqttUtil;
import org.springblade.core.plugin.mqtt.vo.TopicHeader;
import org.springblade.core.plugin.mqtt.vo.TopicPackageData;
import org.springblade.core.tool.utils.Func;
import org.springblade.core.tool.utils.SpringUtil;
import org.springblade.core.tool.utils.StringUtil;
import org.trade.websocket.bo.SocketHeader;
import org.trade.websocket.constant.AppConst;
import org.trade.websocket.constant.TopicServiceConst;
import org.trade.websocket.dto.SystemEventCallbackBody;
import org.trade.websocket.enmus.SystemEventCallback;
import org.trade.websocket.server.props.SocksProperties;

/**
 * mqtt 主题消息处理工具类
 */
@Slf4j
public class TopicUtil {

	private static IMqttProducerService mqttSendService;

	/**
	 * MQTT消费者
	 * @return
	 */
	public static IMqttProducerService getMqttSendService() {
		if (mqttSendService == null) {
			mqttSendService = SpringUtil.getBean(IMqttProducerService.class);
		}
		return mqttSendService;
	}

	private static SocksProperties properties;

	/**
	 * 获取配置属性
	 * @return
	 */
	public static SocksProperties getProperties() {
		if (Func.isEmpty(properties)) {
			properties = SpringUtil.getBean(SocksProperties.class);
		}
		return properties;
	}

	/**
	 * 转校mqtt消息头至 websocket公共消息头（mqtt > websocket）
	 *
	 * @param msgId       mqtt的消息ID
	 * @param topicHeader mqtt消息头
	 * @return websocket 消息头
	 */
	public static SocketHeader escapeSocketHeader(String msgId, TopicHeader topicHeader) {
		// 设置消息头
		SocketHeader header = JSONObject.parseObject(Func.toJson(topicHeader), SocketHeader.class);
		// 消息ID
		if (Func.isNotEmpty(msgId)) {
			header.setMsgId(msgId);
		}
		return header;
	}

	/**
	 * 返回行情消息
	 */
	public static JSONObject marketSocket(String msgId, Object topicBody) {
		JSONObject socketData = new JSONObject();
		// 设置消息头
		JSONObject header = new JSONObject();
		header.put("msgId", msgId);
		socketData.put("header", header);
		// 设置消息body
		socketData.put("body", topicBody);
		return socketData;
	}

	/**
	 * 发送事件回调（需要自行定义消息结构体ID）
	 *
	 * @param tenantId  租户ID
	 * @param event     事件类型，枚举值标识
	 * @param eventData 事件数据
	 */
	public static void sendSystemEventCallback(String tenantId, SystemEventCallback event, Object eventData) {
		// 未开启回调，直接返回
		if (!getProperties().isEnableEventCallback()) {
			return;
		}

		// 组装消息头
		TopicHeader header = new TopicHeader(String.format("%s%s", System.currentTimeMillis(), Func.random(6)), tenantId, "system", AppConst.MESSAGE_ID_EVENT_CALLBACK);

		// 发布mqtt消息
		log.info("WS Server，[系统事件回调]，事件类型[{}-{}]，事件参数[{}]", event.getType(), event.getDesc(), Func.toJson(eventData));
		getMqttSendService().sendToMqtt(tenantId, MqttUtil.getRealTopic(TopicServiceConst.TOPIC_EVENT_CALLBACK, ""),
				new TopicPackageData(header, new SystemEventCallbackBody(event.getType(), eventData)));
	}

	/**
	 * 发送主题消息
	 * @param topic
	 * @param tenantId
	 * @param userId
	 * @param msgId
	 * @param flowId
	 * @param body
	 */
	public static boolean sendMessage(String topic, String tenantId, String userId, String msgId, String flowId, Object body){
		// 发送通知用户上线
		TopicHeader header = new TopicHeader();
		header.setMsgId(msgId);
		header.setTenantId(tenantId);
		header.setUserId(userId);
		if (Func.isEmpty(flowId)) {
			// 时间戳+五位随机
			header.setFlowId(String.format("%s%s", System.currentTimeMillis(), StringUtil.random(5)));
		} else {
			header.setFlowId(flowId);
		}
		return sendMessage(topic, header, body);

	}
	public static boolean sendMessage(String topic, TopicHeader header, Object body){
		return getMqttSendService().sendToMqtt(header.getTenantId(), topic, new TopicPackageData(header,  body));

	}
}
