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
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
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

import javax.servlet.http.HttpServletRequest;
import javax.validation.constraints.NotNull;

/**
 * 客户用户验证码 控制器
 *
 * @author trade
 * @since 2024-05-20
 */
@RestController
@AllArgsConstructor
@RequestMapping("crmClient/validateCode")
@Api(value = "客户用户验证码", tags = "客户用户验证码接口")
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
	@ApiOperation(value = "发送验证码-用户邮箱", notes = "传入")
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
	@ApiOperation(value = "发送验证码-邮箱", notes = "传入")
	@ApiLog(value = "发送邮箱验证码")
	@RedisLock(value = RedisLockConstant.LOCK_CRM_SEND_EMAIL, param = "#email")
	public R<Integer> customEmail(@ApiParam(value = "邮箱", required = true) @NotNull @RequestParam String email, HttpServletRequest request) {
		sendEmailService.sendEmailCode(email,IpUtils.getClientIp(request));
		return R.success(I18nUtil.language("return.send_success"));
	}


	/**
	 * 发送验证码-用户手机
	 */
	@PostMapping("/userPhone")
	@ApiOperationSupport(order = 30)
	@PreAuth("hasAnyRole('client')")
	@ApiOperation(value = "发送验证码-用户手机", notes = "传入")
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
	@ApiOperation(value = "发送验证码-手机", notes = "传入")
	@ApiLog(value = "发送手机验证码")
	@RedisLock(value = RedisLockConstant.LOCK_CRM_SEND_PHONE, param = "#phone")
	public R customPhone(@ApiParam(value = "电话区号", required = true) @NotNull @RequestParam String phoneAreaCode,
						 @ApiParam(value = "手机号", required = true) @NotNull @RequestParam String phone, HttpServletRequest request) {
		sendSmsService.sendPhoneCode(phoneAreaCode,phone,IpUtils.getClientIp(request));
		return R.success(I18nUtil.language("return.send_success"));
	}

	@GetMapping("/getPhone")
	@ApiOperationSupport(order = 50)
	@ApiOperation(value = "查询手机号是否存在", notes = "传入")
	public R getPhone(@ApiParam(value = "电话区号", required = true) @NotNull @RequestParam String phoneAreaCode,
						 @ApiParam(value = "手机号", required = true) @NotNull @RequestParam String phone) {
		Boolean result = sendSmsService.getPhone(phoneAreaCode, phone);
		return R.status(result);
	}


}
