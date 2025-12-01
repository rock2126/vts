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
import org.trade.core.entity.BagOrderEntity;
import org.trade.core.service.IBagOrderService;
import org.trade.core.vo.BagOrderVO;
import org.trade.core.wrapper.BagOrderWrapper;
import springfox.documentation.annotations.ApiIgnore;

import javax.validation.Valid;
import java.util.Map;

/**
 * 持仓订单 控制器
 *
 * @author trade
 * @since 2024-04-24
 */
@RestController
@AllArgsConstructor
@RequestMapping("trade/bagOrder")
@Api(value = "持仓订单", tags = "持仓订单接口")
@PreAuth(RoleConstant.HAS_ROLE_ADMIN)
public class BagOrderController extends BladeController {

	private final IBagOrderService bagOrderService;

	/**
	 * 持仓订单 详情
	 */
	@GetMapping("/detail")
	@ApiOperationSupport(order = 1)
	@ApiOperation(value = "详情", notes = "传入bagOrder")
	public R<BagOrderVO> detail(BagOrderEntity bagOrder) {
		BagOrderEntity detail = bagOrderService.getOne(Condition.getQueryWrapper(bagOrder));
		return R.data(BagOrderWrapper.build().entityVO(detail));
	}
	/**
	 * 持仓订单 分页
	 */
	@GetMapping("/list")
	@ApiOperationSupport(order = 2)
	@ApiOperation(value = "分页", notes = "传入bagOrder")
	public R<IPage<BagOrderVO>> list(@ApiIgnore @RequestParam Map<String, Object> bagOrder, Query query) {
		IPage<BagOrderEntity> pages = bagOrderService.page(Condition.getPage(query), Condition.getQueryWrapper(bagOrder, BagOrderEntity.class));
		return R.data(BagOrderWrapper.build().pageVO(pages));
	}

	/**
	 * 持仓订单 自定义分页
	 */
//	@GetMapping("/page")
//	@ApiOperationSupport(order = 3)
//	@ApiOperation(value = "分页", notes = "传入bagOrder")
//	public R<IPage<BagOrderVO>> page(BagOrderVO bagOrder, Query query) {
//		IPage<BagOrderVO> pages = bagOrderService.selectBagOrderPage(Condition.getPage(query), bagOrder);
//		return R.data(pages);
//	}

	/**
	 * 持仓订单 新增
	 */
	@PostMapping("/save")
	@ApiOperationSupport(order = 4)
	@ApiOperation(value = "新增", notes = "传入bagOrder")
	public R save(@Valid @RequestBody BagOrderEntity bagOrder) {
		return R.status(bagOrderService.save(bagOrder));
	}

	/**
	 * 持仓订单 修改
	 */
	@PostMapping("/update")
	@ApiOperationSupport(order = 5)
	@ApiOperation(value = "修改", notes = "传入bagOrder")
	public R update(@Valid @RequestBody BagOrderEntity bagOrder) {
		return R.status(bagOrderService.updateById(bagOrder));
	}

	/**
	 * 持仓订单 新增或修改
	 */
	@PostMapping("/submit")
	@ApiOperationSupport(order = 6)
	@ApiOperation(value = "新增或修改", notes = "传入bagOrder")
	public R submit(@Valid @RequestBody BagOrderEntity bagOrder) {
		return R.status(bagOrderService.saveOrUpdate(bagOrder));
	}

	/**
	 * 持仓订单 删除
	 */
	@PostMapping("/remove")
	@ApiOperationSupport(order = 7)
	@ApiOperation(value = "删除", notes = "传入ids")
	public R remove(@ApiParam(value = "主键集合", required = true) @RequestParam String ids) {
		return R.status(bagOrderService.removeByIds(Func.toLongList(ids)));
	}

}
