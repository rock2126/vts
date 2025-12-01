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
import org.trade.core.entity.AccountGroupSymbolsEntity;
import org.trade.core.service.IAccountGroupSymbolsService;
import org.trade.core.vo.AccountGroupSymbolsVO;
import org.trade.core.wrapper.AccountGroupSymbolsWrapper;
import springfox.documentation.annotations.ApiIgnore;

import javax.validation.Valid;
import java.util.Map;

/**
 * 交易账户组关联产品 控制器
 *
 * @author trade
 * @since 2024-04-25
 */
@RestController
@AllArgsConstructor
@RequestMapping("trade/accountGroupSymbols")
@Api(value = "交易账户组关联产品", tags = "交易账户组关联产品接口")
@PreAuth(RoleConstant.HAS_ROLE_ADMIN)
public class AccountGroupSymbolsController extends BladeController {

	private final IAccountGroupSymbolsService accountGroupSymbolsService;

	/**
	 * 交易账户组关联产品 详情
	 */
	@GetMapping("/detail")
	@ApiOperationSupport(order = 1)
	@ApiOperation(value = "详情", notes = "传入accountGroupSymbols")
	public R<AccountGroupSymbolsVO> detail(AccountGroupSymbolsEntity accountGroupSymbols) {
		AccountGroupSymbolsEntity detail = accountGroupSymbolsService.getOne(Condition.getQueryWrapper(accountGroupSymbols));
		return R.data(AccountGroupSymbolsWrapper.build().entityVO(detail));
	}
	/**
	 * 交易账户组关联产品 分页
	 */
	@GetMapping("/list")
	@ApiOperationSupport(order = 2)
	@ApiOperation(value = "分页", notes = "传入accountGroupSymbols")
	public R<IPage<AccountGroupSymbolsVO>> list(@ApiIgnore @RequestParam Map<String, Object> accountGroupSymbols, Query query) {
		IPage<AccountGroupSymbolsEntity> pages = accountGroupSymbolsService.page(Condition.getPage(query), Condition.getQueryWrapper(accountGroupSymbols, AccountGroupSymbolsEntity.class));
		return R.data(AccountGroupSymbolsWrapper.build().pageVO(pages));
	}

	/**
	 * 交易账户组关联产品 自定义分页
	 */
	@GetMapping("/page")
	@ApiOperationSupport(order = 3)
	@ApiOperation(value = "分页", notes = "传入accountGroupSymbols")
	public R<IPage<AccountGroupSymbolsVO>> page(AccountGroupSymbolsVO accountGroupSymbols, Query query) {
		IPage<AccountGroupSymbolsVO> pages = accountGroupSymbolsService.selectAccountGroupSymbolsPage(Condition.getPage(query), accountGroupSymbols);
		return R.data(pages);
	}

	/**
	 * 交易账户组关联产品 新增
	 */
	@PostMapping("/save")
	@ApiOperationSupport(order = 4)
	@ApiOperation(value = "新增", notes = "传入accountGroupSymbols")
	public R save(@Valid @RequestBody AccountGroupSymbolsEntity accountGroupSymbols) {
		return R.status(accountGroupSymbolsService.save(accountGroupSymbols));
	}

	/**
	 * 交易账户组关联产品 修改
	 */
	@PostMapping("/update")
	@ApiOperationSupport(order = 5)
	@ApiOperation(value = "修改", notes = "传入accountGroupSymbols")
	public R update(@Valid @RequestBody AccountGroupSymbolsEntity accountGroupSymbols) {
		return R.status(accountGroupSymbolsService.updateById(accountGroupSymbols));
	}

	/**
	 * 交易账户组关联产品 新增或修改
	 */
	@PostMapping("/submit")
	@ApiOperationSupport(order = 6)
	@ApiOperation(value = "新增或修改", notes = "传入accountGroupSymbols")
	public R submit(@Valid @RequestBody AccountGroupSymbolsEntity accountGroupSymbols) {
		return R.status(accountGroupSymbolsService.saveOrUpdate(accountGroupSymbols));
	}

	/**
	 * 交易账户组关联产品 删除
	 */
	@PostMapping("/remove")
	@ApiOperationSupport(order = 7)
	@ApiOperation(value = "删除", notes = "传入ids")
	public R remove(@ApiParam(value = "主键集合", required = true) @RequestParam String ids) {
		return R.status(accountGroupSymbolsService.removeByIds(Func.toLongList(ids)));
	}

}
