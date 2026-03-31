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
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import lombok.AllArgsConstructor;
import org.springblade.core.boot.ctrl.BladeController;
import org.springblade.core.mp.support.Condition;
import org.springblade.core.mp.support.Query;
import org.springblade.core.secure.annotation.PreAuth;
import org.springblade.core.tool.api.R;
import org.springblade.core.tool.constant.RoleConstant;
import org.springblade.core.tool.utils.Func;
import org.springframework.web.bind.annotation.*;
import org.trade.core.entity.TradeRecordsEntity;
import org.trade.core.service.ITradeRecordsService;
import org.trade.core.vo.TradeRecordsVO;
import org.trade.core.wrapper.TradeRecordsWrapper;
import springfox.documentation.annotations.ApiIgnore;

import jakarta.validation.Valid;
import java.util.Map;

/**
 * 成交记录 控制器
 *
 * @author trade
 * @since 2024-04-24
 */
@RestController
@AllArgsConstructor
@RequestMapping("trade/tradeRecords")
@Tag(name = "成交记录", name = "成交记录接口")
@PreAuth(RoleConstant.HAS_ROLE_ADMIN)
public class TradeRecordsController extends BladeController {

	private final ITradeRecordsService tradeRecordsService;

	/**
	 * 成交记录 详情
	 */
	@GetMapping("/detail")
	@ApiOperationSupport(order = 1)
	@Operation(summary = "详情", description = "传入tradeRecords")
	public R<TradeRecordsVO> detail(TradeRecordsEntity tradeRecords) {
		TradeRecordsEntity detail = tradeRecordsService.getOne(Condition.getQueryWrapper(tradeRecords));
		return R.data(TradeRecordsWrapper.build().entityVO(detail));
	}
	/**
	 * 成交记录 分页
	 */
	@GetMapping("/list")
	@ApiOperationSupport(order = 2)
	@Operation(summary = "分页", description = "传入tradeRecords")
	public R<IPage<TradeRecordsVO>> list(@ApiIgnore @RequestParam Map<String, Object> tradeRecords, Query query) {
		IPage<TradeRecordsEntity> pages = tradeRecordsService.page(Condition.getPage(query), Condition.getQueryWrapper(tradeRecords, TradeRecordsEntity.class));
		return R.data(TradeRecordsWrapper.build().pageVO(pages));
	}

	/**
	 * 成交记录 自定义分页
	 */
//	@GetMapping("/page")
//	@ApiOperationSupport(order = 3)
//	@Operation(summary = "分页", description = "传入tradeRecords")
//	public R<IPage<TradeRecordsVO>> page(TradeRecordsVO tradeRecords, Query query) {
//		IPage<TradeRecordsVO> pages = tradeRecordsService.selectTradeRecordsPage(Condition.getPage(query), tradeRecords);
//		return R.data(pages);
//	}

	/**
	 * 成交记录 新增
	 */
	@PostMapping("/save")
	@ApiOperationSupport(order = 4)
	@Operation(summary = "新增", description = "传入tradeRecords")
	public R save(@Valid @RequestBody TradeRecordsEntity tradeRecords) {
		return R.status(tradeRecordsService.save(tradeRecords));
	}

	/**
	 * 成交记录 修改
	 */
	@PostMapping("/update")
	@ApiOperationSupport(order = 5)
	@Operation(summary = "修改", description = "传入tradeRecords")
	public R update(@Valid @RequestBody TradeRecordsEntity tradeRecords) {
		return R.status(tradeRecordsService.updateById(tradeRecords));
	}

	/**
	 * 成交记录 新增或修改
	 */
	@PostMapping("/submit")
	@ApiOperationSupport(order = 6)
	@Operation(summary = "新增或修改", description = "传入tradeRecords")
	public R submit(@Valid @RequestBody TradeRecordsEntity tradeRecords) {
		return R.status(tradeRecordsService.saveOrUpdate(tradeRecords));
	}

	/**
	 * 成交记录 删除
	 */
	@PostMapping("/remove")
	@ApiOperationSupport(order = 7)
	@Operation(summary = "删除", description = "传入ids")
	public R remove(@Parameter(description = "主键集合", required = true) @RequestParam String ids) {
		return R.status(tradeRecordsService.removeByIds(Func.toLongList(ids)));
	}

}
