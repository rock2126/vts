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
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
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
import org.trade.crm.service.*;
import org.trade.crm.serviceUtils.ISendEmailService;
import org.trade.crm.serviceUtils.ISendSmsService;
import org.trade.crm.vo.save.*;

import javax.validation.Valid;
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
@Api(value = "客户用户注册", tags = "客户用户注册接口")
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



	/**
	 * 客户用户-邮箱注册
	 */
	@PostMapping("/submitEmail")
	@ApiOperationSupport(order = 10)
	@ApiOperation(value = "客户用户-邮箱注册", notes = "传入")
	public R<Boolean> submitEmail(@Valid @RequestBody ClientRegusterSubmitVO clientRegusterSubmitVO) {
		R<String> paramValue = sysClient.getParamValue("trade.recharge");
		Assert.isTrue(paramValue.isSuccess() && "EMAIL".equalsIgnoreCase(paramValue.getData()), I18nUtil.language("crm.not_support_email_register"));
		// 验证码校验 TODO 万能验证码
		Integer validateCode = (Integer) redisTemplate.opsForValue().get(KeyConstant.CODE_KEY_PREFIX + KeyConstant.VALIDATE_CODE_EMAIL + clientRegusterSubmitVO.getEmailOrPhone());
		userService.checkEmailValidateCode(clientRegusterSubmitVO.getValidateCode(), validateCode);
		// 根据识别码查询客户组
		QueryWrapper<ClientGroupEntity> queryWrapper = new QueryWrapper<>();
		queryWrapper.eq("code", clientRegusterSubmitVO.getCode());
		ClientGroupEntity clientGroup = clientGroupService.getOne(queryWrapper);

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
		sendSmsService.sendRegisterMsg(uid,clientSave.getId());
		return R.status(uid != null);
	}

	/**
	 * 客户用户-手机注册
	 */
	@PostMapping("/submitPhone")
	@ApiOperationSupport(order = 11)
	@ApiOperation(value = "客户用户-手机注册", notes = "传入")
	public R<Boolean> submitPhone(@Valid @RequestBody ClientRegusterSubmitVO clientRegusterSubmitVO) {
		log.info("手机注册入参={}", JSON.toJSON(clientRegusterSubmitVO));
		R<String> paramValue = sysClient.getParamValue("trade.recharge");
		Assert.isTrue(paramValue.isSuccess() && "PHONE".equalsIgnoreCase(paramValue.getData()), I18nUtil.language("crm.not_support_phone_register"));
		// 验证码校验
		String dataKey = KeyConstant.CODE_KEY_PREFIX + KeyConstant.VALIDATE_CODE_PHONE + clientRegusterSubmitVO.getEmailOrPhone();
		Integer validateCode = (Integer) redisTemplate.opsForValue().get(dataKey);
		log.info("注册手机号={},缓存验证码={},输入验证码={}", clientRegusterSubmitVO.getEmailOrPhone(),validateCode,clientRegusterSubmitVO.getValidateCode());
		userService.checkPhoneValidateCode(clientRegusterSubmitVO.getValidateCode(), validateCode);
		// 根据识别码查询客户组
		QueryWrapper<ClientGroupEntity> queryWrapper = new QueryWrapper<>();
		queryWrapper.eq("code", clientRegusterSubmitVO.getCode());
		ClientGroupEntity clientGroup = clientGroupService.getOne(queryWrapper);
		Assert.notNull(clientGroup, I18nUtil.language("validate.not_null", "clientGroup"));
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
		sendSmsService.sendRegisterMsg(uid,clientSave.getId());
		return R.status(uid != null);
	}

	/**
	 * 客户用户-忘记密码【邮箱】
	 */
	@PostMapping("/forgetPasswordEmail")
	@ApiOperationSupport(order = 20)
	@ApiOperation(value = "客户用户-忘记密码【邮箱】", notes = "传入")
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
	@ApiOperation(value = "客户用户-忘记密码【手机】", notes = "传入")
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
