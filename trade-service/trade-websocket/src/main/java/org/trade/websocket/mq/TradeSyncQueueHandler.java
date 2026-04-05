package org.trade.websocket.mq;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.rabbitmq.client.Channel;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springblade.common.constant.RabbitMqConstant;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.RabbitHandler;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;
import org.trade.websocket.bo.SocketData;
import org.trade.websocket.bo.SocketHeader;
import org.trade.websocket.server.session.Session;
import org.trade.websocket.server.session.SessionManager;
import org.trade.websocket.server.session.SubscribeManager;
import org.trade.websocket.server.utils.SocketUtil;

import java.io.IOException;
import java.util.Iterator;
import java.util.List;

/**
 * WS交易同步队列处理器
 * 数据方向：RabbitMQ → trade-websocket → WebSocket客户端
 * 替代原 MQTT TradeService，实现账户余额/订单等信息的实时推送
 */
@Slf4j
@Component
@RabbitListener(queues = RabbitMqConstant.WS_TRADE_SYNC_QUEUE)
@AllArgsConstructor
public class TradeSyncQueueHandler {

	private static final SubscribeManager subscribeManager = SubscribeManager.getInstance();
	private static final SessionManager sessionManager = SessionManager.getInstance();

	@RabbitHandler
	public void handle(String messageBody, Message message, Channel channel) {
		final long deliveryTag = message.getMessageProperties().getDeliveryTag();
		try {
			log.debug("WS交易同步队列，收到消息：{}", messageBody);

			JSONObject json = JSON.parseObject(messageBody);
			String accountId = json.getString("accountId");
			String tenantId = "000000";

			// 构造消息头（与原 MQTT TradeService 保持一致：msgId = "trade"）
			SocketHeader header = new SocketHeader(
				String.valueOf(System.currentTimeMillis()),
				"trade",
				tenantId,
				null
			);
			SocketData socketData = new SocketData(header, json);

			// 推送给订阅该账户的 WebSocket 连接
			String websocketTopic = String.format("/%s/trade/%s", tenantId, accountId);
			List<String> sessionIdList = subscribeManager.findAllSessionIdByTopic(websocketTopic);
			if (sessionIdList != null && !sessionIdList.isEmpty()) {
				Iterator<String> iterator = sessionIdList.iterator();
				while (iterator.hasNext()) {
					String sessionId = iterator.next();
					Session session = sessionManager.findBySessionId(sessionId);
					if (session != null) {
						SocketUtil.sendMessage(session.getChannel(), socketData);
					}
				}
			}

			channel.basicAck(deliveryTag, false);
		} catch (Exception e) {
			log.error("WS交易同步队列处理异常: ", e);
			try {
				channel.basicRecover();
			} catch (IOException ex) {
				log.error("basicRecover异常: ", ex);
			}
		}
	}
}
