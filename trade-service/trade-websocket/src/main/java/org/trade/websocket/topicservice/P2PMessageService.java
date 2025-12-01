package org.trade.websocket.topicservice;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springblade.core.plugin.mqtt.service.IMqttConsumerService;
import org.springblade.core.plugin.mqtt.vo.TopicHeader;
import org.trade.websocket.bo.SocketData;
import org.trade.websocket.constant.AppConst;
import org.trade.websocket.constant.TopicServiceConst;
import org.trade.websocket.dto.P2PBody;
import org.trade.websocket.server.annotation.Monitor;
import org.trade.websocket.server.utils.SocketUtil;
import org.trade.websocket.server.utils.TopicUtil;
import org.springframework.stereotype.Service;

import java.util.UUID;

/**
 * p2p消息（数据方向：mqtt > websocket > 用户）
 * 用户订阅Websocket主题：
 *      无需订阅，连接服务器即可。在连接鉴权时，已经获取了用户 ID，根据MQTT消息中携带的接收用户即可推送。
 * 监听MQTT主题：
 *      在Websocket用户连接成功时，添加MQTT P2P主题监听，得到消息后 根据body中携带的toUserId获取相关用户session；
 */
@Slf4j
@Service(TopicServiceConst.TOPIC_P2P)
@AllArgsConstructor
public class P2PMessageService implements IMqttConsumerService {

	/**
	 * 业务处理
	 * 接收MQ消息下发至socket客户端，数据方向：MQ》socket服务》客户端
	 *
	 * @param uuid        mqtt消息头ID
	 * @param topic       主题名称
	 * @param topicHeader 消息头
	 * @param topicBody   消息体
	 * @return
	 */
	@Monitor
	@Override
	public boolean handle(UUID uuid, String topic, TopicHeader topicHeader, Object topicBody) {
		// 转换消息体对象
		P2PBody body = JSONObject.parseObject(JSON.toJSONString(topicBody), P2PBody.class);
		// 转换 topic 消息内容值 Socket 对象
		SocketData socketData = new SocketData(TopicUtil.escapeSocketHeader(AppConst.MESSAGE_ID_P2P, topicHeader), body);
		// 发送 socket 指定用户消息
		return SocketUtil.sendMessageToUser(topicHeader.getTenantId(), body.getToUserId(), socketData);
	}

}
