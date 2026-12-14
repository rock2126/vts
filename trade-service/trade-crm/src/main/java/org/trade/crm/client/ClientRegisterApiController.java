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

import com.alibaba.fastjson2.JSON;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.github.xiaoymin.knife4j.annotations.ApiOperationSupport;
import io.jsonwebtoken.lang.Assert;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Operation;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springblade.common.utils.I18nUtil;
import org.springblade.core.boot.ctrl.BladeController;
import org.springblade.core.tool.api.R;
import org.springblade.system.entity.User;
import org.springblade.system.feign.ISysClient;
import org.springblade.system.feign.IUserClient;
import org.springblade.system.feign.IUserSearchClient;
import org.springblade.system.vo.SelectUserAccountVO;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.web.bind.annotation.*;
import org.trade.crm.constant.KeyConstant;
import org.trade.crm.entity.ClientGroupEntity;
import org.trade.crm.enums.RegisterWay;
import org.trade.crm.service.*;
import org.trade.crm.serviceUtils.ISendEmailService;
import org.trade.crm.serviceUtils.ISendSmsService;
import org.trade.crm.vo.save.*;

import jakarta.validation.Valid;
import java.util.List;

/**
 * 客户用户注册 控制器
 *
 * @author trade
 * @since 2024-05-20
 */
@RestController
@AllArgsConstructor
@Slf4j
@RequestMapping("crmClient/register")
@Tag(name = "客户用户注册接口")
public class ClientRegisterApiController extends BladeController {

	private final IClientService clientService;
	private final IClientGroupService clientGroupService;
	private final IUserSearchClient userSearchClient;
	private final IUserClient userClient;
	private final IUserService userService;
	private final ISysClient sysClient;
	private final ISendEmailService sendEmailService;
	private final ISendSmsService sendSmsService;
	private final RedisTemplate redisTemplate;



	private ClientGroupEntity registrationGroup(String code, RegisterWay requestedWay) {
		QueryWrapper<ClientGroupEntity> query = new QueryWrapper<>();
		query.eq("code", code);
		ClientGroupEntity group = clientGroupService.getOne(query);
		Assert.notNull(group, I18nUtil.language("validate.not_null", "clientGroup"));
		// Match the public client-group endpoint used by the registration form.
		RegisterWay configuredWay = group.getRegisterWay();
		boolean supported;
		if (configuredWay != null) {
			supported = configuredWay == requestedWay;
		} else {
			R<String> globalWay = sysClient.getParamValue("trade.recharge");
			supported = globalWay != null && globalWay.isSuccess()
				&& requestedWay.name().equalsIgnoreCase(globalWay.getData());
		}
		Assert.isTrue(supported, I18nUtil.language(requestedWay == RegisterWay.EMAIL
			? "crm.not_support_email_register" : "crm.not_support_phone_register"));
		return group;
	}


	/**
	 * 客户用户-邮箱注册
	 */
	@PostMapping("/submitEmail")
	@ApiOperationSupport(order = 10)
	@Operation(summary = "客户用户-邮箱注册", description = "传入")
	public R<Boolean> submitEmail(@Valid @RequestBody ClientRegusterSubmitVO clientRegusterSubmitVO) {
		ClientGroupEntity clientGroup = registrationGroup(clientRegusterSubmitVO.getCode(), RegisterWay.EMAIL);
		// 验证码校验 TODO 万能验证码
		Integer validateCode = (Integer) redisTemplate.opsForValue().get(KeyConstant.CODE_KEY_PREFIX + KeyConstant.VALIDATE_CODE_EMAIL + clientRegusterSubmitVO.getEmailOrPhone());
		userService.checkEmailValidateCode(clientRegusterSubmitVO.getValidateCode(), validateCode);

		ClientSaveVO clientSave = new ClientSaveVO();
		clientSave.setClientGroupId(clientGroup.getId());
		clientSave.setEmail(clientRegusterSubmitVO.getEmailOrPhone());
		clientSave.setPassword(clientRegusterSubmitVO.getPassword());
		clientSave.setCountry(clientRegusterSubmitVO.getCountry());
		clientSave.setChannelName(clientRegusterSubmitVO.getChannelName());
		clientSave.setChannelId(clientRegusterSubmitVO.getChannelId());
		String uid = clientService.clientSave(clientSave);
		// 发送邮件信息
		sendEmailService.emailRegisterSuccess(clientSave.getEmail(), uid);
		//发站内信消息
		sendSmsService.sendRegisterMsg(clientSave.getEmail(), clientSave.getId());
		return R.status(uid != null);
	}

