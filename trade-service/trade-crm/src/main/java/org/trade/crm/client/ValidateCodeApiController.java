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
package org.trade.crm.client;

import com.github.xiaoymin.knife4j.annotations.ApiOperationSupport;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import lombok.AllArgsConstructor;
import org.springblade.common.constant.RedisLockConstant;
import org.springblade.common.utils.I18nUtil;
import org.springblade.core.boot.ctrl.BladeController;
import org.springblade.core.log.annotation.ApiLog;
import org.springblade.core.redis.lock.RedisLock;
import org.springblade.core.secure.annotation.PreAuth;
import org.springblade.core.secure.utils.AuthUtil;
import org.springblade.core.tool.api.R;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.web.bind.annotation.*;
import org.trade.crm.service.IClientService;
import org.trade.crm.serviceUtils.ISendEmailService;
import org.trade.crm.serviceUtils.ISendSmsService;
import org.trade.crm.util.IpUtils;
import org.trade.crm.vo.detail.ClientUserVO;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.constraints.NotNull;

/**
 * 客户用户验证码 控制器
 *
 * @author trade
 * @since 2024-05-20
 */
@RestController
@AllArgsConstructor
@RequestMapping("crmClient/validateCode")
@Tag(name = "客户用户验证码", name = "客户用户验证码接口")
public class ValidateCodeApiController extends BladeController {

	private final IClientService clientService;
	private final ISendEmailService sendEmailService;
	private final ISendSmsService sendSmsService;
	private final RedisTemplate redisTemplate;

	/**
	 * 发送验证码-用户邮箱
	 */
	@PostMapping("/userEmail")
	@ApiOperationSupport(order = 10)
	@PreAuth("hasAnyRole('client')")
	@Operation(summary = "发送验证码-用户邮箱", description = "传入")
	@ApiLog(value = "发送邮箱验证码")
	public R<Integer> userEmail(HttpServletRequest request) {
		// 获取用户信息
		ClientUserVO clientUser = clientService.clientUser(AuthUtil.getUserId());
		String email = clientUser.getUserInfo().getEmail();
		sendEmailService.sendEmailCode(email,IpUtils.getClientIp(request));
		return R.success(I18nUtil.language("return.send_success"));
	}

	/**
	 * 发送验证码-邮箱
	 */
	@PostMapping("/customEmail")
	@ApiOperationSupport(order = 20)
	@Operation(summary = "发送验证码-邮箱", description = "传入")
	@ApiLog(value = "发送邮箱验证码")
	@RedisLock(value = RedisLockConstant.LOCK_CRM_SEND_EMAIL, param = "#email")
	public R<Integer> customEmail(@Parameter(description = "邮箱", required = true) @NotNull @RequestParam String email, HttpServletRequest request) {
		sendEmailService.sendEmailCode(email,IpUtils.getClientIp(request));
		return R.success(I18nUtil.language("return.send_success"));
	}


	/**
	 * 发送验证码-用户手机
	 */
	@PostMapping("/userPhone")
	@ApiOperationSupport(order = 30)
	@PreAuth("hasAnyRole('client')")
	@Operation(summary = "发送验证码-用户手机", description = "传入")
	@ApiLog(value = "发送手机验证码")
	public R<Integer> userPhone(HttpServletRequest request) {
		ClientUserVO clientUser = clientService.clientUser(AuthUtil.getUserId());
		sendSmsService.sendPhoneCode(clientUser.getUserInfo().getPhoneAreaCode(),clientUser.getUserInfo().getPhone(),IpUtils.getClientIp(request));
		return R.success(I18nUtil.language("return.send_success"));
	}

	/**
	 * 发送验证码-手机
	 */
	@PostMapping("/customPhone")
	@ApiOperationSupport(order = 40)
	@Operation(summary = "发送验证码-手机", description = "传入")
	@ApiLog(value = "发送手机验证码")
	@RedisLock(value = RedisLockConstant.LOCK_CRM_SEND_PHONE, param = "#phone")
	public R customPhone(@Parameter(description = "电话区号", required = true) @NotNull @RequestParam String phoneAreaCode,
						 @Parameter(description = "手机号", required = true) @NotNull @RequestParam String phone, HttpServletRequest request) {
		sendSmsService.sendPhoneCode(phoneAreaCode,phone,IpUtils.getClientIp(request));
		return R.success(I18nUtil.language("return.send_success"));
	}

	@GetMapping("/getPhone")
	@ApiOperationSupport(order = 50)
	@Operation(summary = "查询手机号是否存在", description = "传入")
	public R getPhone(@Parameter(description = "电话区号", required = true) @NotNull @RequestParam String phoneAreaCode,
						 @Parameter(description = "手机号", required = true) @NotNull @RequestParam String phone) {
		Boolean result = sendSmsService.getPhone(phoneAreaCode, phone);
		return R.status(result);
	}


}
