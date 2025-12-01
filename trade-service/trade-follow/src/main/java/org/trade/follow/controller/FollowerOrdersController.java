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
import org.trade.follow.entity.FollowerOrdersEntity;
import org.trade.follow.vo.FollowerOrdersVO;
import org.trade.follow.excel.FollowerOrdersExcel;
import org.trade.follow.wrapper.FollowerOrdersWrapper;
import org.trade.follow.service.IFollowerOrdersService;
import org.springblade.core.boot.ctrl.BladeController;
import org.springblade.core.tool.utils.DateUtil;
import org.springblade.core.excel.util.ExcelUtil;
import org.springblade.core.tool.constant.BladeConstant;
import springfox.documentation.annotations.ApiIgnore;
import java.util.Map;
import java.util.List;
import javax.servlet.http.HttpServletResponse;

/**
 * 跟单人订单 控制器
 *
 * @author BladeX
 * @since 2024-07-15
 */
@RestController
@AllArgsConstructor
@RequestMapping("follow/followerOrders")
@Api(value = "跟单人订单", tags = "跟单人订单接口")
public class FollowerOrdersController extends BladeController {

	private final IFollowerOrdersService followerOrdersService;

	/**
	 * 跟单人订单 详情
	 */
	@GetMapping("/detail")
	@ApiOperationSupport(order = 1)
	@ApiOperation(value = "详情", notes = "传入followerOrders")
	public R<FollowerOrdersVO> detail(FollowerOrdersEntity followerOrders) {
		FollowerOrdersEntity detail = followerOrdersService.getOne(Condition.getQueryWrapper(followerOrders));
		return R.data(FollowerOrdersWrapper.build().entityVO(detail));
	}
	/**
	 * 跟单人订单 分页
	 */
	@GetMapping("/list")
	@ApiOperationSupport(order = 2)
	@ApiOperation(value = "分页", notes = "传入followerOrders")
	public R<IPage<FollowerOrdersVO>> list(@ApiIgnore @RequestParam Map<String, Object> followerOrders, Query query) {
		IPage<FollowerOrdersEntity> pages = followerOrdersService.page(Condition.getPage(query), Condition.getQueryWrapper(followerOrders, FollowerOrdersEntity.class));
		return R.data(FollowerOrdersWrapper.build().pageVO(pages));
	}

	/**
	 * 跟单人订单 自定义分页
	 */
	@GetMapping("/page")
	@ApiOperationSupport(order = 3)
	@ApiOperation(value = "分页", notes = "传入followerOrders")
	public R<IPage<FollowerOrdersEntity>> page(FollowerOrdersVO followerOrders, Query query) {
		IPage<FollowerOrdersEntity> pages = followerOrdersService.selectFollowerOrdersPage(Condition.getPage(query), followerOrders);
		return R.data(pages);
	}

	/**
	 * 跟单人订单 新增
	 */
	@PostMapping("/save")
	@ApiOperationSupport(order = 4)
	@ApiOperation(value = "新增", notes = "传入followerOrders")
	public R save(@Valid @RequestBody FollowerOrdersEntity followerOrders) {
		return R.status(followerOrdersService.save(followerOrders));
	}

	/**
	 * 跟单人订单 修改
	 */
	@PostMapping("/update")
	@ApiOperationSupport(order = 5)
	@ApiOperation(value = "修改", notes = "传入followerOrders")
	public R update(@Valid @RequestBody FollowerOrdersEntity followerOrders) {
		return R.status(followerOrdersService.updateById(followerOrders));
	}

	/**
	 * 跟单人订单 新增或修改
	 */
	@PostMapping("/submit")
	@ApiOperationSupport(order = 6)
	@ApiOperation(value = "新增或修改", notes = "传入followerOrders")
	public R submit(@Valid @RequestBody FollowerOrdersEntity followerOrders) {
		return R.status(followerOrdersService.saveOrUpdate(followerOrders));
	}

	/**
	 * 跟单人订单 删除
	 */
	@PostMapping("/remove")
	@ApiOperationSupport(order = 7)
	@ApiOperation(value = "删除", notes = "传入ids")
	public R remove(@ApiParam(value = "主键集合", required = true) @RequestParam String ids) {
		return R.status(followerOrdersService.removeByIds(Func.toLongList(ids)));
	}


	/**
	 * 导出数据
	 */
	@GetMapping("/export-followerOrders")
	@ApiOperationSupport(order = 9)
	@ApiOperation(value = "导出数据", notes = "传入followerOrders")
	public void exportFollowerOrders(@ApiIgnore @RequestParam Map<String, Object> followerOrders, BladeUser bladeUser, HttpServletResponse response) {
		QueryWrapper<FollowerOrdersEntity> queryWrapper = Condition.getQueryWrapper(followerOrders, FollowerOrdersEntity.class);
		//if (!AuthUtil.isAdministrator()) {
		//	queryWrapper.lambda().eq(FollowerOrders::getTenantId, bladeUser.getTenantId());
		//}
//		queryWrapper.lambda().eq(FollowerOrdersEntity::getIsDeleted, BladeConstant.DB_NOT_DELETED);
		List<FollowerOrdersExcel> list = followerOrdersService.exportFollowerOrders(queryWrapper);
		ExcelUtil.export(response, "跟单人订单数据" + DateUtil.time(), "跟单人订单数据表", list, FollowerOrdersExcel.class);
	}

}
