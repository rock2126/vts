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

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.github.xiaoymin.knife4j.annotations.ApiOperationSupport;
import io.jsonwebtoken.lang.Assert;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import lombok.AllArgsConstructor;
import org.springblade.common.utils.I18nUtil;
import org.springblade.core.boot.ctrl.BladeController;
import org.springblade.core.log.annotation.ApiLog;
import org.springblade.core.secure.annotation.PreAuth;
import org.springblade.core.secure.utils.AuthUtil;
import org.springblade.core.tool.api.R;
import org.springblade.system.feign.IUserClient;
import org.springframework.beans.BeanUtils;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.web.bind.annotation.*;
import org.trade.crm.constant.KeyConstant;
import org.trade.crm.entity.BankCardEntity;
import org.trade.crm.entity.ClientEntity;
import org.trade.crm.entity.KycAuthEntity;
import org.trade.crm.enums.ExamineStatus;
import org.trade.crm.enums.IdentificationType;
import org.trade.crm.service.*;
import org.trade.crm.vo.detail.ClientDetailVO;
import org.trade.crm.vo.detail.ClientUserVO;
import org.trade.crm.vo.save.*;

import javax.validation.Valid;
import javax.validation.constraints.NotBlank;

/**
 * 客户用户 控制器
 *
 * @author trade
 * @since 2024-05-20
 */
@RestController
@AllArgsConstructor
@RequestMapping("crmClient/user")
@PreAuth("hasAnyRole('client')")
@Api(value = "客户用户", tags = "客户用户接口")
public class ClientUserApiController extends BladeController {

	private final IBankCardService bankCardService;
	private final IKycAuthService kycAuthService;
	private final IBaseAuthService baseAuthService;
	private final IClientService clientService;
	private final IUserClient userClient;
	private final IUserService userService;
	private final RedisTemplate redisTemplate;

	/**
	 * 客户用户-详情
	 */
	@GetMapping("/detail")
	@ApiOperationSupport(order = 10)
	@ApiOperation(value = "客户用户-详情", notes = "传入")
	public R<ClientDetailVO> detail() {
		return R.data(clientService.detail(AuthUtil.getUserId()));
	}

	/**
	 * 客户用户-修改密码【邮箱】
	 */
	@PostMapping("/editPasswordEmail")
	@ApiOperationSupport(order = 20)
	@ApiOperation(value = "客户用户-修改密码【邮箱】", notes = "传入")
	public R<Boolean> editPasswordEmail(@Valid @RequestBody ClientPasswordEditVO clientPasswordEditVO) {
		ClientUserVO clientUser = clientService.clientUser(AuthUtil.getUserId());
		String email = clientUser.getUserInfo().getEmail();
		// 验证验证码 TODO 万能验证码
		Integer validateCode = (Integer) redisTemplate.opsForValue().get(KeyConstant.CODE_KEY_PREFIX + KeyConstant.VALIDATE_CODE_EMAIL + email);

		userService.checkEmailValidateCode(clientPasswordEditVO.getValidateCode(),validateCode);

		Boolean editPassword = userService.editPwd(clientUser.getUserInfo(), clientPasswordEditVO.getNewPassword());
		return R.data(editPassword);
	}


	/**
	 * 客户用户-修改密码【手机】
	 */
	@PostMapping("/editPasswordPhone")
	@ApiOperationSupport(order = 21)
	@ApiOperation(value = "客户用户-修改密码【手机】", notes = "传入")
	@ApiLog(value = "客户用户-修改手机密码")
	public R<Boolean> editPasswordPhone(@Valid @RequestBody ClientPasswordEditVO clientPasswordEditVO) {
		ClientUserVO clientUser = clientService.clientUser(AuthUtil.getUserId());
		String phone = clientUser.getUserInfo().getPhone();
		String dataKey = KeyConstant.CODE_KEY_PREFIX + KeyConstant.VALIDATE_CODE_PHONE + phone;
		Integer validateCode = (Integer) redisTemplate.opsForValue().get(dataKey);
		//校验验证码
		userService.checkPhoneValidateCode(clientPasswordEditVO.getValidateCode(),validateCode);
		Boolean editPassword = userService.editPwd(clientUser.getUserInfo(), clientPasswordEditVO.getNewPassword());
		return R.data(editPassword);
	}

	/**
	 * 客户用户-绑定手机号
	 */
	@PostMapping("/bindPhone")
	@ApiLog(value = "客户用户-绑定手机号")
	@ApiOperationSupport(order = 30)
	@ApiOperation(value = "客户用户-绑定手机号", notes = "传入")
	public R bindPhone(@Valid @RequestBody ClientPhoneBindVO clientPhoneBindVO) {
		return R.status(clientService.bindPhone(clientPhoneBindVO));
	}

	/**
	 * 客户用户-绑定邮箱
	 */
	@PostMapping("/bindEmail")
	@ApiOperationSupport(order = 31)
	@ApiLog(value = "客户用户-绑定邮箱")
	@ApiOperation(value = "客户用户-绑定邮箱", notes = "传入")
	public R bindEmail(@Valid @RequestBody ClientEmailBindVO clientEmailBindVO) {
		return R.status(clientService.bindEmail(clientEmailBindVO));
	}

	/**
	 * 客户用户-更换手机号
	 */
	@PostMapping("/editPhone")
	@ApiLog(value = "客户用户-更换手机号")
	@ApiOperationSupport(order = 40)
	@ApiOperation(value = "客户用户-更换手机号", notes = "传入")
	public R editPhone(@Valid @RequestBody ClientPhoneEditVO clientPhoneEditVO) {
		return R.status(clientService.editPhone(clientPhoneEditVO));
	}

