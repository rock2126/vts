package org.trade.websocket.server.service;

import org.trade.websocket.bo.SocketData;

/**
 * Socket 服务 接口类
 */
public interface ISocketService {

	/**
	 * 业务处理
	 *
	 * @param direction 消息方向，1端侧上送（用户>服务器），2服务器下发（服务器>用户）
	 * @param data      数据内容
	 * @return
	 * @throws Exception
	 */
	boolean handle(String direction, SocketData data);
}
