package org.springblade.resource.service;

/**
 * 短信发送 服务类
 */
public interface ISendSmsService {



	Boolean sendVerificationCode(String code, String nationCode, String phone, String tenantId);

}
