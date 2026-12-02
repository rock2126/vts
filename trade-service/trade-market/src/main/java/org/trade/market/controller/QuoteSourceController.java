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
import org.trade.market.entity.QuoteSourceEntity;
import org.trade.market.vo.QuoteSourceVO;
import org.trade.market.excel.QuoteSourceExcel;
import org.trade.market.wrapper.QuoteSourceWrapper;
import org.trade.market.service.IQuoteSourceService;
import org.springblade.core.boot.ctrl.BladeController;
import org.springblade.core.tool.utils.DateUtil;
import org.springblade.core.excel.util.ExcelUtil;
import springfox.documentation.annotations.ApiIgnore;
import java.util.Map;
import java.util.List;
import jakarta.servlet.http.HttpServletResponse;

/**
 * 行情源配置 控制器
 *
 * @author BladeX
 * @since 2025-03-31
 */
@RestController
@AllArgsConstructor
@RequestMapping("market/quoteSource")
@Tag(name = "行情源配置接口")
@PreAuth(RoleConstant.HAS_ROLE_ADMIN)
public class QuoteSourceController extends BladeController {

	private final IQuoteSourceService quoteSourceService;

	/**
	 * 行情源配置 详情
	 */
	@GetMapping("/detail")
	@ApiOperationSupport(order = 1)
	@Operation(summary = "详情", description = "传入quoteSource")
	public R<QuoteSourceVO> detail(QuoteSourceEntity quoteSource) {
		QuoteSourceEntity detail = quoteSourceService.getOne(Condition.getQueryWrapper(quoteSource));
		return R.data(QuoteSourceWrapper.build().entityVO(detail));
	}
	/**
	 * 行情源配置 分页
	 */
	@GetMapping("/list")
	@ApiOperationSupport(order = 2)
	@Operation(summary = "分页", description = "传入quoteSource")
	public R<IPage<QuoteSourceVO>> list(@ApiIgnore @RequestParam Map<String, Object> quoteSource, Query query) {
		QueryWrapper<QuoteSourceEntity> queryWrapper = Condition.getQueryWrapper(quoteSource, QuoteSourceEntity.class);
		queryWrapper.orderByAsc("sort");
		IPage<QuoteSourceEntity> pages = quoteSourceService.page(Condition.getPage(query), queryWrapper);
		return R.data(QuoteSourceWrapper.build().pageVO(pages));
	}

	/**
	 * 行情源配置 自定义分页
	 */
	@GetMapping("/page")
	@ApiOperationSupport(order = 3)
	@Operation(summary = "分页", description = "传入quoteSource")
	public R<IPage<QuoteSourceVO>> page(QuoteSourceVO quoteSource, Query query) {
		IPage<QuoteSourceVO> pages = quoteSourceService.selectQuoteSourcePage(Condition.getPage(query), quoteSource);
		return R.data(pages);
	}

	/**
	 * 行情源配置 新增
	 */
	@PostMapping("/save")
	@ApiOperationSupport(order = 4)
	@Operation(summary = "新增", description = "传入quoteSource")
	public R save(@Valid @RequestBody QuoteSourceEntity quoteSource) {
		return R.status(quoteSourceService.save(quoteSource));
	}

	/**
	 * 行情源配置 修改
	 */
	@PostMapping("/update")
	@ApiOperationSupport(order = 5)
	@Operation(summary = "修改", description = "传入quoteSource")
	public R update(@Valid @RequestBody QuoteSourceEntity quoteSource) {
		return R.status(quoteSourceService.updateById(quoteSource));
	}

	/**
	 * 行情源配置 新增或修改
	 */
	@PostMapping("/submit")
	@ApiOperationSupport(order = 6)
	@Operation(summary = "新增或修改", description = "传入quoteSource")
	public R submit(@Valid @RequestBody QuoteSourceEntity quoteSource) {
		return R.status(quoteSourceService.saveOrUpdate(quoteSource));
	}

	/**
	 * 行情源配置 删除
	 */
	@PostMapping("/remove")
	@ApiOperationSupport(order = 7)
	@Operation(summary = "删除", description = "传入ids")
	public R remove(@Parameter(description = "主键集合", required = true) @RequestParam String ids) {
		return R.status(quoteSourceService.removeByIds(Func.toLongList(ids)));
	}


	/**
	 * 导出数据
	 */
	@GetMapping("/export-quoteSource")
	@ApiOperationSupport(order = 9)
	@Operation(summary = "导出数据", description = "传入quoteSource")
	public void exportQuoteSource(@ApiIgnore @RequestParam Map<String, Object> quoteSource, BladeUser bladeUser, HttpServletResponse response) {
		QueryWrapper<QuoteSourceEntity> queryWrapper = Condition.getQueryWrapper(quoteSource, QuoteSourceEntity.class);
		//if (!AuthUtil.isAdministrator()) {
		//	queryWrapper.lambda().eq(QuoteSource::getTenantId, bladeUser.getTenantId());
		//}
//		queryWrapper.lambda().eq(QuoteSourceEntity::getIsDeleted, BladeConstant.DB_NOT_DELETED);
		List<QuoteSourceExcel> list = quoteSourceService.exportQuoteSource(queryWrapper);
		ExcelUtil.export(response, "行情源配置数据" + DateUtil.time(), "行情源配置数据表", list, QuoteSourceExcel.class);
	}

}
