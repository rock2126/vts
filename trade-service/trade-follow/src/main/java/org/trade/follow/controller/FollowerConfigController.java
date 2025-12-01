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
import org.trade.follow.entity.FollowerConfigEntity;
import org.trade.follow.vo.FollowerConfigVO;
import org.trade.follow.excel.FollowerConfigExcel;
import org.trade.follow.wrapper.FollowerConfigWrapper;
import org.trade.follow.service.IFollowerConfigService;
import org.springblade.core.boot.ctrl.BladeController;
import org.springblade.core.tool.utils.DateUtil;
import org.springblade.core.excel.util.ExcelUtil;
import org.springblade.core.tool.constant.BladeConstant;
import springfox.documentation.annotations.ApiIgnore;
import java.util.Map;
import java.util.List;
import javax.servlet.http.HttpServletResponse;

/**
 * 跟单用户配置 控制器
 *
 * @author BladeX
 * @since 2024-07-15
 */
@RestController
@AllArgsConstructor
@RequestMapping("follow/followerConfig")
@Api(value = "跟单用户配置", tags = "跟单用户配置接口")
public class FollowerConfigController extends BladeController {

	private final IFollowerConfigService followerConfigService;

	/**
	 * 跟单用户配置 详情
	 */
	@GetMapping("/detail")
	@ApiOperationSupport(order = 1)
	@ApiOperation(value = "详情", notes = "传入followerConfig")
	public R<FollowerConfigVO> detail(FollowerConfigEntity followerConfig) {
		FollowerConfigEntity detail = followerConfigService.getOne(Condition.getQueryWrapper(followerConfig));
		return R.data(FollowerConfigWrapper.build().entityVO(detail));
	}
	/**
	 * 跟单用户配置 分页
	 */
	@GetMapping("/list")
	@ApiOperationSupport(order = 2)
	@ApiOperation(value = "分页", notes = "传入followerConfig")
	public R<IPage<FollowerConfigVO>> list(@ApiIgnore @RequestParam Map<String, Object> followerConfig, Query query) {
		IPage<FollowerConfigEntity> pages = followerConfigService.page(Condition.getPage(query), Condition.getQueryWrapper(followerConfig, FollowerConfigEntity.class));
		return R.data(FollowerConfigWrapper.build().pageVO(pages));
	}

	/**
	 * 跟单用户配置 自定义分页
	 */
	@GetMapping("/page")
	@ApiOperationSupport(order = 3)
	@ApiOperation(value = "分页", notes = "传入followerConfig")
	public R<IPage<FollowerConfigVO>> page(FollowerConfigVO followerConfig, Query query) {
		IPage<FollowerConfigVO> pages = followerConfigService.selectFollowerConfigPage(Condition.getPage(query), followerConfig);
		return R.data(pages);
	}

	/**
	 * 跟单用户配置 新增
	 */
	@PostMapping("/save")
	@ApiOperationSupport(order = 4)
	@ApiOperation(value = "新增", notes = "传入followerConfig")
	public R save(@Valid @RequestBody FollowerConfigEntity followerConfig) {
		return R.status(followerConfigService.save(followerConfig));
	}

	/**
	 * 跟单用户配置 修改
	 */
	@PostMapping("/update")
	@ApiOperationSupport(order = 5)
	@ApiOperation(value = "修改", notes = "传入followerConfig")
	public R update(@Valid @RequestBody FollowerConfigEntity followerConfig) {
		return R.status(followerConfigService.updateById(followerConfig));
	}

	/**
	 * 跟单用户配置 新增或修改
	 */
	@PostMapping("/submit")
	@ApiOperationSupport(order = 6)
	@ApiOperation(value = "新增或修改", notes = "传入followerConfig")
	public R submit(@Valid @RequestBody FollowerConfigEntity followerConfig) {
		return R.status(followerConfigService.saveOrUpdate(followerConfig));
	}

	/**
	 * 跟单用户配置 删除
	 */
	@PostMapping("/remove")
	@ApiOperationSupport(order = 7)
	@ApiOperation(value = "删除", notes = "传入ids")
	public R remove(@ApiParam(value = "主键集合", required = true) @RequestParam String ids) {
		return R.status(followerConfigService.removeByIds(Func.toLongList(ids)));
	}


	/**
	 * 导出数据
	 */
	@GetMapping("/export-followerConfig")
	@ApiOperationSupport(order = 9)
	@ApiOperation(value = "导出数据", notes = "传入followerConfig")
	public void exportFollowerConfig(@ApiIgnore @RequestParam Map<String, Object> followerConfig, BladeUser bladeUser, HttpServletResponse response) {
		QueryWrapper<FollowerConfigEntity> queryWrapper = Condition.getQueryWrapper(followerConfig, FollowerConfigEntity.class);
		//if (!AuthUtil.isAdministrator()) {
		//	queryWrapper.lambda().eq(FollowerConfig::getTenantId, bladeUser.getTenantId());
		//}
//		queryWrapper.lambda().eq(FollowerConfigEntity::getIsDeleted, BladeConstant.DB_NOT_DELETED);
		List<FollowerConfigExcel> list = followerConfigService.exportFollowerConfig(queryWrapper);
		ExcelUtil.export(response, "跟单用户配置数据" + DateUtil.time(), "跟单用户配置数据表", list, FollowerConfigExcel.class);
	}

}
