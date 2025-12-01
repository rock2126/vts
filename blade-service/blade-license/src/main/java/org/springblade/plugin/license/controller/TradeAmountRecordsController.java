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
package org.springblade.plugin.license.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import com.github.xiaoymin.knife4j.annotations.ApiOperationSupport;
import lombok.AllArgsConstructor;
import javax.validation.Valid;

import org.springblade.core.mp.support.Condition;
import org.springblade.core.mp.support.Query;
import org.springblade.core.tool.api.R;
import org.springblade.core.tool.utils.Func;
import org.springframework.web.bind.annotation.*;
import com.baomidou.mybatisplus.core.metadata.IPage;
import org.springblade.plugin.license.entity.TradeAmountRecordsEntity;
import org.springblade.plugin.license.vo.TradeAmountRecordsVO;
import org.springblade.plugin.license.wrapper.TradeAmountRecordsWrapper;
import org.springblade.plugin.license.service.ITradeAmountRecordsService;
import org.springblade.core.boot.ctrl.BladeController;
import springfox.documentation.annotations.ApiIgnore;
import java.util.Map;

/**
 * 交易额记录表 控制器
 *
 * @author BladeX
 * @since 2025-02-26
 */
@RestController
@AllArgsConstructor
@RequestMapping("/trade-amount-records")
@Api(value = "交易额记录表", tags = "交易额记录表接口")
public class TradeAmountRecordsController extends BladeController {

	private final ITradeAmountRecordsService tradeAmountRecordsService;

	/**
	 * 交易额记录表 详情
	 */
	@GetMapping("/detail")
	@ApiOperationSupport(order = 1)
	@ApiOperation(value = "详情", notes = "传入tradeAmountRecords")
	public R<TradeAmountRecordsVO> detail(TradeAmountRecordsEntity tradeAmountRecords) {
		TradeAmountRecordsEntity detail = tradeAmountRecordsService.getOne(Condition.getQueryWrapper(tradeAmountRecords));
		return R.data(TradeAmountRecordsWrapper.build().entityVO(detail));
	}
	/**
	 * 交易额记录表 分页
	 */
	@GetMapping("/list")
	@ApiOperationSupport(order = 2)
	@ApiOperation(value = "分页", notes = "传入tradeAmountRecords")
	public R<IPage<TradeAmountRecordsVO>> list(@ApiIgnore @RequestParam Map<String, Object> tradeAmountRecords, Query query) {
		QueryWrapper<TradeAmountRecordsEntity> queryWrapper = Condition.getQueryWrapper(tradeAmountRecords, TradeAmountRecordsEntity.class);
		queryWrapper.orderByAsc("id");
		IPage<TradeAmountRecordsEntity> pages = tradeAmountRecordsService.page(Condition.getPage(query), queryWrapper);
		return R.data(TradeAmountRecordsWrapper.build().pageVO(pages));
	}

	/**
	 * 交易额记录表 自定义分页
	 */
	@GetMapping("/page")
	@ApiOperationSupport(order = 3)
	@ApiOperation(value = "分页", notes = "传入tradeAmountRecords")
	public R<IPage<TradeAmountRecordsVO>> page(TradeAmountRecordsVO tradeAmountRecords, Query query) {
		IPage<TradeAmountRecordsVO> pages = tradeAmountRecordsService.selectTradeAmountRecordsPage(Condition.getPage(query), tradeAmountRecords);
		return R.data(pages);
	}

	/**
	 * 交易额记录表 新增
	 */
	@PostMapping("/save")
	@ApiOperationSupport(order = 4)
	@ApiOperation(value = "新增", notes = "传入tradeAmountRecords")
	public R save(@Valid @RequestBody TradeAmountRecordsEntity tradeAmountRecords) {
		return R.status(tradeAmountRecordsService.save(tradeAmountRecords));
	}

	/**
	 * 交易额记录表 修改
	 */
	@PostMapping("/update")
	@ApiOperationSupport(order = 5)
	@ApiOperation(value = "修改", notes = "传入tradeAmountRecords")
	public R update(@Valid @RequestBody TradeAmountRecordsEntity tradeAmountRecords) {
		return R.status(tradeAmountRecordsService.updateById(tradeAmountRecords));
	}

	/**
	 * 交易额记录表 新增或修改
	 */
	@PostMapping("/submit")
	@ApiOperationSupport(order = 6)
	@ApiOperation(value = "新增或修改", notes = "传入tradeAmountRecords")
	public R submit(@Valid @RequestBody TradeAmountRecordsEntity tradeAmountRecords) {
		return R.status(tradeAmountRecordsService.saveOrUpdate(tradeAmountRecords));
	}

	/**
	 * 交易额记录表 删除
	 */
	@PostMapping("/remove")
	@ApiOperationSupport(order = 7)
	@ApiOperation(value = "删除", notes = "传入ids")
	public R remove(@ApiParam(value = "主键集合", required = true) @RequestParam String ids) {
		return R.status(tradeAmountRecordsService.removeByIds(Func.toLongList(ids)));
	}

}
