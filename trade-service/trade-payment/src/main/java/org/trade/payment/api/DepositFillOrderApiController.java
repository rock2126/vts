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
package org.trade.payment.api;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.github.xiaoymin.knife4j.annotations.ApiOperationSupport;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import org.springblade.core.boot.ctrl.BladeController;
import org.springblade.core.log.annotation.ApiLog;
import org.springblade.core.mp.support.Condition;
import org.springblade.core.mp.support.Query;
import org.springblade.core.tool.api.R;
import org.springframework.web.bind.annotation.*;
import org.trade.payment.dto.DepositFillOrderAddDTO;
import org.trade.payment.dto.DepositFillOrderSearchDTO;
import org.trade.payment.dto.DepositFillOrderUpdateDTO;
import org.trade.payment.entity.DepositFillOrderEntity;
import org.trade.payment.service.IDepositFillOrderService;
import org.trade.payment.vo.DepositFillOrderPageVO;
import org.trade.payment.vo.DepositFillOrderVO;
import org.trade.payment.wrapper.DepositFillOrderWrapper;

import javax.validation.Valid;

/**
 * 入金补单表 控制器
 *
 * @author sam
 * @since 2024-12-12
 */
@RestController
@AllArgsConstructor
@RequestMapping("paymentApi/depositFillOrder")
@Api(value = "后台入金补单管理", tags = "后台入金补单管理")
public class DepositFillOrderApiController extends BladeController {

	private final IDepositFillOrderService depositFillOrderService;

	/**
	 * 入金补单表 详情
	 */
	@GetMapping("/detail")
	@ApiOperationSupport(order = 1)
	@ApiOperation(value = "详情", notes = "传入depositFillOrder")
	public R<DepositFillOrderVO> detail(DepositFillOrderEntity depositFillOrder) {
		DepositFillOrderEntity detail = depositFillOrderService.getOne(Condition.getQueryWrapper(depositFillOrder));
		return R.data(DepositFillOrderWrapper.build().entityVO(detail));
	}


	/**
	 * 入金补单表 自定义分页
	 */
	@GetMapping("/list")
	@ApiOperationSupport(order = 2)
	@ApiOperation(value = "入金补单查询-分页", notes = "传入depositFillOrder")
	public R<IPage<DepositFillOrderPageVO>> page(DepositFillOrderSearchDTO depositFillOrderSearchDTO, Query query) {
		IPage<DepositFillOrderPageVO> pages = depositFillOrderService.selectDepositFillOrderPage(Condition.getPage(query), depositFillOrderSearchDTO);
		return R.data(pages);
	}

	/**
	 * 入金补单表（默认储值模式不回调)
	 */
	@PostMapping("/save")
	@ApiOperationSupport(order = 3)
	@ApiLog(value = "支付提交补单")
	@ApiOperation(value = "提交补单", notes = "传入depositFillOrderAddVO")
	public R save(@Valid @RequestBody DepositFillOrderAddDTO depositFillOrderAddDTO) {
		return R.status(depositFillOrderService.saveDepositFillOrder(depositFillOrderAddDTO));
	}

	/**
	 * 入金补单表 修改
	 */
	@PostMapping("/update")
	@ApiOperationSupport(order = 4)
	@ApiOperation(value = "修改补单（暂时不用)", notes = "传入depositFillOrder")
	public R update(@Valid @RequestBody DepositFillOrderUpdateDTO depositFillOrderUpdateDTO) {
		return R.status(depositFillOrderService.updateDepositFillOrder(depositFillOrderUpdateDTO));
	}


}
