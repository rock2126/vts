package org.trade.core.serviceUtils;

import org.springblade.common.vo.WsMsgVO;

/**
 * Websocket 消息类型 服务类
 *
 * @author trade
 * @since 2024-05-07
 */
public interface IWsMsgService {

	/**
	 * 发送消息类型MQTT消息
	 * @param wsMsgVO
	 */
	public void sendMsgMQTT(WsMsgVO wsMsgVO);

}
