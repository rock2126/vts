package org.trade.crm.serviceUtils;

import org.trade.crm.entity.KycAuthEntity;

/**
 * 发送短信 服务类
 */
public interface ISendSmsService {

	/**
	 * 短信验证码
	 * @param nationCode
	 * @param phone
	 * @param code
	 */
	void smsValidateCode(String nationCode, String phone, String code);

	/**
	 * 用户注册成功
	 * @param nationCode
	 * @param phone
	 * @param uid
	 */
	void smsRegisterSuccess(String nationCode, String phone, String uid);


	void sendPhoneCode(String nationCode, String phone,String ipAddress);


	Boolean getPhone(String phoneAreaCode, String phone);

	/**
	 * kyc审核消息推送
	 * @param kycAuth
	 */
	void sendKycAuthMsg(KycAuthEntity kycAuth);

	void sendRegisterMsg(String emailOrPhone, Long userId);
}