	/**
	 * 客户用户-手机注册
	 */
	@PostMapping("/submitPhone")
	@ApiOperationSupport(order = 11)
	@Operation(summary = "客户用户-手机注册", description = "传入")
	public R<Boolean> submitPhone(@Valid @RequestBody ClientRegusterSubmitVO clientRegusterSubmitVO) {
		log.info("手机注册入参={}", JSON.toJSON(clientRegusterSubmitVO));
		ClientGroupEntity clientGroup = registrationGroup(clientRegusterSubmitVO.getCode(), RegisterWay.PHONE);
		// 验证码校验
		String dataKey = KeyConstant.CODE_KEY_PREFIX + KeyConstant.VALIDATE_CODE_PHONE + clientRegusterSubmitVO.getEmailOrPhone();
		Integer validateCode = (Integer) redisTemplate.opsForValue().get(dataKey);
		log.info("注册手机号={},缓存验证码={},输入验证码={}", clientRegusterSubmitVO.getEmailOrPhone(),validateCode,clientRegusterSubmitVO.getValidateCode());
		userService.checkPhoneValidateCode(clientRegusterSubmitVO.getValidateCode(), validateCode);
		ClientSaveVO clientSave = new ClientSaveVO();
		clientSave.setClientGroupId(clientGroup.getId());
		clientSave.setPhoneAreaCode(clientRegusterSubmitVO.getPhoneAreaCode());
		clientSave.setPhone(clientRegusterSubmitVO.getEmailOrPhone());
		clientSave.setPassword(clientRegusterSubmitVO.getPassword());
		clientSave.setCountry(clientRegusterSubmitVO.getCountry());
		clientSave.setChannelId(clientRegusterSubmitVO.getChannelId());
		clientSave.setChannelName(clientRegusterSubmitVO.getChannelName());
		String uid = clientService.clientSave(clientSave);
		// 发送邮件信息
		sendEmailService.emailRegisterSuccess(clientSave.getEmail(), uid);
		// 发送短信信息
		//sendSmsService.smsRegisterSuccess(clientSave.getPhoneAreaCode(), clientSave.getPhone(), uid);
		//发站内信消息
		sendSmsService.sendRegisterMsg(clientSave.getPhone(), clientSave.getId());
		return R.status(uid != null);
	}

	/**
	 * 客户用户-忘记密码【邮箱】
	 */
	@PostMapping("/forgetPasswordEmail")
	@ApiOperationSupport(order = 20)
	@Operation(summary = "客户用户-忘记密码【邮箱】", description = "传入")
	public R<Boolean> forgetPasswordEmail(@Valid @RequestBody ClientForgePasswordVO clientForgePasswordVO) {
		// 验证验证码 TODO 万能验证码
		Integer validateCode = (Integer) redisTemplate.opsForValue().get(KeyConstant.CODE_KEY_PREFIX + KeyConstant.VALIDATE_CODE_EMAIL + clientForgePasswordVO.getEmailOrPhone());
		userService.checkEmailValidateCode(clientForgePasswordVO.getValidateCode(), validateCode);

		// 查询用户
		R<List<String>> accountListR = userSearchClient.selectUserAccount(new SelectUserAccountVO(clientForgePasswordVO.getEmailOrPhone(), null));
		Assert.isTrue(accountListR.isSuccess() && accountListR.getData() != null && accountListR.getData().size() > 0, I18nUtil.language("validate.not_null", "accountListR"));
		R<User> userR = userClient.userByAccount("000000", accountListR.getData().get(0));
		Assert.isTrue(userR.isSuccess() && userR.getData() != null, I18nUtil.language("validate.not_null", "userR"));
		User user = userR.getData();

		Boolean editPassword = userService.editPwd(user, clientForgePasswordVO.getNewPassword());
		return R.data(editPassword);
	}

	/**
	 * 客户用户-忘记密码【手机】
	 */
	@PostMapping("/forgetPasswordPhone")
	@ApiOperationSupport(order = 21)
	@Operation(summary = "客户用户-忘记密码【手机】", description = "传入")
	public R<Boolean> forgetPasswordPhone(@Valid @RequestBody ClientForgePasswordVO clientForgePasswordVO) {
		// 验证验证码 TODO 万能验证码
		String emailOrPhone = clientForgePasswordVO.getEmailOrPhone();
		String dataKey = KeyConstant.CODE_KEY_PREFIX + KeyConstant.VALIDATE_CODE_PHONE + clientForgePasswordVO.getEmailOrPhone();
		Integer validateCode = (Integer) redisTemplate.opsForValue().get(dataKey);
		log.info("忘记密码手机号={},缓存验证码={},输入验证码={}", clientForgePasswordVO.getEmailOrPhone(),validateCode,clientForgePasswordVO.getValidateCode());
		userService.checkPhoneValidateCode(clientForgePasswordVO.getValidateCode(), validateCode);

		// 查询用户
		R<List<String>> accountListR = userSearchClient.selectUserAccount(new SelectUserAccountVO(clientForgePasswordVO.getEmailOrPhone(), null));
		Assert.isTrue(accountListR.isSuccess() && accountListR.getData() != null && accountListR.getData().size() > 0, I18nUtil.language("not_user"));
		R<User> userR = userClient.userByAccount("000000", accountListR.getData().get(0));
		Assert.isTrue(userR.isSuccess() && userR.getData() != null, I18nUtil.language("not_user"));
		User user = userR.getData();

		Boolean editPassword = userService.editPwd(user, clientForgePasswordVO.getNewPassword());
		return R.data(editPassword);
	}
}
