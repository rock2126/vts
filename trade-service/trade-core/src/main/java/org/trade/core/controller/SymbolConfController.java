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
import org.trade.core.entity.SymbolConfEntity;
import org.trade.core.service.ISymbolConfService;
import org.trade.core.vo.SymbolConfVO;
import org.trade.core.wrapper.SymbolConfWrapper;
import springfox.documentation.annotations.ApiIgnore;

import javax.validation.Valid;
import java.util.Map;

/**
 * 交易品种配置 控制器
 *
 * @author trade
 * @since 2024-04-26
 */
@RestController
@AllArgsConstructor
@RequestMapping("trade/symbolConf")
@Api(value = "交易品种配置", tags = "交易品种配置接口")
@PreAuth(RoleConstant.HAS_ROLE_ADMIN)
public class SymbolConfController extends BladeController {

	private final ISymbolConfService symbolConfService;

	/**
	 * 交易品种配置 详情
	 */
	@GetMapping("/detail")
	@ApiOperationSupport(order = 1)
	@ApiOperation(value = "详情", notes = "传入symbolConf")
	public R<SymbolConfVO> detail(SymbolConfEntity symbolConf) {
		SymbolConfEntity detail = symbolConfService.getOne(Condition.getQueryWrapper(symbolConf));
		return R.data(SymbolConfWrapper.build().entityVO(detail));
	}
	/**
	 * 交易品种配置 分页
	 */
	@GetMapping("/list")
	@ApiOperationSupport(order = 2)
	@ApiOperation(value = "分页", notes = "传入symbolConf")
	public R<IPage<SymbolConfVO>> list(@ApiIgnore @RequestParam Map<String, Object> symbolConf, Query query) {
		IPage<SymbolConfEntity> pages = symbolConfService.page(Condition.getPage(query), Condition.getQueryWrapper(symbolConf, SymbolConfEntity.class));
		return R.data(SymbolConfWrapper.build().pageVO(pages));
	}

	/**
	 * 交易品种配置 自定义分页
	 */
	@GetMapping("/page")
	@ApiOperationSupport(order = 3)
	@ApiOperation(value = "分页", notes = "传入symbolConf")
	public R<IPage<SymbolConfVO>> page(SymbolConfVO symbolConf, Query query) {
		IPage<SymbolConfVO> pages = symbolConfService.selectSymbolConfPage(Condition.getPage(query), symbolConf);
		return R.data(pages);
	}

	/**
	 * 交易品种配置 新增
	 */
	@PostMapping("/save")
	@ApiOperationSupport(order = 4)
	@ApiOperation(value = "新增", notes = "传入symbolConf")
	public R save(@Valid @RequestBody SymbolConfEntity symbolConf) {
		return R.status(symbolConfService.save(symbolConf));
	}

	/**
	 * 交易品种配置 修改
	 */
	@PostMapping("/update")
	@ApiOperationSupport(order = 5)
	@ApiOperation(value = "修改", notes = "传入symbolConf")
	public R update(@Valid @RequestBody SymbolConfEntity symbolConf) {
		return R.status(symbolConfService.updateById(symbolConf));
	}

	/**
	 * 交易品种配置 新增或修改
	 */
	@PostMapping("/submit")
	@ApiOperationSupport(order = 6)
	@ApiOperation(value = "新增或修改", notes = "传入symbolConf")
	public R submit(@Valid @RequestBody SymbolConfEntity symbolConf) {
		return R.status(symbolConfService.saveOrUpdate(symbolConf));
	}

	/**
	 * 交易品种配置 删除
	 */
	@PostMapping("/remove")
	@ApiOperationSupport(order = 7)
	@ApiOperation(value = "删除", notes = "传入ids")
	public R remove(@ApiParam(value = "主键集合", required = true) @RequestParam String ids) {
		return R.status(symbolConfService.removeByIds(Func.toLongList(ids)));
	}

}
