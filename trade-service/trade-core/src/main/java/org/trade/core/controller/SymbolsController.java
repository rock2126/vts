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
import org.trade.core.entity.SymbolsEntity;
import org.trade.core.service.ISymbolsService;
import org.trade.core.vo.SymbolsVO;
import org.trade.core.wrapper.SymbolsWrapper;
import springfox.documentation.annotations.ApiIgnore;

import javax.validation.Valid;
import java.util.Map;

/**
 * 交易品种 控制器
 *
 * @author trade
 * @since 2024-04-24
 */
@RestController
@AllArgsConstructor
@RequestMapping("trade/symbols")
@Api(value = "交易品种", tags = "交易品种接口")
@PreAuth(RoleConstant.HAS_ROLE_ADMIN)
public class SymbolsController extends BladeController {

	private final ISymbolsService symbolsService;

	/**
	 * 交易品种 详情
	 */
	@GetMapping("/detail")
	@ApiOperationSupport(order = 1)
	@ApiOperation(value = "详情", notes = "传入symbols")
	public R<SymbolsVO> detail(SymbolsEntity symbols) {
		SymbolsEntity detail = symbolsService.getOne(Condition.getQueryWrapper(symbols));
		return R.data(SymbolsWrapper.build().entityVO(detail));
	}
	/**
	 * 交易品种 分页
	 */
	@GetMapping("/list")
	@ApiOperationSupport(order = 2)
	@ApiOperation(value = "分页", notes = "传入symbols")
	public R<IPage<SymbolsVO>> list(@ApiIgnore @RequestParam Map<String, Object> symbols, Query query) {
		IPage<SymbolsEntity> pages = symbolsService.page(Condition.getPage(query), Condition.getQueryWrapper(symbols, SymbolsEntity.class));
		return R.data(SymbolsWrapper.build().pageVO(pages));
	}

	/**
	 * 交易品种 新增
	 */
	@PostMapping("/save")
	@ApiOperationSupport(order = 4)
	@ApiOperation(value = "新增", notes = "传入symbols")
	public R save(@Valid @RequestBody SymbolsEntity symbols) {
		return R.status(symbolsService.save(symbols));
	}

	/**
	 * 交易品种 修改
	 */
	@PostMapping("/update")
	@ApiOperationSupport(order = 5)
	@ApiOperation(value = "修改", notes = "传入symbols")
	public R update(@Valid @RequestBody SymbolsEntity symbols) {
		return R.status(symbolsService.updateById(symbols));
	}

	/**
	 * 交易品种 新增或修改
	 */
	@PostMapping("/submit")
	@ApiOperationSupport(order = 6)
	@ApiOperation(value = "新增或修改", notes = "传入symbols")
	public R submit(@Valid @RequestBody SymbolsEntity symbols) {
		return R.status(symbolsService.saveOrUpdate(symbols));
	}

	/**
	 * 交易品种 删除
	 */
	@PostMapping("/remove")
	@ApiOperationSupport(order = 7)
	@ApiOperation(value = "删除", notes = "传入ids")
	public R remove(@ApiParam(value = "主键集合", required = true) @RequestParam String ids) {
		return R.status(symbolsService.removeByIds(Func.toLongList(ids)));
	}

}
