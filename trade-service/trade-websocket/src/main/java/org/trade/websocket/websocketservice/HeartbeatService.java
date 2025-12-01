package org.trade.websocket.websocketservice;

import lombok.extern.slf4j.Slf4j;
import org.trade.websocket.bo.SocketData;
import org.trade.websocket.constant.SocketServiceConst;
import org.trade.websocket.server.annotation.Monitor;
import org.trade.websocket.server.service.ISocketService;
import org.trade.websocket.server.session.Session;
import org.trade.websocket.server.session.SessionManager;
import org.springframework.stereotype.Component;

/**
 * 用户心跳（数据方向：用户 > websocket）
 * body内容暂时为空
 */
@Slf4j
@Component(SocketServiceConst.WEBSOCKET_SERVICE_HEARTBEAT)
public class HeartbeatService implements ISocketService {
	/**
	 * session 管理
	 */
	private static SessionManager sessionManager = SessionManager.getInstance();

	/**
	 * 业务处理
	 *
	 * @param direction 消息类型
	 * @param data      数据内容
	 * @return
	 * @throws Exception
	 */
	@Monitor(source = "websocket")
	@Override
	public boolean handle(String direction, SocketData data) {
		// 查找当前用户的session信息
		Session session = sessionManager.findBySessionId(Session.buildId(data.getChannel()));
		// 设置最后一次活动信息
		session.setLastCommunicateTimeStamp(System.currentTimeMillis());
		return true;
	}
}
