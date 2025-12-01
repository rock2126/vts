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
import org.trade.follow.entity.FollowerEntity;
import org.trade.follow.vo.FollowerVO;
import org.trade.follow.excel.FollowerExcel;
import org.trade.follow.wrapper.FollowerWrapper;
import org.trade.follow.service.IFollowerService;
import org.springblade.core.boot.ctrl.BladeController;
import org.springblade.core.tool.utils.DateUtil;
import org.springblade.core.excel.util.ExcelUtil;
import org.springblade.core.tool.constant.BladeConstant;
import springfox.documentation.annotations.ApiIgnore;
import java.util.Map;
import java.util.List;
import javax.servlet.http.HttpServletResponse;

/**
 * 跟单人 控制器
 *
 * @author BladeX
 * @since 2024-07-15
 */
@RestController
@AllArgsConstructor
@RequestMapping("follow/follower")
@Api(value = "跟单人", tags = "跟单人接口")
public class FollowerController extends BladeController {

	private final IFollowerService followerService;

	/**
	 * 跟单人 详情
	 */
	@GetMapping("/detail")
	@ApiOperationSupport(order = 1)
	@ApiOperation(value = "详情", notes = "传入follower")
	public R<FollowerVO> detail(FollowerEntity follower) {
		FollowerEntity detail = followerService.getOne(Condition.getQueryWrapper(follower));
		return R.data(FollowerWrapper.build().entityVO(detail));
	}
	/**
	 * 跟单人 分页
	 */
	@GetMapping("/list")
	@ApiOperationSupport(order = 2)
	@ApiOperation(value = "分页", notes = "传入follower")
	public R<IPage<FollowerVO>> list(@ApiIgnore @RequestParam Map<String, Object> follower, Query query) {
		IPage<FollowerEntity> pages = followerService.page(Condition.getPage(query), Condition.getQueryWrapper(follower, FollowerEntity.class));
		return R.data(FollowerWrapper.build().pageVO(pages));
	}

	/**
	 * 跟单人 自定义分页
	 */
	@GetMapping("/page")
	@ApiOperationSupport(order = 3)
	@ApiOperation(value = "分页", notes = "传入follower")
	public R<IPage<FollowerVO>> page(FollowerVO follower, Query query) {
		IPage<FollowerVO> pages = followerService.selectFollowerPage(Condition.getPage(query), follower);
		return R.data(pages);
	}

	/**
	 * 跟单人 新增
	 */
	@PostMapping("/save")
	@ApiOperationSupport(order = 4)
	@ApiOperation(value = "新增", notes = "传入follower")
	public R save(@Valid @RequestBody FollowerEntity follower) {
		return R.status(followerService.save(follower));
	}

	/**
	 * 跟单人 修改
	 */
	@PostMapping("/update")
	@ApiOperationSupport(order = 5)
	@ApiOperation(value = "修改", notes = "传入follower")
	public R update(@Valid @RequestBody FollowerEntity follower) {
		return R.status(followerService.updateById(follower));
	}

	/**
	 * 跟单人 新增或修改
	 */
	@PostMapping("/submit")
	@ApiOperationSupport(order = 6)
	@ApiOperation(value = "新增或修改", notes = "传入follower")
	public R submit(@Valid @RequestBody FollowerEntity follower) {
		return R.status(followerService.saveOrUpdate(follower));
	}

	/**
	 * 跟单人 删除
	 */
	@PostMapping("/remove")
	@ApiOperationSupport(order = 7)
	@ApiOperation(value = "删除", notes = "传入ids")
	public R remove(@ApiParam(value = "主键集合", required = true) @RequestParam String ids) {
		return R.status(followerService.removeByIds(Func.toLongList(ids)));
	}


	/**
	 * 导出数据
	 */
	@GetMapping("/export-follower")
	@ApiOperationSupport(order = 9)
	@ApiOperation(value = "导出数据", notes = "传入follower")
	public void exportFollower(@ApiIgnore @RequestParam Map<String, Object> follower, BladeUser bladeUser, HttpServletResponse response) {
		QueryWrapper<FollowerEntity> queryWrapper = Condition.getQueryWrapper(follower, FollowerEntity.class);
		//if (!AuthUtil.isAdministrator()) {
		//	queryWrapper.lambda().eq(Follower::getTenantId, bladeUser.getTenantId());
		//}
//		queryWrapper.lambda().eq(FollowerEntity::getIsDeleted, BladeConstant.DB_NOT_DELETED);
		List<FollowerExcel> list = followerService.exportFollower(queryWrapper);
		ExcelUtil.export(response, "跟单人数据" + DateUtil.time(), "跟单人数据表", list, FollowerExcel.class);
	}

}
