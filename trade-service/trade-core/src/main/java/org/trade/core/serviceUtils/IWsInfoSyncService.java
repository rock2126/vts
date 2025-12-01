package org.trade.core.serviceUtils;

import org.trade.core.vo.ws.WsInfoSyncVO;

/**
 * Websocket 信息同步 服务类
 *
 * @author trade
 * @since 2024-05-07
 */
public interface IWsInfoSyncService {

	/**
	 * 发送同步MQTT消息
	 * @param wsInfoSync
	 */
	public void sendSyncMQTT(WsInfoSyncVO wsInfoSync);

}
