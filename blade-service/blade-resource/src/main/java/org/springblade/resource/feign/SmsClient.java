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
package org.springblade.resource.feign;

import io.swagger.v3.oas.annotations.Operation;
import lombok.AllArgsConstructor;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.springblade.core.oss.model.BladeFile;
import org.springblade.core.sms.model.SmsCode;
import org.springblade.core.sms.model.SmsData;
import org.springblade.core.sms.model.SmsResponse;
import org.springblade.core.tenant.annotation.NonDS;
import org.springblade.core.tool.api.R;
import org.springblade.core.tool.jackson.JsonUtil;
import org.springblade.core.tool.utils.Func;
import org.springblade.resource.builder.OssBuilder;
import org.springblade.resource.builder.SmsBuilder;
import org.springblade.resource.service.ISendSmsService;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.util.Base64;
import java.util.Map;

import static org.springblade.resource.utils.SmsUtil.*;

/**
 * 短信远程调用服务
 *
 * @author Chill
 */
@NonDS
@RestController
@AllArgsConstructor
@Slf4j
public class SmsClient implements ISmsClient {

	private final OssBuilder ossBuilder;

	private final SmsBuilder smsBuilder;
	private final ISendSmsService sendSmsService;

	@Override
	@PostMapping(SEND_MESSAGE)
	@Operation(summary = "通用短信发送", description = "传入")
	public R<SmsResponse> sendMessage(String code, String params, String phones) {
		SmsData smsData = new SmsData(JsonUtil.readMap(params, String.class, String.class));
		SmsResponse response = smsBuilder.template(code).sendMessage(smsData, Func.toStrList(phones));
		return R.data(response);
	}

	@Override
	@PostMapping(SEND_VALIDATE)
	@Operation(summary = "短信验证码发送", description = "传入")
	public R sendValidate(String code, String phone) {
		Map<String, String> params = getValidateParams();
		SmsCode smsCode = smsBuilder.template(code).sendValidate(new SmsData(params).setKey(PARAM_KEY), phone);
		return smsCode.isSuccess() ? R.data(smsCode, SEND_SUCCESS) : R.fail(SEND_FAIL);
	}

	@Override
	@PostMapping(VALIDATE_MESSAGE)
	@Operation(summary = "校验短信", description = "传入")
	public R validateMessage(String code, String id, String value, String phone) {
		SmsCode smsCode = new SmsCode().setId(id).setValue(value).setPhone(phone);
		boolean validate = smsBuilder.template(code).validateMessage(smsCode);
		return validate ? R.success(VALIDATE_SUCCESS) : R.fail(VALIDATE_FAIL);
	}

	/**
	 * 按租户配置发送短信验证码
	 *
	 * @param code       资源编号
	 * @param nationCode 电话区号
	 * @param phone      手机号
	 * @return R
	 */
	@Override
	@PostMapping(SEND_VERIFICATION_CODE)
	public R sendVerificationCode(@RequestParam("code") String code, @RequestParam("nationCode") String nationCode, @RequestParam("phone") String phone) {
		Boolean send = sendSmsService.sendVerificationCode(code, nationCode, phone, null);
		return Boolean.TRUE.equals(send) ? R.success(SEND_SUCCESS) : R.fail(SEND_FAIL);
	}
	/** Compatibility for clients deployed before the provider-neutral route. */
	@PostMapping(API_PREFIX + "/send-tencent-validate")
	public R legacyVerificationCode(@RequestParam("code") String code, @RequestParam("nationCode") String nationCode,
		@RequestParam("phone") String phone) {
		return sendVerificationCode(code, nationCode, phone);
	}
}
