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
import org.springblade.plugin.email.entity.EmailInbox;
import org.springblade.plugin.email.service.IEmailInboxService;
import org.springblade.plugin.email.vo.EmailInboxVO;
import org.springblade.plugin.email.wrapper.EmailInboxWrapper;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

/**
 * 收件箱 控制器
 *
 * @author Ricky
 * @since 2021-05-12
 */
@RestController
@AllArgsConstructor
@RequestMapping("/inbox")
@Api(value = "收件箱", tags = "收件箱接口")
public class EmailInboxController extends BladeController {

	private final IEmailInboxService emailInboxService;

	/**
	 * 详情
	 */
	@GetMapping("/detail")
	@ApiOperationSupport(order = 1)
	@ApiOperation(value = "详情", notes = "传入emailInbox")
	public R<EmailInboxVO> detail(EmailInbox emailInbox) {
		EmailInbox detail = emailInboxService.getOne(Condition.getQueryWrapper(emailInbox));
		return R.data(EmailInboxWrapper.build().entityVO(detail));
	}

	/**
	 * 分页 收件箱
	 */
	@GetMapping("/list")
	@ApiOperationSupport(order = 2)
	@ApiOperation(value = "分页", notes = "传入emailInbox")
	public R<IPage<EmailInboxVO>> list(EmailInbox emailInbox, Query query) {
		IPage<EmailInbox> pages = emailInboxService.getEmailInboxPage(query, emailInbox);
		return R.data(EmailInboxWrapper.build().pageVO(pages));
	}


	/**
	 * 自定义分页 收件箱
	 */
	@GetMapping("/page")
	@ApiOperationSupport(order = 3)
	@ApiOperation(value = "分页", notes = "传入emailInbox")
	public R<IPage<EmailInboxVO>> page(EmailInboxVO emailInbox, Query query) {
		IPage<EmailInboxVO> pages = emailInboxService.selectEmailInboxPage(Condition.getPage(query), emailInbox);
		return R.data(pages);
	}

	/**
	 * 新增 收件箱
	 */
	@PostMapping("/save")
	@ApiOperationSupport(order = 4)
	@ApiOperation(value = "新增", notes = "传入emailInbox")
	public R save(@Valid @RequestBody EmailInbox emailInbox) {
		return R.status(emailInboxService.save(emailInbox));
	}

	/**
	 * 修改 收件箱
	 */
	@PostMapping("/update")
	@ApiOperationSupport(order = 5)
	@ApiOperation(value = "修改", notes = "传入emailInbox")
	public R update(@Valid @RequestBody EmailInbox emailInbox) {
		return R.status(emailInboxService.updateById(emailInbox));
	}

	/**
	 * 新增或修改 收件箱
	 */
	@PostMapping("/submit")
	@ApiOperationSupport(order = 6)
	@ApiOperation(value = "新增或修改", notes = "传入emailInbox")
	public R submit(@Valid @RequestBody EmailInbox emailInbox) {
		return R.status(emailInboxService.saveOrUpdate(emailInbox));
	}


	/**
	 * 删除 收件箱
	 */
	@PostMapping("/remove")
	@ApiOperationSupport(order = 7)
	@ApiOperation(value = "逻辑删除", notes = "传入ids")
	public R remove(@ApiParam(value = "主键集合", required = true) @RequestParam String ids) {
		return R.status(emailInboxService.deleteLogic(Func.toLongList(ids)));
	}


}
