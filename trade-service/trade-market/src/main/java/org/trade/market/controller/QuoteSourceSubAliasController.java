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
package org.trade.market.controller;

import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import com.github.xiaoymin.knife4j.annotations.ApiOperationSupport;
import lombok.AllArgsConstructor;
import jakarta.validation.Valid;

import org.springblade.core.secure.BladeUser;
import org.springblade.core.mp.support.Condition;
import org.springblade.core.mp.support.Query;
import org.springblade.core.secure.annotation.PreAuth;
import org.springblade.core.tool.api.R;
import org.springblade.core.tool.constant.RoleConstant;
import org.springblade.core.tool.utils.Func;
import org.springframework.web.bind.annotation.*;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import org.trade.market.entity.QuoteSourceSubAliasEntity;
import org.trade.market.vo.QuoteSourceSubAliasVO;
import org.trade.market.excel.QuoteSourceSubAliasExcel;
import org.trade.market.wrapper.QuoteSourceSubAliasWrapper;
import org.trade.market.service.IQuoteSourceSubAliasService;
import org.springblade.core.boot.ctrl.BladeController;
import org.springblade.core.tool.utils.DateUtil;
import org.springblade.core.excel.util.ExcelUtil;
import springfox.documentation.annotations.ApiIgnore;
import java.util.Map;
import java.util.List;
import jakarta.servlet.http.HttpServletResponse;

/**
 * 行情源订阅别名 控制器
 *
 * @author BladeX
 * @since 2025-04-01
 */
@RestController
@AllArgsConstructor
@RequestMapping("market/quoteSourceSubAlias")
@Tag(name = "行情源订阅别名接口")
@PreAuth(RoleConstant.HAS_ROLE_ADMIN)
public class QuoteSourceSubAliasController extends BladeController {

	private final IQuoteSourceSubAliasService quoteSourceSubAliasService;

	/**
	 * 行情源订阅别名 详情
	 */
	@GetMapping("/detail")
	@ApiOperationSupport(order = 1)
	@Operation(summary = "详情", description = "传入quoteSourceSubAlias")
	public R<QuoteSourceSubAliasVO> detail(QuoteSourceSubAliasEntity quoteSourceSubAlias) {
		QuoteSourceSubAliasEntity detail = quoteSourceSubAliasService.getOne(Condition.getQueryWrapper(quoteSourceSubAlias));
		return R.data(QuoteSourceSubAliasWrapper.build().entityVO(detail));
	}
	/**
	 * 行情源订阅别名 分页
	 */
	@GetMapping("/list")
	@ApiOperationSupport(order = 2)
	@Operation(summary = "分页", description = "传入quoteSourceSubAlias")
	public R<IPage<QuoteSourceSubAliasVO>> list(@ApiIgnore @RequestParam Map<String, Object> quoteSourceSubAlias, Query query) {
		IPage<QuoteSourceSubAliasEntity> pages = quoteSourceSubAliasService.page(Condition.getPage(query), Condition.getQueryWrapper(quoteSourceSubAlias, QuoteSourceSubAliasEntity.class));
		return R.data(QuoteSourceSubAliasWrapper.build().pageVO(pages));
	}

	/**
	 * 行情源订阅别名 自定义分页
	 */
	@GetMapping("/page")
	@ApiOperationSupport(order = 3)
	@Operation(summary = "分页", description = "传入quoteSourceSubAlias")
	public R<IPage<QuoteSourceSubAliasVO>> page(QuoteSourceSubAliasVO quoteSourceSubAlias, Query query) {
		IPage<QuoteSourceSubAliasVO> pages = quoteSourceSubAliasService.selectQuoteSourceSubAliasPage(Condition.getPage(query), quoteSourceSubAlias);
		return R.data(pages);
	}

	/**
	 * 行情源订阅别名 新增
	 */
	@PostMapping("/save")
	@ApiOperationSupport(order = 4)
	@Operation(summary = "新增", description = "传入quoteSourceSubAlias")
	public R save(@Valid @RequestBody QuoteSourceSubAliasEntity quoteSourceSubAlias) {
		return R.status(quoteSourceSubAliasService.save(quoteSourceSubAlias));
	}

	/**
	 * 行情源订阅别名 修改
	 */
	@PostMapping("/update")
	@ApiOperationSupport(order = 5)
	@Operation(summary = "修改", description = "传入quoteSourceSubAlias")
	public R update(@Valid @RequestBody QuoteSourceSubAliasEntity quoteSourceSubAlias) {
		return R.status(quoteSourceSubAliasService.updateById(quoteSourceSubAlias));
	}

	/**
	 * 行情源订阅别名 新增或修改
	 */
	@PostMapping("/submit")
	@ApiOperationSupport(order = 6)
	@Operation(summary = "新增或修改", description = "传入quoteSourceSubAlias")
	public R submit(@Valid @RequestBody QuoteSourceSubAliasEntity quoteSourceSubAlias) {
		return R.status(quoteSourceSubAliasService.saveOrUpdate(quoteSourceSubAlias));
	}

	/**
	 * 行情源订阅别名 删除
	 */
	@PostMapping("/remove")
	@ApiOperationSupport(order = 7)
	@Operation(summary = "删除", description = "传入ids")
	public R remove(@Parameter(description = "主键集合", required = true) @RequestParam String ids) {
		return R.status(quoteSourceSubAliasService.removeByIds(Func.toLongList(ids)));
	}


	/**
	 * 导出数据
	 */
	@GetMapping("/export-quoteSourceSubAlias")
	@ApiOperationSupport(order = 9)
	@Operation(summary = "导出数据", description = "传入quoteSourceSubAlias")
	public void exportQuoteSourceSubAlias(@ApiIgnore @RequestParam Map<String, Object> quoteSourceSubAlias, BladeUser bladeUser, HttpServletResponse response) {
		QueryWrapper<QuoteSourceSubAliasEntity> queryWrapper = Condition.getQueryWrapper(quoteSourceSubAlias, QuoteSourceSubAliasEntity.class);
		//if (!AuthUtil.isAdministrator()) {
		//	queryWrapper.lambda().eq(QuoteSourceSubAlias::getTenantId, bladeUser.getTenantId());
		//}
//		queryWrapper.lambda().eq(QuoteSourceSubAliasEntity::getIsDeleted, BladeConstant.DB_NOT_DELETED);
		List<QuoteSourceSubAliasExcel> list = quoteSourceSubAliasService.exportQuoteSourceSubAlias(queryWrapper);
		ExcelUtil.export(response, "行情源订阅别名数据" + DateUtil.time(), "行情源订阅别名数据表", list, QuoteSourceSubAliasExcel.class);
	}

}
