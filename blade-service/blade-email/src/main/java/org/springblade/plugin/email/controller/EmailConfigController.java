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
package org.springblade.plugin.email.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.github.xiaoymin.knife4j.annotations.ApiOperationSupport;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import lombok.AllArgsConstructor;
import org.springblade.core.boot.ctrl.BladeController;
import org.springblade.core.cache.utils.CacheUtil;
import org.springblade.core.mp.support.Condition;
import org.springblade.core.mp.support.Query;
import org.springblade.core.secure.utils.AuthUtil;
import org.springblade.core.tool.api.R;
import org.springblade.core.tool.utils.Func;
import org.springblade.plugin.email.entity.EmailConfig;
import org.springblade.plugin.email.service.IEmailConfigService;
import org.springblade.plugin.email.vo.EmailConfigVO;
import org.springblade.plugin.email.wrapper.EmailConfigWrapper;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;

import static org.springblade.plugin.email.constant.EmailConstant.EMAIL_CACHE;

/**
 * 我的邮箱配置 控制器
 *
 * @author Ricky
 * @since 2021-05-12
 */
@RestController
@AllArgsConstructor
@RequestMapping("/config")
@Tag(name = "我的邮箱配置接口")
public class EmailConfigController extends BladeController {

	private final IEmailConfigService emailConfigService;

	/**
	 * 详情
	 */
	@GetMapping("/detail")
	@ApiOperationSupport(order = 1)
	@Operation(summary = "详情", description = "传入emailConfig")
	public R<EmailConfigVO> detail(EmailConfig emailConfig) {
		EmailConfig detail = emailConfigService.getOne(Condition.getQueryWrapper(emailConfig));
		return R.data(EmailConfigWrapper.build().entityVO(detail));
	}

	/**
	 * 分页 我的邮箱配置
	 */
	@GetMapping("/list")
	@ApiOperationSupport(order = 2)
	@Operation(summary = "分页", description = "传入emailConfig")
	public R<IPage<EmailConfigVO>> list(EmailConfig emailConfig, Query query) {
		IPage<EmailConfig> pages = emailConfigService.page(Condition.getPage(query), Condition.getQueryWrapper(emailConfig).lambda().eq(EmailConfig::getCreateUser,	AuthUtil.getUserId()));
		return R.data(EmailConfigWrapper.build().pageVO(pages));
	}


	/**
	 * 新增 我的邮箱配置
	 */
	@PostMapping("/save")
	@ApiOperationSupport(order = 4)
	@Operation(summary = "新增", description = "传入emailConfig")
	public R save(@Valid @RequestBody EmailConfig emailConfig) {
		boolean saved = emailConfigService.save(emailConfig);
		if (saved) {
			CacheUtil.clear(EMAIL_CACHE);
		}
		return R.status(saved);
	}

	/**
	 * 修改 我的邮箱配置
	 */
	@PostMapping("/update")
	@ApiOperationSupport(order = 5)
	@Operation(summary = "修改", description = "传入emailConfig")
	public R update(@Valid @RequestBody EmailConfig emailConfig) {
		CacheUtil.clear(EMAIL_CACHE);
		return R.status(emailConfigService.updateById(emailConfig));
	}

	/**
	 * 新增或修改 我的邮箱配置
	 */
	@PostMapping("/submit")
	@ApiOperationSupport(order = 6)
	@Operation(summary = "新增或修改", description = "传入emailConfig")
	public R submit(@Valid @RequestBody EmailConfig emailConfig) {
		CacheUtil.clear(EMAIL_CACHE);
		return R.status(emailConfigService.saveOrUpdate(emailConfig));
	}


	/**
	 * 删除 我的邮箱配置
	 */
	@PostMapping("/remove")
	@ApiOperationSupport(order = 7)
	@Operation(summary = "逻辑删除", description = "传入ids")
	public R remove(@Parameter(description = "主键集合", required = true) @RequestParam String ids) {
		CacheUtil.clear(EMAIL_CACHE);
		return R.status(emailConfigService.deleteLogic(Func.toLongList(ids)));
	}

	/**
	 * 启用
	 */
	@PostMapping("/enable")
	@ApiOperationSupport(order = 8)
	@Operation(summary = "配置启用", description = "传入id")
	public R enable(@Parameter(description = "主键", required = true) @RequestParam Long id) {
		CacheUtil.clear(EMAIL_CACHE);
		return R.status(emailConfigService.enable(id));
	}

	/**
	 * 手动同步邮箱
	 */
	@PostMapping("/handleSync")
	@ApiOperationSupport(order = 8)
	@Operation(summary = "手动同步邮箱", description = "传入id")
	public R handleSync(@Parameter(description = "主键", required = true) @RequestParam Long id) {
		CacheUtil.clear(EMAIL_CACHE);
		return R.status(emailConfigService.handleSync(id));
	}
}
