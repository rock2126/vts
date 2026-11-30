package org.trade.websocket.topicservice;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springblade.core.plugin.mqtt.service.IMqttConsumerService;
import org.springblade.core.plugin.mqtt.vo.TopicHeader;
import org.springblade.core.tool.utils.Func;
import org.springblade.core.tool.jackson.JsonUtil;
import org.springframework.stereotype.Service;
import org.trade.websocket.bo.SocketData;
import org.trade.websocket.constant.TopicServiceConst;
import org.trade.websocket.server.session.Session;
import org.trade.websocket.server.session.SessionManager;
import org.trade.websocket.server.session.SubscribeManager;
import org.trade.websocket.server.utils.SocketUtil;
import org.trade.websocket.server.utils.TopicUtil;

import java.util.Iterator;
import java.util.List;
import java.util.UUID;

/**
 * 交易数据（数据方向：mqtt > websocket > 用户）
 * 仅做大屏数据透传，相关数据的内容请自行根据需要在发送时进行定义。
 */
@Slf4j
@Service(TopicServiceConst.TOPIC_TRADE)
@AllArgsConstructor
public class TradeService implements IMqttConsumerService {

	private static final SubscribeManager subscribeManager = SubscribeManager.getInstance();
	private static final SessionManager sessionManager = SessionManager.getInstance();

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
		log.debug("WS Server，交易数据[Order]，租户[{}]，MQ消息头ID[{}]，全局流水号[{}]，消息开始处理...", topicHeader.getTenantId(), uuid, topicHeader.getFlowId());
		JSONObject topicJson = JSON.parseObject(topicBody.toString());
		String accountId = topicJson.getString("accountId");
		long started = System.nanoTime();
		long receivedAt = System.currentTimeMillis();

		// 转换 topic 消息内容值 Socket 对象
		SocketData socketData = new SocketData(TopicUtil.escapeSocketHeader(topicHeader.getMsgId(), topicHeader), topicBody);
		// 发送 socket 指定用户消息
		String websocketTopic = String.format("/%s/trade/%s", topicHeader.getTenantId(), accountId);
		List<String> sessionIdList = subscribeManager.findAllSessionIdByTopic(websocketTopic);
		if (Func.isNotEmpty(sessionIdList)) {
			String json = JsonUtil.toJson(socketData);
			Iterator<String> iterator = sessionIdList.iterator();
			while (iterator.hasNext()) {
				String sessionId = iterator.next();
				Session session = sessionManager.findBySessionId(sessionId);
				// 根据检索条件过滤内容
				if (session == null || !session.getChannel().isActive()) continue;
				SocketUtil.sendTextMessage(session.getChannel(), json).addListener(sent -> {
					if (!sent.isSuccess()) {
						log.warn("Trade WS write failed flow={} reason={}", topicHeader.getFlowId(),
							sent.cause() == null ? "closed" : sent.cause().getClass().getSimpleName());
					} else {
						log.debug("Trade WS flushed flow={} elapsedMs={}", topicHeader.getFlowId(), (System.nanoTime()-started)/1_000_000);
					}
				});
			}
		}
		long age = -1;
		try { age = receivedAt - Long.parseLong(topicHeader.getFlowId()); } catch (NumberFormatException ignored) { }
		log.info("Trade WS dispatch flow={} type={} subscribers={} publishAgeMs={} dispatchMs={}",
			topicHeader.getFlowId(), topicJson.getString("type"), sessionIdList == null ? 0 : sessionIdList.size(),
			age, (System.nanoTime()-started)/1_000_000);
		return true;
	}
}
