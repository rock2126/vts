package org.trade.crm.serviceUtils;

/**
 * 发送邮件 服务类
 */
public interface ISendEmailService {

	/**
	 * 邮箱验证码
	 * @param email
	 * @param code
	 */
	void emailValidateCode(String email, Integer code);

	/**
	 * 用户注册成功
	 * @param email
	 * @param uid
	 */
	void emailRegisterSuccess(String email, String uid);

	/**
	 * ⽤户修改密码
	 * @param email
	 * @param uid
	 * @param clientId
	 */
	void emailEditPassword(String email, String uid, Long clientId);

	/**
	 * ⽤户银⾏卡变更
	 * @param email
	 * @param uid
	 * @param clientId
	 */
	void emailBankcardChange(String email, String uid, Long clientId);


	void sendEmailCode(String email,String ipAddress);
}
