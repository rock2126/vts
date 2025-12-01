/*
 *      Copyright (c) 2018-2028, Chill Zhuang All rights reserved.
 *
 *  Redistribution and use in source and binary forms, with or without
 *  modification, are permitted provided that the following conditions are met:
 *
 *  Redistributions of source code must retain the above copyright notice,
 *  this list of conditions and the following disclaimer.
 *  Redistributions in binary form must reproduce the above copyright
 *  notice, this list of conditions and the following disclaimer in the
 *  documentation and/or other materials provided with the distribution.
 *  Neither the name of the dreamlu.net developer nor the names of its
 *  contributors may be used to endorse or promote products derived from
 *  this software without specific prior written permission.
 *  Author: Chill 庄骞 (smallchill@163.com)
 */
package org.trade.crm.service.impl;

import io.jsonwebtoken.lang.Assert;
import lombok.extern.slf4j.Slf4j;
import org.springblade.common.utils.I18nUtil;
import org.springblade.core.tool.api.R;
import org.springblade.system.entity.User;
import org.springblade.system.feign.IUserClient;
import org.springblade.system.vo.PasswordSubmitVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.stereotype.Service;
import org.trade.crm.constant.MockConstant;
import org.trade.crm.service.IUserService;
import org.trade.crm.serviceUtils.ISendEmailService;

/**
 * 用户 服务实现类
 *
 * @author trade
 * @since 2024-05-20
 */
@Service
@Slf4j
@RefreshScope
public class UserServiceImpl implements IUserService {

	@Autowired
	private IUserClient userClient;
	@Autowired
	private ISendEmailService sendEmailService;

	@Value("${sms.open}")
	private Boolean smsOpen;

	@Override
	public Boolean editPwd(Long clientId, String newPassword) {
		R<User> userR = userClient.userInfoById(clientId);
		Assert.isTrue(userR.isSuccess() && userR.getData() != null, I18nUtil.language("validate.not_null", "userR"));
		User user = userR.getData();
		return editPwd(user, newPassword);
	}

	@Override
	public Boolean editPwd(User user, String newPassword) {
		R<Boolean> editPassword = userClient.editPassword(new PasswordSubmitVO(user.getId(), newPassword));
		boolean isSuccess = editPassword.isSuccess() && editPassword.getData();
		if (isSuccess && user.getEmail() != null && !user.getEmail().trim().equals("")) {
			sendEmailService.emailEditPassword(user.getEmail(), user.getAccount(), user.getId());
		}
		return isSuccess;
	}

	@Override
	public void checkPhoneValidateCode(Integer inputValidateCode, Integer redisValidateCode) {
		log.info("输入的验证码和缓存验证码{},{},{}",inputValidateCode,redisValidateCode,smsOpen);
		Assert.isTrue(inputValidateCode.equals(redisValidateCode) ||((!smsOpen) &&inputValidateCode.equals(MockConstant.MOCK_CODE)),
			I18nUtil.language("crm.phone_verification_code_error"));
	}

	@Override
	public void checkEmailValidateCode(Integer inputValidateCode, Integer redisValidateCode) {
		Assert.isTrue(inputValidateCode.equals(redisValidateCode) ||((!smsOpen) &&inputValidateCode.equals(MockConstant.MOCK_CODE)),
			I18nUtil.language("crm.email_verification_code_error"));
	}


}
