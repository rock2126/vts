package org.trade.websocket.topicservice;

import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springblade.core.plugin.mqtt.service.IMqttConsumerService;
import org.springblade.core.plugin.mqtt.vo.TopicHeader;
import org.springblade.core.tool.utils.Func;
import org.trade.websocket.bo.SocketData;
import org.trade.websocket.constant.TopicServiceConst;
import org.trade.websocket.server.session.Session;
import org.trade.websocket.server.session.SessionManager;
import org.trade.websocket.server.session.SubscribeManager;
import org.trade.websocket.server.utils.SocketUtil;
import org.trade.websocket.server.utils.TopicUtil;
import org.springframework.stereotype.Service;

import java.util.Iterator;
import java.util.List;
import java.util.UUID;

/**
 * 大屏数据（数据方向：mqtt > websocket > 用户）
 * 仅做大屏数据透传，相关数据的内容请自行根据需要在发送时进行定义。
 */
@Slf4j
@Service(TopicServiceConst.TOPIC_BIG_SCREEN)
@AllArgsConstructor
public class BigScreenService implements IMqttConsumerService {

	private final SubscribeManager subscribeManager = SubscribeManager.getInstance();
	private final SessionManager sessionManager = SessionManager.getInstance();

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
	@Override
	public boolean handle(UUID uuid, String topic, TopicHeader topicHeader, Object topicBody) {
		// 转换 topic 消息内容值 Socket 对象
		SocketData socketData = new SocketData(TopicUtil.escapeSocketHeader(topicHeader.getMsgId(), topicHeader), topicBody);
		// 发送 socket 指定用户消息
		String websocketTopic = String.format("/%s/big-screen", topicHeader.getTenantId());
		List<String> list = subscribeManager.findAllSessionIdByTopic(websocketTopic);
		if (Func.isNotEmpty(list)) {
			Iterator<String> iterator = list.iterator();
			while (iterator.hasNext()) {
				String sessionId = iterator.next();
				Session session = sessionManager.findBySessionId(sessionId);
				// 根据检索条件过滤内容
				SocketUtil.sendMessage(session.getChannel(), socketData);
			}
		}
		return true;
	}
}
