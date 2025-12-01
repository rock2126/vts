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

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import com.github.xiaoymin.knife4j.annotations.ApiOperationSupport;
import lombok.AllArgsConstructor;
import javax.validation.Valid;

import org.springblade.core.secure.BladeUser;
import org.springblade.core.mp.support.Condition;
import org.springblade.core.mp.support.Query;
import org.springblade.core.tool.api.R;
import org.springblade.core.tool.utils.Func;
import org.springframework.web.bind.annotation.*;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import org.trade.market.entity.SymbolKlineEntity;
import org.trade.market.vo.SymbolKlineVO;
import org.trade.market.excel.SymbolKlineExcel;
import org.trade.market.wrapper.SymbolKlineWrapper;
import org.trade.market.service.ISymbolKlineService;
import org.springblade.core.boot.ctrl.BladeController;
import org.springblade.core.tool.utils.DateUtil;
import org.springblade.core.excel.util.ExcelUtil;
import org.springblade.core.tool.constant.BladeConstant;
import springfox.documentation.annotations.ApiIgnore;
import java.util.Map;
import java.util.List;
import javax.servlet.http.HttpServletResponse;

/**
 * 产品K线数据 控制器
 *
 * @author wynn
 * @since 2025-05-15
 */
@RestController
@AllArgsConstructor
@RequestMapping("market/symbolKline")
@Api(value = "产品K线数据", tags = "产品K线数据接口")
public class SymbolKlineController extends BladeController {

	private final ISymbolKlineService symbolKlineService;

	/**
	 * 产品K线数据 详情
	 */
	@GetMapping("/detail")
	@ApiOperationSupport(order = 1)
	@ApiOperation(value = "详情", notes = "传入symbolKline")
	public R<SymbolKlineVO> detail(SymbolKlineEntity symbolKline) {
		SymbolKlineEntity detail = symbolKlineService.getOne(Condition.getQueryWrapper(symbolKline));
		return R.data(SymbolKlineWrapper.build().entityVO(detail));
	}
	/**
	 * 产品K线数据 分页
	 */
	@GetMapping("/list")
	@ApiOperationSupport(order = 2)
	@ApiOperation(value = "分页", notes = "传入symbolKline")
	public R<IPage<SymbolKlineVO>> list(@ApiIgnore @RequestParam Map<String, Object> symbolKline, Query query) {
		IPage<SymbolKlineEntity> pages = symbolKlineService.page(Condition.getPage(query), Condition.getQueryWrapper(symbolKline, SymbolKlineEntity.class));
		return R.data(SymbolKlineWrapper.build().pageVO(pages));
	}

	/**
	 * 产品K线数据 自定义分页
	 */
	@GetMapping("/page")
	@ApiOperationSupport(order = 3)
	@ApiOperation(value = "分页", notes = "传入symbolKline")
	public R<IPage<SymbolKlineVO>> page(SymbolKlineVO symbolKline, Query query) {
		IPage<SymbolKlineVO> pages = symbolKlineService.selectSymbolKlinePage(Condition.getPage(query), symbolKline);
		return R.data(pages);
	}

	/**
	 * 产品K线数据 新增
	 */
	@PostMapping("/save")
	@ApiOperationSupport(order = 4)
	@ApiOperation(value = "新增", notes = "传入symbolKline")
	public R save(@Valid @RequestBody SymbolKlineEntity symbolKline) {
		return R.status(symbolKlineService.save(symbolKline));
	}

	/**
	 * 产品K线数据 修改
	 */
	@PostMapping("/update")
	@ApiOperationSupport(order = 5)
	@ApiOperation(value = "修改", notes = "传入symbolKline")
	public R update(@Valid @RequestBody SymbolKlineEntity symbolKline) {
		return R.status(symbolKlineService.updateById(symbolKline));
	}

	/**
	 * 产品K线数据 新增或修改
	 */
	@PostMapping("/submit")
	@ApiOperationSupport(order = 6)
	@ApiOperation(value = "新增或修改", notes = "传入symbolKline")
	public R submit(@Valid @RequestBody SymbolKlineEntity symbolKline) {
		return R.status(symbolKlineService.saveOrUpdate(symbolKline));
	}

	/**
	 * 产品K线数据 删除
	 */
	@PostMapping("/remove")
	@ApiOperationSupport(order = 7)
	@ApiOperation(value = "删除", notes = "传入ids")
	public R remove(@ApiParam(value = "主键集合", required = true) @RequestParam String ids) {
		return R.status(symbolKlineService.removeByIds(Func.toLongList(ids)));
	}


	/**
	 * 导出数据
	 */
	@GetMapping("/export-symbolKline")
	@ApiOperationSupport(order = 9)
	@ApiOperation(value = "导出数据", notes = "传入symbolKline")
	public void exportSymbolKline(@ApiIgnore @RequestParam Map<String, Object> symbolKline, BladeUser bladeUser, HttpServletResponse response) {
		QueryWrapper<SymbolKlineEntity> queryWrapper = Condition.getQueryWrapper(symbolKline, SymbolKlineEntity.class);
		//if (!AuthUtil.isAdministrator()) {
		//	queryWrapper.lambda().eq(SymbolKline::getTenantId, bladeUser.getTenantId());
		//}
//		queryWrapper.lambda().eq(SymbolKlineEntity::getIsDeleted, BladeConstant.DB_NOT_DELETED);
		List<SymbolKlineExcel> list = symbolKlineService.exportSymbolKline(queryWrapper);
		ExcelUtil.export(response, "产品K线数据数据" + DateUtil.time(), "产品K线数据数据表", list, SymbolKlineExcel.class);
	}

}
