package org.trade.websocket.websocketservice;

import lombok.extern.slf4j.Slf4j;
import org.springblade.core.plugin.mqtt.util.MqttUtil;
import org.springblade.core.tool.utils.Func;
import org.trade.websocket.bo.SocketData;
import org.trade.websocket.constant.SocketServiceConst;
import org.trade.websocket.constant.TopicServiceConst;
import org.trade.websocket.server.service.ISocketService;
import org.trade.websocket.server.session.Session;
import org.trade.websocket.server.session.SessionManager;
import org.trade.websocket.server.session.SubscribeManager;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * 大屏数据（消息方向： websocket>mqtt）
 * body格式如下:
 * body: false
 */
@Slf4j
@Component(SocketServiceConst.WEBSOCKET_SERVICE_BIG_SCREEN)
public class BigScreenService implements ISocketService {

	private final SessionManager sessionManager = SessionManager.getInstance();
	private final SubscribeManager subscribeManager = SubscribeManager.getInstance();

	/**
	 * 数据方向：客户端》socket服务》MQ
	 *
	 * @param direction 消息方向，1端侧上送（用户>服务器），2服务器下发（服务器>用户）
	 * @param data      数据内容
	 * @return
	 */
	@Override
	public boolean handle(String direction, SocketData data) {
		Session session = sessionManager.findBySessionId(Session.buildId(data.getChannel()));
		// websocket 数据监控主题
		String websocketTopic = String.format("/%s/big-screen", session.getTenantId());

		if (!Func.toBoolean(data.getBody(), false)) {
			subscribeManager.put(websocketTopic, session);
			MqttUtil.addListenTopic(MqttUtil.getRealTopic(TopicServiceConst.TOPIC_BIG_SCREEN, session.getTenantId()));
		} else {
			subscribeManager.removeTopic(websocketTopic, session);
			// 验证本机是否还有此租户主题订阅，没有时则清理订阅信息
			List<String> list = subscribeManager.findAllSessionIdByTopic(websocketTopic);
			if (Func.isEmpty(list)) {
				MqttUtil.removeListenTopic(MqttUtil.getRealTopic(TopicServiceConst.TOPIC_BIG_SCREEN, session.getTenantId()));
			}
		}
		return true;
	}

}
