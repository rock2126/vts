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
package org.trade.core.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.github.xiaoymin.knife4j.annotations.ApiOperationSupport;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import lombok.AllArgsConstructor;
import org.springblade.core.boot.ctrl.BladeController;
import org.springblade.core.mp.support.Condition;
import org.springblade.core.mp.support.Query;
import org.springblade.core.secure.annotation.PreAuth;
import org.springblade.core.tool.api.R;
import org.springblade.core.tool.constant.RoleConstant;
import org.springblade.core.tool.utils.Func;
import org.springframework.web.bind.annotation.*;
import org.trade.core.entity.AccountEntity;
import org.trade.core.service.IAccountService;
import org.trade.core.vo.AccountVO;
import org.trade.core.wrapper.AccountWrapper;
import springfox.documentation.annotations.ApiIgnore;

import javax.validation.Valid;
import java.util.Map;

/**
 * 交易账户 控制器
 *
 * @author trade
 * @since 2024-04-24
 */
@RestController
@AllArgsConstructor
@RequestMapping("trade/account")
@Api(value = "交易账户", tags = "交易账户接口")
@PreAuth(RoleConstant.HAS_ROLE_ADMIN)
public class AccountController extends BladeController {

	private final IAccountService accountService;

	/**
	 * 交易账户 详情
	 */
	@GetMapping("/detail")
	@ApiOperationSupport(order = 1)
	@ApiOperation(value = "详情", notes = "传入account")
	public R<AccountVO> detail(AccountEntity account) {
		AccountEntity detail = accountService.getOne(Condition.getQueryWrapper(account));
		return R.data(AccountWrapper.build().entityVO(detail));
	}
	/**
	 * 交易账户 分页
	 */
	@GetMapping("/list")
	@ApiOperationSupport(order = 2)
	@ApiOperation(value = "分页", notes = "传入account")
	public R<IPage<AccountVO>> list(@ApiIgnore @RequestParam Map<String, Object> account, Query query) {
		IPage<AccountEntity> pages = accountService.page(Condition.getPage(query), Condition.getQueryWrapper(account, AccountEntity.class));
		return R.data(AccountWrapper.build().pageVO(pages));
	}

	/**
	 * 交易账户 自定义分页
	 */
//	@GetMapping("/page")
//	@ApiOperationSupport(order = 3)
//	@ApiOperation(value = "分页", notes = "传入account")
//	public R<IPage<AccountVO>> page(AccountSearchVO accountSearch, Query query) {
//		IPage<AccountVO> pages = accountService.selectAccountPage(Condition.getPage(query), accountSearch);
//		return R.data(pages);
//	}

	/**
	 * 交易账户 新增
	 */
	@PostMapping("/save")
	@ApiOperationSupport(order = 4)
	@ApiOperation(value = "新增", notes = "传入account")
	public R save(@Valid @RequestBody AccountEntity account) {
		return R.status(accountService.save(account));
	}

	/**
	 * 交易账户 修改
	 */
	@PostMapping("/update")
	@ApiOperationSupport(order = 5)
	@ApiOperation(value = "修改", notes = "传入account")
	public R update(@Valid @RequestBody AccountEntity account) {
		return R.status(accountService.updateById(account));
	}

	/**
	 * 交易账户 新增或修改
	 */
	@PostMapping("/submit")
	@ApiOperationSupport(order = 6)
	@ApiOperation(value = "新增或修改", notes = "传入account")
	public R submit(@Valid @RequestBody AccountEntity account) {
		return R.status(accountService.saveOrUpdate(account));
	}

	/**
	 * 交易账户 删除
	 */
	@PostMapping("/remove")
	@ApiOperationSupport(order = 7)
	@ApiOperation(value = "删除", notes = "传入ids")
	public R remove(@ApiParam(value = "主键集合", required = true) @RequestParam String ids) {
		return R.status(accountService.removeByIds(Func.toLongList(ids)));
	}

}
