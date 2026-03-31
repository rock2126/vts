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
import org.trade.core.entity.MoneyRecordsEntity;
import org.trade.core.service.IMoneyRecordsService;
import org.trade.core.vo.MoneyRecordsVO;
import org.trade.core.wrapper.MoneyRecordsWrapper;
import springfox.documentation.annotations.ApiIgnore;

import jakarta.validation.Valid;
import java.util.Map;

/**
 * 资金变更记录 控制器
 *
 * @author trade
 * @since 2024-04-24
 */
@RestController
@AllArgsConstructor
@RequestMapping("trade/moneyRecords")
@Tag(name = "资金变更记录", name = "资金变更记录接口")
@PreAuth(RoleConstant.HAS_ROLE_ADMIN)
public class MoneyRecordsController extends BladeController {

	private final IMoneyRecordsService moneyRecordsService;

	/**
	 * 资金变更记录 详情
	 */
	@GetMapping("/detail")
	@ApiOperationSupport(order = 1)
	@Operation(summary = "详情", description = "传入moneyRecords")
	public R<MoneyRecordsVO> detail(MoneyRecordsEntity moneyRecords) {
		MoneyRecordsEntity detail = moneyRecordsService.getOne(Condition.getQueryWrapper(moneyRecords));
		return R.data(MoneyRecordsWrapper.build().entityVO(detail));
	}
	/**
	 * 资金变更记录 分页
	 */
	@GetMapping("/list")
	@ApiOperationSupport(order = 2)
	@Operation(summary = "分页", description = "传入moneyRecords")
	public R<IPage<MoneyRecordsVO>> list(@ApiIgnore @RequestParam Map<String, Object> moneyRecords, Query query) {
		IPage<MoneyRecordsEntity> pages = moneyRecordsService.page(Condition.getPage(query), Condition.getQueryWrapper(moneyRecords, MoneyRecordsEntity.class));
		return R.data(MoneyRecordsWrapper.build().pageVO(pages));
	}

	/**
	 * 资金变更记录 自定义分页
	 */
	@GetMapping("/page")
	@ApiOperationSupport(order = 3)
	@Operation(summary = "分页", description = "传入moneyRecords")
	public R<IPage<MoneyRecordsVO>> page(MoneyRecordsVO moneyRecords, Query query) {
		IPage<MoneyRecordsVO> pages = moneyRecordsService.selectMoneyRecordsPage(Condition.getPage(query), moneyRecords);
		return R.data(pages);
	}

	/**
	 * 资金变更记录 新增
	 */
	@PostMapping("/save")
	@ApiOperationSupport(order = 4)
	@Operation(summary = "新增", description = "传入moneyRecords")
	public R save(@Valid @RequestBody MoneyRecordsEntity moneyRecords) {
		return R.status(moneyRecordsService.save(moneyRecords));
	}

	/**
	 * 资金变更记录 修改
	 */
	@PostMapping("/update")
	@ApiOperationSupport(order = 5)
	@Operation(summary = "修改", description = "传入moneyRecords")
	public R update(@Valid @RequestBody MoneyRecordsEntity moneyRecords) {
		return R.status(moneyRecordsService.updateById(moneyRecords));
	}

	/**
	 * 资金变更记录 新增或修改
	 */
	@PostMapping("/submit")
	@ApiOperationSupport(order = 6)
	@Operation(summary = "新增或修改", description = "传入moneyRecords")
	public R submit(@Valid @RequestBody MoneyRecordsEntity moneyRecords) {
		return R.status(moneyRecordsService.saveOrUpdate(moneyRecords));
	}

	/**
	 * 资金变更记录 删除
	 */
	@PostMapping("/remove")
	@ApiOperationSupport(order = 7)
	@Operation(summary = "删除", description = "传入ids")
	public R remove(@Parameter(description = "主键集合", required = true) @RequestParam String ids) {
		return R.status(moneyRecordsService.removeByIds(Func.toLongList(ids)));
	}

}
