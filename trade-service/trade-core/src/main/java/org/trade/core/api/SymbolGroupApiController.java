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

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.github.xiaoymin.knife4j.annotations.ApiOperationSupport;
import io.jsonwebtoken.lang.Assert;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import lombok.AllArgsConstructor;
import org.springblade.common.utils.I18nUtil;
import org.springblade.core.boot.ctrl.BladeController;
import org.springblade.core.log.annotation.ApiLog;
import org.springblade.core.secure.annotation.PreAuth;
import org.springblade.core.tool.api.R;
import org.springframework.web.bind.annotation.*;
import org.trade.core.entity.SymbolGroupEntity;
import org.trade.core.entity.SymbolsEntity;
import org.trade.core.service.ISymbolGroupService;
import org.trade.core.service.ISymbolsService;
import org.trade.core.vo.SymbolGroupVO;

import javax.validation.Valid;
import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * 交易品种组 控制器
 *
 * @author trade
 * @since 2024-04-24
 */
@RestController
@AllArgsConstructor
@RequestMapping("coreApi/symbolGroup")
@Api(value = "交易品种组", tags = "交易品种组接口")
public class SymbolGroupApiController extends BladeController {

	private final ISymbolGroupService symbolGroupService;
	private final ISymbolsService symbolsService;

	/**
	 * 交易品种组 树形结构
	 */
	@GetMapping("/tree")
	@ApiOperationSupport(order = 10)
	@PreAuth("hasPermission('core:symbols:tree')")
	@ApiOperation(value = "交易品种组-树形结构", notes = "树形结构")
	public R<List<SymbolGroupVO>> tree() {
		List<SymbolGroupVO> tree = symbolGroupService.tree();
		return R.data(tree);
	}

	/**
	 * 交易品种组 新增或修改
	 */
	@ApiLog(value = "交易品种组-新增或修改")
	@PostMapping("/submit")
	@ApiOperationSupport(order = 20)
	@PreAuth("hasPermission('core:symbols:submit')")
	@ApiOperation(value = "交易品种组-新增或修改", notes = "传入symbolGroup")
	public R submit(@Valid @RequestBody SymbolGroupEntity symbolGroup) {
		// 交易品种组名重复校验
		QueryWrapper<SymbolGroupEntity> queryWrapper = new QueryWrapper<>();
		if (symbolGroup.getId() != null) queryWrapper.ne("id", symbolGroup.getId());
		queryWrapper.eq("parent_id", symbolGroup.getParentId() == null ? 0L : symbolGroup.getParentId());
		queryWrapper.eq("group_name", symbolGroup.getGroupName());
		long count = symbolGroupService.count(queryWrapper);
		Assert.isTrue(count == 0, I18nUtil.language("core.symbol_group_name_repeat"));

		// 交易品种组最大层级限制（10级）
		if (symbolGroup.getParentId() != null && symbolGroup.getParentId().equals(0L)) {
			long parentId = symbolGroup.getParentId();
			for (int i = 0; i < 10; i++) {
				SymbolGroupEntity parent = symbolGroupService.getById(parentId);
				if (parent == null || parent.getParentId().equals(0L)) break;
				else parentId = parent.getParentId();
				if (i == 9) Assert.isTrue(true, "交易品种组层级最大不能超过10层");
			}
		}
		return R.status(symbolGroupService.saveOrUpdate(symbolGroup));
	}

	/**
	 * 交易品种组 删除
	 */
	@ApiLog(value = "交易品种组-删除")
	@PostMapping("/remove")
	@ApiOperationSupport(order = 30)
	@PreAuth("hasPermission('core:symbols:remove')")
	@ApiOperation(value = "交易品种组-删除", notes = "传入id")
	public R remove(@ApiParam(value = "主键id", required = true) @NotNull(message = "{param.not_null}") @RequestParam Long id) {

		QueryWrapper<SymbolsEntity> symbolsQW = new QueryWrapper<>();
		symbolsQW.eq("symbol_group_id", id);
		symbolsQW.eq("is_deleted", 0);
		long symbolsCount = symbolsService.count(symbolsQW);
		if (symbolsCount > 0)
			return R.fail(I18nUtil.language("core.before_delete_folder_symbol"));

		QueryWrapper<SymbolGroupEntity> symbolGroupQW = new QueryWrapper<>();
		symbolGroupQW.eq("parent_id", id);
		long symbolGroupCount = symbolGroupService.count(symbolGroupQW);
		if (symbolGroupCount > 0)
			return R.fail(I18nUtil.language("core.before_delete_folder"));

		return R.status(symbolGroupService.removeById(id));
	}

}
