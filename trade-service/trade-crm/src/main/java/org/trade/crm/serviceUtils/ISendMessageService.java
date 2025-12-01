package org.trade.crm.serviceUtils;

/**
 * 发送消息 服务类
 */
public interface ISendMessageService {

	/**
	 * KYC状态提醒
	 * @param clientId
	 * @param status
	 */
	void msgKycAuth(Long clientId, String status);

	/**
	 * KYC审核提醒
	 * @param clientId
	 * @param status
	 */
	void msgKycExamine(Long clientId, String status);

}
