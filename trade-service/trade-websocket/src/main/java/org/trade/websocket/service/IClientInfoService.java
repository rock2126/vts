package org.trade.websocket.service;

import org.springblade.core.mp.base.BaseService;
import org.trade.websocket.entity.ClientInfo;

/**
 * Websocket 客户端信息 服务类
 *
 * @author zhaoxz
 * @since 2022-07-03
 */
public interface IClientInfoService extends BaseService<ClientInfo> {

	/**
	 * 强制退出消息
	 * @param ids
	 * @return
	 */
	boolean sendForceLogoutMessage(String tenantId, String ids);

	/**
	 * 参数设置
	 * @param ids
	 * @param content
	 * @return
	 */
	boolean paramSettingMessage(String tenantId, String ids, String content);

	/**
	 * 发送聊天信息
	 * @param tenantId
	 * @param id
	 * @param content
	 * @return
	 */
	boolean sendChatMessage(String tenantId, String id, String content);

	/**
	 * 发送大屏消息
	 * @param tenantId
	 * @param content
	 * @return
	 */
	boolean sendBigScreenMessage(String tenantId, Object content);

	/**
	 * 发送行情数据
	 * @param msgId
	 * @param msgBody
	 * @return
	 */
	boolean sendMarketMessage(String msgId, String msgBody);

	boolean sendPaymentOrderStatus(String msgId, String msgBody);
}
