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
package org.trade.follow.controller;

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
import org.trade.follow.entity.TradeAccountEarningEntity;
import org.trade.follow.vo.TradeAccountEarningVO;
import org.trade.follow.excel.TradeAccountEarningExcel;
import org.trade.follow.wrapper.TradeAccountEarningWrapper;
import org.trade.follow.service.ITradeAccountEarningService;
import org.springblade.core.boot.ctrl.BladeController;
import org.springblade.core.tool.utils.DateUtil;
import org.springblade.core.excel.util.ExcelUtil;
import org.springblade.core.tool.constant.BladeConstant;
import springfox.documentation.annotations.ApiIgnore;
import java.util.Map;
import java.util.List;
import javax.servlet.http.HttpServletResponse;

/**
 * 交易账户收益率 控制器
 *
 * @author BladeX
 * @since 2024-07-22
 */
@RestController
@AllArgsConstructor
@RequestMapping("follow/tradeAccountEarning")
@Api(value = "交易账户收益率", tags = "交易账户收益率接口")
public class TradeAccountEarningController extends BladeController {

	private final ITradeAccountEarningService tradeAccountEarningService;

	/**
	 * 交易账户收益率 详情
	 */
	@GetMapping("/detail")
	@ApiOperationSupport(order = 1)
	@ApiOperation(value = "详情", notes = "传入tradeAccountEarning")
	public R<TradeAccountEarningVO> detail(TradeAccountEarningEntity tradeAccountEarning) {
		TradeAccountEarningEntity detail = tradeAccountEarningService.getOne(Condition.getQueryWrapper(tradeAccountEarning));
		return R.data(TradeAccountEarningWrapper.build().entityVO(detail));
	}
	/**
	 * 交易账户收益率 分页
	 */
	@GetMapping("/list")
	@ApiOperationSupport(order = 2)
	@ApiOperation(value = "分页", notes = "传入tradeAccountEarning")
	public R<IPage<TradeAccountEarningVO>> list(@ApiIgnore @RequestParam Map<String, Object> tradeAccountEarning, Query query) {
		IPage<TradeAccountEarningEntity> pages = tradeAccountEarningService.page(Condition.getPage(query), Condition.getQueryWrapper(tradeAccountEarning, TradeAccountEarningEntity.class));
		return R.data(TradeAccountEarningWrapper.build().pageVO(pages));
	}

	/**
	 * 交易账户收益率 自定义分页
	 */
	@GetMapping("/page")
	@ApiOperationSupport(order = 3)
	@ApiOperation(value = "分页", notes = "传入tradeAccountEarning")
	public R<IPage<TradeAccountEarningVO>> page(TradeAccountEarningVO tradeAccountEarning, Query query) {
		IPage<TradeAccountEarningVO> pages = tradeAccountEarningService.selectTradeAccountEarningPage(Condition.getPage(query), tradeAccountEarning);
		return R.data(pages);
	}

	/**
	 * 交易账户收益率 新增
	 */
	@PostMapping("/save")
	@ApiOperationSupport(order = 4)
	@ApiOperation(value = "新增", notes = "传入tradeAccountEarning")
	public R save(@Valid @RequestBody TradeAccountEarningEntity tradeAccountEarning) {
		return R.status(tradeAccountEarningService.save(tradeAccountEarning));
	}

	/**
	 * 交易账户收益率 修改
	 */
	@PostMapping("/update")
	@ApiOperationSupport(order = 5)
	@ApiOperation(value = "修改", notes = "传入tradeAccountEarning")
	public R update(@Valid @RequestBody TradeAccountEarningEntity tradeAccountEarning) {
		return R.status(tradeAccountEarningService.updateById(tradeAccountEarning));
	}

	/**
	 * 交易账户收益率 新增或修改
	 */
	@PostMapping("/submit")
	@ApiOperationSupport(order = 6)
	@ApiOperation(value = "新增或修改", notes = "传入tradeAccountEarning")
	public R submit(@Valid @RequestBody TradeAccountEarningEntity tradeAccountEarning) {
		return R.status(tradeAccountEarningService.saveOrUpdate(tradeAccountEarning));
	}

	/**
	 * 交易账户收益率 删除
	 */
	@PostMapping("/remove")
	@ApiOperationSupport(order = 7)
	@ApiOperation(value = "删除", notes = "传入ids")
	public R remove(@ApiParam(value = "主键集合", required = true) @RequestParam String ids) {
		return R.status(tradeAccountEarningService.removeByIds(Func.toLongList(ids)));
	}


	/**
	 * 导出数据
	 */
	@GetMapping("/export-tradeAccountEarning")
	@ApiOperationSupport(order = 9)
	@ApiOperation(value = "导出数据", notes = "传入tradeAccountEarning")
	public void exportTradeAccountEarning(@ApiIgnore @RequestParam Map<String, Object> tradeAccountEarning, BladeUser bladeUser, HttpServletResponse response) {
		QueryWrapper<TradeAccountEarningEntity> queryWrapper = Condition.getQueryWrapper(tradeAccountEarning, TradeAccountEarningEntity.class);
		//if (!AuthUtil.isAdministrator()) {
		//	queryWrapper.lambda().eq(TradeAccountEarning::getTenantId, bladeUser.getTenantId());
		//}
		//queryWrapper.lambda().eq(TradeAccountEarningEntity::getIsDeleted, BladeConstant.DB_NOT_DELETED);
		List<TradeAccountEarningExcel> list = tradeAccountEarningService.exportTradeAccountEarning(queryWrapper);
		ExcelUtil.export(response, "交易账户收益率数据" + DateUtil.time(), "交易账户收益率数据表", list, TradeAccountEarningExcel.class);
	}

}
