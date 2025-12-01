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
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import lombok.AllArgsConstructor;
import org.springblade.core.boot.ctrl.BladeController;
import org.springblade.core.mp.support.Condition;
import org.springblade.core.mp.support.Query;
import org.springblade.core.secure.annotation.PreAuth;
import org.springblade.core.tool.api.R;
import org.springblade.core.tool.constant.RoleConstant;
import org.springblade.core.tool.utils.Func;
import org.springframework.web.bind.annotation.*;
import org.trade.core.entity.OrdersEntity;
import org.trade.core.service.IOrdersService;
import org.trade.core.vo.OrdersVO;
import org.trade.core.wrapper.OrdersWrapper;
import springfox.documentation.annotations.ApiIgnore;

import javax.validation.Valid;
import java.util.Map;

/**
 * 订单 控制器
 *
 * @author trade
 * @since 2024-04-24
 */
@RestController
@AllArgsConstructor
@RequestMapping("trade/orders")
@Api(value = "订单", tags = "订单接口")
@PreAuth(RoleConstant.HAS_ROLE_ADMIN)
public class OrdersController extends BladeController {

	private final IOrdersService ordersService;

	/**
	 * 订单 详情
	 */
	@GetMapping("/detail")
	@ApiOperationSupport(order = 1)
	@ApiOperation(value = "详情", notes = "传入orders")
	public R<OrdersVO> detail(OrdersEntity orders) {
		OrdersEntity detail = ordersService.getOne(Condition.getQueryWrapper(orders));
		return R.data(OrdersWrapper.build().entityVO(detail));
	}
	/**
	 * 订单 分页
	 */
	@GetMapping("/list")
	@ApiOperationSupport(order = 2)
	@ApiOperation(value = "分页", notes = "传入orders")
	public R<IPage<OrdersVO>> list(@ApiIgnore @RequestParam Map<String, Object> orders, Query query) {
		IPage<OrdersEntity> pages = ordersService.page(Condition.getPage(query), Condition.getQueryWrapper(orders, OrdersEntity.class));
		return R.data(OrdersWrapper.build().pageVO(pages));
	}

	/**
	 * 订单 自定义分页
	 */
//	@GetMapping("/page")
//	@ApiOperationSupport(order = 3)
//	@ApiOperation(value = "分页", notes = "传入orders")
//	public R<IPage<OrdersVO>> page(OrdersVO orders, Query query) {
//		IPage<OrdersVO> pages = ordersService.selectOrdersPage(Condition.getPage(query), orders);
//		return R.data(pages);
//	}

	/**
	 * 订单 新增
	 */
	@PostMapping("/save")
	@ApiOperationSupport(order = 4)
	@ApiOperation(value = "新增", notes = "传入orders")
	public R save(@Valid @RequestBody OrdersEntity orders) {
		return R.status(ordersService.save(orders));
	}

	/**
	 * 订单 修改
	 */
	@PostMapping("/update")
	@ApiOperationSupport(order = 5)
	@ApiOperation(value = "修改", notes = "传入orders")
	public R update(@Valid @RequestBody OrdersEntity orders) {
		return R.status(ordersService.updateById(orders));
	}

	/**
	 * 订单 新增或修改
	 */
	@PostMapping("/submit")
	@ApiOperationSupport(order = 6)
	@ApiOperation(value = "新增或修改", notes = "传入orders")
	public R submit(@Valid @RequestBody OrdersEntity orders) {
		return R.status(ordersService.saveOrUpdate(orders));
	}

	/**
	 * 订单 删除
	 */
	@PostMapping("/remove")
	@ApiOperationSupport(order = 7)
	@ApiOperation(value = "删除", notes = "传入ids")
	public R remove(@ApiParam(value = "主键集合", required = true) @RequestParam String ids) {
		return R.status(ordersService.removeByIds(Func.toLongList(ids)));
	}

}
