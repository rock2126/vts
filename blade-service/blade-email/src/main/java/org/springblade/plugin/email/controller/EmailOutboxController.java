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
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import lombok.AllArgsConstructor;
import org.springblade.core.boot.ctrl.BladeController;
import org.springblade.core.mp.support.Condition;
import org.springblade.core.mp.support.Query;
import org.springblade.core.tool.api.R;
import org.springblade.core.tool.utils.Func;
import org.springblade.plugin.email.entity.EmailOutbox;
import org.springblade.plugin.email.service.IEmailOutboxService;
import org.springblade.plugin.email.vo.EmailOutboxVO;
import org.springblade.plugin.email.wrapper.EmailOutboxWrapper;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

/**
 * 发件箱 控制器
 *
 * @author Ricky
 * @since 2021-05-12
 */
@RestController
@AllArgsConstructor
@RequestMapping("/outbox")
@Api(value = "发件箱", tags = "发件箱接口")
public class EmailOutboxController extends BladeController {

	private final IEmailOutboxService emailOutboxService;

	/**
	 * 详情
	 */
	@GetMapping("/detail")
	@ApiOperationSupport(order = 1)
	@ApiOperation(value = "详情", notes = "传入emailOutbox")
	public R<EmailOutboxVO> detail(EmailOutbox emailOutbox) {
		EmailOutbox detail = emailOutboxService.getOne(Condition.getQueryWrapper(emailOutbox));
		return R.data(EmailOutboxWrapper.build().entityVO(detail));
	}

	/**
	 * 分页 发件箱
	 */
	@GetMapping("/list")
	@ApiOperationSupport(order = 2)
	@ApiOperation(value = "分页", notes = "传入emailOutbox")
	public R<IPage<EmailOutboxVO>> list(EmailOutbox emailOutbox, Query query) {
		IPage<EmailOutbox> pages = emailOutboxService.getEmailOutboxPage(query, emailOutbox);
		return R.data(EmailOutboxWrapper.build().pageVO(pages));
	}


	/**
	 * 自定义分页 发件箱
	 */
	@GetMapping("/page")
	@ApiOperationSupport(order = 3)
	@ApiOperation(value = "分页", notes = "传入emailOutbox")
	public R<IPage<EmailOutboxVO>> page(EmailOutboxVO emailOutbox, Query query) {
		IPage<EmailOutboxVO> pages = emailOutboxService.selectEmailOutboxPage(Condition.getPage(query), emailOutbox);
		return R.data(pages);
	}


	/**
	 * 新增 发件箱
	 */
	@PostMapping("/submitAndSend")
	@ApiOperationSupport(order = 6)
	@ApiOperation(value = "新增或修改", notes = "传入emailOutbox")
	public R submit(@Valid @RequestBody EmailOutbox emailOutbox) {
		return R.status(emailOutboxService.submitAndSend(emailOutbox));
	}


	/**
	 * 删除 发件箱
	 */
	@PostMapping("/remove")
	@ApiOperationSupport(order = 7)
	@ApiOperation(value = "逻辑删除", notes = "传入ids")
	public R remove(@ApiParam(value = "主键集合", required = true) @RequestParam String ids) {
		return R.status(emailOutboxService.deleteLogic(Func.toLongList(ids)));
	}


	/**
	 * 调试发送邮件
	 */
	@PostMapping("/sendMsg")
	@ApiOperationSupport(order = 8)
	@ApiOperation(value = "调试发送邮件", notes = "传入id")
	public R sendMsg(@ApiParam(value = "邮箱配置Id", required = true) @RequestParam Long id, @ApiParam(value = "收件人", required = true) @RequestParam String toUser) {
		return R.status(emailOutboxService.sendMsg(id, toUser));
	}
}
