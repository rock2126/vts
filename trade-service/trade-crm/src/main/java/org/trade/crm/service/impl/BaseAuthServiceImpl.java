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

import com.alibaba.fastjson.JSON;
import com.tencentcloudapi.common.AbstractClient;
import com.tencentcloudapi.common.Credential;
import com.tencentcloudapi.common.exception.TencentCloudSDKException;
import com.tencentcloudapi.common.profile.ClientProfile;
import com.tencentcloudapi.faceid.v20180301.FaceidClient;
import com.tencentcloudapi.faceid.v20180301.models.PhoneVerificationRequest;
import com.tencentcloudapi.faceid.v20180301.models.PhoneVerificationResponse;
import io.jsonwebtoken.lang.Assert;
import lombok.extern.slf4j.Slf4j;
import org.springblade.common.utils.I18nUtil;
import org.springblade.core.secure.utils.AuthUtil;
import org.springblade.core.tool.api.R;
import org.springblade.system.entity.User;
import org.springblade.system.feign.IUserClient;
import org.springblade.system.feign.IUserSearchClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.stereotype.Service;
import org.trade.crm.constant.TencentFaceidProperties;
import org.trade.crm.entity.ClientEntity;
import org.trade.crm.service.IBaseAuthService;
import org.trade.crm.service.IClientService;
import org.trade.crm.vo.ExamineVO;
import org.trade.crm.vo.save.BaseAuthSubmitVO;

/**
 * 基数认证 服务实现类
 *
 * @author trade
 * @since 2024-05-11
 */
@Slf4j
@Service
@RefreshScope
public class BaseAuthServiceImpl implements IBaseAuthService {

	@Autowired
	private IClientService clientService;
	@Autowired
	private IUserClient userClient;
	@Autowired
	private TencentFaceidProperties tencentFaceidProperties;


	@Value("${tencent.kyc.open}")
	private Boolean kycOpen;

	/**
	 * 腾讯云手机三要素认证
	 * @param baseAuthSubmitVO
	 */
	@Override
	public R tencentPhoneVerify(BaseAuthSubmitVO baseAuthSubmitVO) {
		Long userId = AuthUtil.getUserId();
		// 获取用户手机号
		R<User> userR = userClient.userInfoById(userId);
		Assert.isTrue(userR.isSuccess() && userR.getData() != null, I18nUtil.language("validate.not_null", "user"));
		String phone = userR.getData().getPhone();
		Assert.notNull(phone, I18nUtil.language("crm.not_bind_phone"));
		// 对接腾讯云手机三要素认证
		if(!kycOpen){
			ClientEntity client = clientService.getById(userId);
			client.setCountry(baseAuthSubmitVO.getCountry());
			client.setIdentificationType(baseAuthSubmitVO.getIdentificationType());
			client.setIdentificationCode(baseAuthSubmitVO.getIdentificationCode());
			client.setLastName(baseAuthSubmitVO.getLastName());
			client.setFirstName(baseAuthSubmitVO.getFirstName());
			client.setIsBaseAuth(true);
			Assert.isTrue(clientService.saveOrUpdate(client), I18nUtil.language("return.save_fail"));
			return R.status(Boolean.TRUE);
		}else if(kycOpen){
			Credential cred = new Credential(tencentFaceidProperties.getSecretId(), tencentFaceidProperties.getSecretKey());
			FaceidClient faceidClient = new FaceidClient(cred, null);
			try {
				PhoneVerificationRequest phoneVerificationRequest = new PhoneVerificationRequest();
				phoneVerificationRequest.setIdCard(baseAuthSubmitVO.getIdentificationCode());
				phoneVerificationRequest.setName(baseAuthSubmitVO.getLastName()+baseAuthSubmitVO.getFirstName());
				phoneVerificationRequest.setPhone(phone);
				log.info("腾讯云手机三要素认证 phoneVerificationRequest 参数：{}", JSON.toJSONString(phoneVerificationRequest));
				PhoneVerificationResponse phoneVerificationResponse = faceidClient.PhoneVerification(phoneVerificationRequest);
				log.info("腾讯云手机三要素认证 phoneVerificationRequest 返回：{}", JSON.toJSONString(phoneVerificationResponse));
				if (phoneVerificationResponse.getResult().equals("0")) {
					ClientEntity client = clientService.getById(userId);
					client.setCountry(baseAuthSubmitVO.getCountry());
					client.setIdentificationType(baseAuthSubmitVO.getIdentificationType());
					client.setIdentificationCode(baseAuthSubmitVO.getIdentificationCode());
					client.setLastName(baseAuthSubmitVO.getLastName());
					client.setFirstName(baseAuthSubmitVO.getFirstName());
					client.setIsBaseAuth(true);
					Assert.isTrue(clientService.saveOrUpdate(client), I18nUtil.language("return.save_fail"));
					return R.success(phoneVerificationResponse.getDescription());
				} else return R.fail(phoneVerificationResponse.getDescription());
			} catch (TencentCloudSDKException e) {
				log.error("腾讯云手机三要素认证异常 Exception: ", e);
			}
		}
		return R.fail(I18nUtil.language("return.operation_fail"));
	}
}