	/**
	 * 客户用户-更换邮箱
	 */
	@PostMapping("/editEmail")
	@ApiOperationSupport(order = 41)
	@ApiLog(value = "客户用户-更换邮箱")
	@ApiOperation(value = "客户用户-更换邮箱", notes = "传入")
	public R editEmail(@Valid @RequestBody ClientEmailEditVO clientEmailEditVO) {
		return R.status(clientService.editEmail(clientEmailEditVO));
	}

	/**
	 * 银行卡 提交审核
	 */
	@PostMapping("/bankCard")
	@ApiOperationSupport(order = 50)
	@ApiLog(value = "银行卡-提交审核")
	@ApiOperation(value = "银行卡-提交审核", notes = "传入bankCard")
	public R bankCard(@Valid @RequestBody BankCardSubmitVO bankCardSubmitVO) {
		Long userId = AuthUtil.getUserId();
		QueryWrapper<BankCardEntity> queryWrapper = new QueryWrapper<>();
		queryWrapper.eq("client_id", userId);
		queryWrapper.in("status", ExamineStatus.TODO.getCode());
		Assert.isTrue(bankCardService.count(queryWrapper) == 0, I18nUtil.language("crm.in_examine_bankcard"));

		BankCardEntity bankCardEntity = new BankCardEntity();
		BeanUtils.copyProperties(bankCardSubmitVO, bankCardEntity);
		bankCardEntity.setStatus(ExamineStatus.TODO);
		// 客户提交记录客户ID
		bankCardEntity.setClientId(userId);

		return R.status(bankCardService.save(bankCardEntity));
	}

	/**
	 * 基础认证 提交
	 */
	@ApiLog(value = "基础认证-提交")
	@PostMapping("/baseAuth")
	@ApiOperationSupport(order = 60)
	@ApiOperation(value = "基础认证-提交", notes = "传入ids")
	public R baseAuth(@Valid @RequestBody BaseAuthSubmitVO baseAuthSubmitVO) {
		if (baseAuthSubmitVO.getIdentificationType() == IdentificationType.ID_CARD) {
			return baseAuthService.tencentPhoneVerify(baseAuthSubmitVO);
		}
		else Assert.isTrue(false, "没有配置认证方式");
		return R.status(true);
	}

	/**
	 * 高级认证 提交审核
	 */
	@ApiLog(value = "高级认证-提交审核")
	@PostMapping("/seniorAuth")
	@ApiOperationSupport(order = 61)
	@ApiOperation(value = "高级认证-提交审核", notes = "传入认证图片")
	public R seniorAuth(@ApiParam(value = "认证图片", required = true) @RequestParam @NotBlank String authImgsUrl) {
		Long userId = AuthUtil.getUserId();
		// 查询现在是否有审核中或者审核成功
		QueryWrapper<KycAuthEntity> queryWrapper1 = new QueryWrapper<>();
		queryWrapper1.eq("client_id", userId);
		queryWrapper1.in("status", ExamineStatus.TODO.getCode(), ExamineStatus.SUCCESS.getCode());
		Assert.isTrue(kycAuthService.count(queryWrapper1) == 0, I18nUtil.language("crm.in_examine_kyc"));
		// 查询基础认证
		ClientEntity client = clientService.getById(userId);
		Assert.isTrue(client.getIsBaseAuth(), I18nUtil.language("crm.not_base_auth"));
		Assert.isTrue(client.getIdentificationType() != null && client.getIdentificationCode() != null
			&& client.getLastName() != null && client.getFirstName() != null, I18nUtil.language("crm.error_base_auth"));
		// 生成KYC认证审核记录
		KycAuthEntity kycAuth = new KycAuthEntity();
		kycAuth.setCountry(client.getCountry());
		kycAuth.setIdentificationType(client.getIdentificationType());
		kycAuth.setIdentificationCode(client.getIdentificationCode());
		kycAuth.setLastName(client.getLastName());
		kycAuth.setFirstName(client.getFirstName());
		kycAuth.setAuthImgsUrl(authImgsUrl);
		kycAuth.setStatus(ExamineStatus.TODO);
		kycAuth.setClientId(userId);// 客户提交记录客户ID
		// 报错提交认证审核记录
		return R.status(kycAuthService.save(kycAuth));
	}

	/**
	 * KYC身份认证 提交审核
	 */
	@PostMapping("/kycAuth")
	@ApiOperationSupport(order = 62)
	@ApiOperation(value = "KYC身份认证-提交审核", notes = "传入kycAuth")
	public R kycAuth(@Valid @RequestBody KycAuthSubmitVO kycAuthSubmitVO) {
		Long userId = AuthUtil.getUserId();
		QueryWrapper<KycAuthEntity> queryWrapper1 = new QueryWrapper<>();
		queryWrapper1.eq("client_id", userId);
		queryWrapper1.in("status", ExamineStatus.TODO.getCode(), ExamineStatus.SUCCESS.getCode());
		Assert.isTrue(kycAuthService.count(queryWrapper1) == 0, I18nUtil.language("crm.in_examine_kyc"));

		KycAuthEntity kycAuthEntity = new KycAuthEntity();
		BeanUtils.copyProperties(kycAuthSubmitVO, kycAuthEntity);
		kycAuthEntity.setStatus(ExamineStatus.TODO);
		// 客户提交记录客户ID
		kycAuthEntity.setClientId(userId);

		return R.status(kycAuthService.save(kycAuthEntity));
	}

	/**
	 * 获取当前登录用户KYC标记
	 * @return
	 */
	@GetMapping("/getUserKycFlag")
	@ApiOperationSupport(order = 63)
	@ApiOperation(value = "当前登录用户是否KYC认证,true是，false否", notes = "传入")
	public R<Boolean> getUserKycFlag() {
		return R.data(clientService.getUserKycFlag(AuthUtil.getUserId()));
	}

}
