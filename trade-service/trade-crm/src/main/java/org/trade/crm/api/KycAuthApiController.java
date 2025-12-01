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
package org.trade.crm.api;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.github.xiaoymin.knife4j.annotations.ApiOperationSupport;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import lombok.AllArgsConstructor;
import org.springblade.common.utils.I18nUtil;
import org.springblade.core.boot.ctrl.BladeController;
import org.springblade.core.log.annotation.ApiLog;
import org.springblade.core.mp.support.Condition;
import org.springblade.core.mp.support.Query;
import org.springblade.core.secure.annotation.PreAuth;
import org.springblade.core.tool.api.R;
import org.springframework.util.Assert;
import org.springframework.web.bind.annotation.*;
import org.trade.crm.entity.KycAuthEntity;
import org.trade.crm.service.IKycAuthService;
import org.trade.crm.vo.ExamineVO;
import org.trade.crm.vo.KycAuthVO;
import org.trade.crm.wrapper.KycAuthWrapper;
import springfox.documentation.annotations.ApiIgnore;

import javax.validation.Valid;
import javax.validation.constraints.NotNull;
import java.util.Map;

/**
 * KYC认证 控制器
 *
 * @author trade
 * @since 2024-05-11
 */
@RestController
@AllArgsConstructor
@RequestMapping("crmApi/kycAuth")
@Api(value = "KYC认证", tags = "KYC认证接口")
public class KycAuthApiController extends BladeController {

	private final IKycAuthService kycAuthService;

	/**
	 * KYC认证 详情
	 */
	@GetMapping("/detail")
	@ApiOperationSupport(order = 10)
	@PreAuth("hasPermission('crm:kycAuth:detail')")
	@ApiOperation(value = "KYC认证-详情", notes = "传入id")
	public R<KycAuthVO> detail(@ApiParam(value = "主键id", required = true) @NotNull @RequestParam Long id) {
		KycAuthEntity kycAuthDetail = kycAuthService.getById(id);
		Assert.notNull(kycAuthDetail, I18nUtil.language("validate.not_null", "kycAuthDetail"));
		return R.data(KycAuthWrapper.build().entityVO(kycAuthDetail));
	}

	/**
	 * KYC认证 分页
	 */
	@GetMapping("/list")
	@ApiOperationSupport(order = 20)
	@PreAuth("hasPermission('crm:kycAuth:list')")
	@ApiOperation(value = "KYC认证-分页", notes = "传入kycAuth")
	public R<IPage<KycAuthVO>> list(@ApiIgnore @RequestParam Map<String, Object> kycAuth, Query query) {
		QueryWrapper<KycAuthEntity> queryWrapper = Condition.getQueryWrapper(kycAuth, KycAuthEntity.class);
		queryWrapper.eq("is_deleted", 0);
		queryWrapper.orderByDesc("created_time");
		IPage<KycAuthEntity> pages = kycAuthService.page(Condition.getPage(query), queryWrapper);
		return R.data(KycAuthWrapper.build().pageVO(pages));
	}

	/**
	 * KYC认证 审核
	 */
	@ApiLog(value = "KYC认证-审核")
	@PostMapping("/examine")
	@ApiOperationSupport(order = 30)
	@PreAuth("hasPermission('crm:kycAuth:examine')")
	@ApiOperation(value = "KYC认证-审核", notes = "传入kycAuth")
	public R examine(@Valid @RequestBody ExamineVO examineVO) {
		return R.status(kycAuthService.examine(examineVO));
	}

	/**
	 * KYC认证 删除
	 */
	@ApiLog(value = "KYC认证-删除")
	@PostMapping("/remove")
	@ApiOperationSupport(order = 40)
	@PreAuth("hasPermission('crm:kycAuth:remove')")
	@ApiOperation(value = "KYC认证-删除", notes = "传入ids")
	public R remove(@ApiParam(value = "主键id", required = true) @RequestParam @NotNull Long id) {
		KycAuthEntity kycAuthEntity = kycAuthService.getById(id);
		Assert.notNull(kycAuthEntity, I18nUtil.language("validate.not_null", "kycAuthEntity"));
		kycAuthEntity.setIsDeleted(true);
		return R.status(kycAuthService.saveOrUpdate(kycAuthEntity));
	}

}
