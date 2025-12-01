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

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.github.xiaoymin.knife4j.annotations.ApiOperationSupport;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import lombok.AllArgsConstructor;
import org.springblade.core.boot.ctrl.BladeController;
import org.springblade.core.mp.support.Condition;
import org.springblade.core.mp.support.Query;
import org.springblade.core.secure.BladeUser;
import org.springblade.core.secure.annotation.PreAuth;
import org.springblade.core.tool.api.R;
import org.springblade.core.tool.constant.RoleConstant;
import org.springblade.core.tool.utils.Func;
import org.springframework.web.bind.annotation.*;
import org.trade.core.entity.SymbolGroupEntity;
import org.trade.core.service.ISymbolGroupService;
import org.trade.core.vo.SymbolGroupVO;
import org.trade.core.wrapper.SymbolGroupWrapper;
import springfox.documentation.annotations.ApiIgnore;

import javax.validation.Valid;
import java.util.List;
import java.util.Map;

/**
 * 交易品种组 控制器
 *
 * @author trade
 * @since 2024-04-24
 */
@RestController
@AllArgsConstructor
@RequestMapping("trade/symbolGroup")
@Api(value = "交易品种组", tags = "交易品种组接口")
@PreAuth(RoleConstant.HAS_ROLE_ADMIN)
public class SymbolGroupController extends BladeController {

	private final ISymbolGroupService symbolGroupService;

	/**
	 * 交易品种组 详情
	 */
	@GetMapping("/detail")
	@ApiOperationSupport(order = 1)
	@ApiOperation(value = "详情", notes = "传入symbolGroup")
	public R<SymbolGroupVO> detail(SymbolGroupEntity symbolGroup) {
		SymbolGroupEntity detail = symbolGroupService.getOne(Condition.getQueryWrapper(symbolGroup));
		return R.data(SymbolGroupWrapper.build().entityVO(detail));
	}
	/**
	 * 交易品种组 树列表
	 */
	@GetMapping("/list")
	@ApiOperationSupport(order = 2)
	@ApiOperation(value = "分页", notes = "传入symbolGroup")
	public R<List<SymbolGroupVO>> list(@ApiIgnore @RequestParam Map<String, Object> symbolGroup, BladeUser bladeUser) {
		QueryWrapper<SymbolGroupEntity> queryWrapper = Condition.getQueryWrapper(symbolGroup, SymbolGroupEntity.class);
		List<SymbolGroupEntity> list = symbolGroupService.list(queryWrapper);
		return R.data(SymbolGroupWrapper.build().treeNodeVO(list));
	}

	/**
	 * 交易品种组 自定义分页
	 */
	@GetMapping("/page")
	@ApiOperationSupport(order = 3)
	@ApiOperation(value = "分页", notes = "传入symbolGroup")
	public R<IPage<SymbolGroupVO>> page(SymbolGroupVO symbolGroup, Query query) {
		IPage<SymbolGroupVO> pages = symbolGroupService.selectSymbolGroupPage(Condition.getPage(query), symbolGroup);
		return R.data(pages);
	}

	/**
	 * 交易品种组 新增
	 */
	@PostMapping("/save")
	@ApiOperationSupport(order = 4)
	@ApiOperation(value = "新增", notes = "传入symbolGroup")
	public R save(@Valid @RequestBody SymbolGroupEntity symbolGroup) {
		return R.status(symbolGroupService.save(symbolGroup));
	}

	/**
	 * 交易品种组 修改
	 */
	@PostMapping("/update")
	@ApiOperationSupport(order = 5)
	@ApiOperation(value = "修改", notes = "传入symbolGroup")
	public R update(@Valid @RequestBody SymbolGroupEntity symbolGroup) {
		return R.status(symbolGroupService.updateById(symbolGroup));
	}

	/**
	 * 交易品种组 新增或修改
	 */
	@PostMapping("/submit")
	@ApiOperationSupport(order = 6)
	@ApiOperation(value = "新增或修改", notes = "传入symbolGroup")
	public R submit(@Valid @RequestBody SymbolGroupEntity symbolGroup) {
		return R.status(symbolGroupService.saveOrUpdate(symbolGroup));
	}

	/**
	 * 交易品种组 删除
	 */
	@PostMapping("/remove")
	@ApiOperationSupport(order = 7)
	@ApiOperation(value = "删除", notes = "传入ids")
	public R remove(@ApiParam(value = "主键集合", required = true) @RequestParam String ids) {
		return R.status(symbolGroupService.removeByIds(Func.toLongList(ids)));
	}

	/**
	 * 交易品种组 树形结构
	 */
	@GetMapping("/tree")
	@ApiOperationSupport(order = 8)
	@ApiOperation(value = "树形结构", notes = "树形结构")
	public R<List<SymbolGroupVO>> tree(String tenantId, BladeUser bladeUser) {
		List<SymbolGroupVO> tree = symbolGroupService.tree();
		return R.data(tree);
	}

}
