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
package org.trade.core.api;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.github.xiaoymin.knife4j.annotations.ApiOperationSupport;
import io.jsonwebtoken.lang.Assert;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import lombok.AllArgsConstructor;
import org.springblade.core.boot.ctrl.BladeController;
import org.springblade.core.log.annotation.ApiLog;
import org.springblade.core.mp.support.Condition;
import org.springblade.core.mp.support.Query;
import org.springblade.core.secure.annotation.PreAuth;
import org.springblade.core.tool.api.R;
import org.springblade.core.tool.utils.Func;
import org.springblade.system.feign.IUserSearchClient;
import org.springblade.system.vo.SelectUserAccountVO;
import org.springframework.web.bind.annotation.*;
import org.trade.core.entity.DelayUserEntity;
import org.trade.core.service.IDelayUserService;
import org.trade.core.vo.DelayUserInfoVO;
import org.trade.core.vo.DelayUserVO;
import org.trade.core.wrapper.DelayUserWrapper;
import springfox.documentation.annotations.ApiIgnore;

import java.util.List;
import java.util.Map;

/**
 * 交易延迟用户记录 控制器
 *
 * @author BladeX
 * @since 2025-02-10
 */
@RestController
@AllArgsConstructor
@RequestMapping("coreApi/delayUser")
@Api(value = "交易延迟用户记录", tags = "交易延迟用户记录接口")
public class DelayUserApiController extends BladeController {

	private final IDelayUserService delayUserService;
	private final IUserSearchClient userSearchClient;

	/**
	 * 交易延迟用户记录 自定义分页
	 */
	@GetMapping("/page")
	@ApiOperationSupport(order = 3)
	@PreAuth("hasPermission('core:delayUser:page')")
	@ApiOperation(value = "分页", notes = "传入delayUser")
	public R<IPage<DelayUserInfoVO>> page(String accountEmailPhone, Query query) {
		IPage<DelayUserInfoVO> pages = delayUserService.selectDelayUserPage(Condition.getPage(query), accountEmailPhone);
		return R.data(pages);
	}

	/**
	 * 交易延迟用户记录 新增
	 */
	@ApiLog(value = "交易延迟用户记录-新增")
	@PostMapping("/add")
	@ApiOperationSupport(order = 4)
	@PreAuth("hasPermission('core:delayUser:add')")
	@ApiOperation(value = "新增", notes = "传入delayUser")
	public R add(@ApiParam(value = "用户名/手机/邮箱", required = true) @RequestParam String accountEmailPhone) {
		return R.status(delayUserService.addDelayUser(accountEmailPhone));
	}

	/**
	 * 交易延迟用户记录 删除
	 */
	@ApiLog(value = "交易延迟用户记录-删除")
	@PostMapping("/remove")
	@ApiOperationSupport(order = 7)
	@PreAuth("hasPermission('core:delayUser:remove')")
	@ApiOperation(value = "删除", notes = "传入ids")
	public R remove(@ApiParam(value = "主键集合", required = true) @RequestParam String ids) {
		return R.status(delayUserService.removeDelayUser(ids));
	}

}
