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

import io.jsonwebtoken.lang.Assert;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import com.github.xiaoymin.knife4j.annotations.ApiOperationSupport;
import lombok.AllArgsConstructor;
import javax.validation.Valid;

import org.springblade.core.secure.BladeUser;
import org.springblade.core.mp.support.Condition;
import org.springblade.core.mp.support.Query;
import org.springblade.core.secure.annotation.PreAuth;
import org.springblade.core.tool.api.R;
import org.springblade.core.tool.constant.RoleConstant;
import org.springblade.core.tool.utils.Func;
import org.springblade.system.feign.IUserSearchClient;
import org.springblade.system.vo.SelectUserAccountVO;
import org.springframework.web.bind.annotation.*;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import org.trade.core.entity.DelayUserEntity;
import org.trade.core.vo.DelayUserInfoVO;
import org.trade.core.vo.DelayUserVO;
import org.trade.core.excel.DelayUserExcel;
import org.trade.core.wrapper.DelayUserWrapper;
import org.trade.core.service.IDelayUserService;
import org.springblade.core.boot.ctrl.BladeController;
import org.springblade.core.tool.utils.DateUtil;
import org.springblade.core.excel.util.ExcelUtil;
import org.springblade.core.tool.constant.BladeConstant;
import springfox.documentation.annotations.ApiIgnore;
import java.util.Map;
import java.util.List;
import javax.servlet.http.HttpServletResponse;

/**
 * 交易延迟用户记录 控制器
 *
 * @author BladeX
 * @since 2025-02-10
 */
@RestController
@AllArgsConstructor
@RequestMapping("trade/delayUser")
@PreAuth(RoleConstant.HAS_ROLE_ADMIN)
@Api(value = "交易延迟用户记录", tags = "交易延迟用户记录接口")
public class DelayUserController extends BladeController {

	private final IDelayUserService delayUserService;

	/**
	 * 交易延迟用户记录 详情
	 */
	@GetMapping("/detail")
	@ApiOperationSupport(order = 1)
	@ApiOperation(value = "详情", notes = "传入delayUser")
	public R<DelayUserVO> detail(DelayUserEntity delayUser) {
		DelayUserEntity detail = delayUserService.getOne(Condition.getQueryWrapper(delayUser));
		return R.data(DelayUserWrapper.build().entityVO(detail));
	}
	/**
	 * 交易延迟用户记录 分页
	 */
	@GetMapping("/list")
	@ApiOperationSupport(order = 2)
	@ApiOperation(value = "分页", notes = "传入delayUser")
	public R<IPage<DelayUserVO>> list(@ApiIgnore @RequestParam Map<String, Object> delayUser, Query query) {
		IPage<DelayUserEntity> pages = delayUserService.page(Condition.getPage(query), Condition.getQueryWrapper(delayUser, DelayUserEntity.class));
		return R.data(DelayUserWrapper.build().pageVO(pages));
	}

	/**
	 * 交易延迟用户记录 自定义分页
	 */
	@GetMapping("/page")
	@ApiOperationSupport(order = 3)
	@ApiOperation(value = "分页", notes = "传入delayUser")
	public R<IPage<DelayUserInfoVO>> page(String accountEmailPhone, Query query) {
		IPage<DelayUserInfoVO> pages = delayUserService.selectDelayUserPage(Condition.getPage(query), accountEmailPhone);
		return R.data(pages);
	}

	/**
	 * 交易延迟用户记录 新增
	 */
	@PostMapping("/save")
	@ApiOperationSupport(order = 4)
	@ApiOperation(value = "新增", notes = "传入delayUser")
	public R save(@ApiParam(value = "用户名/手机/邮箱", required = true) @RequestParam String accountEmailPhone) {
		return R.status(delayUserService.addDelayUser(accountEmailPhone));
	}

	/**
	 * 交易延迟用户记录 删除
	 */
	@PostMapping("/remove")
	@ApiOperationSupport(order = 7)
	@ApiOperation(value = "删除", notes = "传入ids")
	public R remove(@ApiParam(value = "主键集合", required = true) @RequestParam String ids) {
		return R.status(delayUserService.removeDelayUser(ids));
	}

	/**
	 * 交易延迟用户记录 修改
	 */
//	@PostMapping("/update")
//	@ApiOperationSupport(order = 5)
//	@ApiOperation(value = "修改", notes = "传入delayUser")
//	public R update(@Valid @RequestBody DelayUserEntity delayUser) {
//		return R.status(delayUserService.updateById(delayUser));
//	}

	/**
	 * 交易延迟用户记录 新增或修改
	 */
//	@PostMapping("/submit")
//	@ApiOperationSupport(order = 6)
//	@ApiOperation(value = "新增或修改", notes = "传入delayUser")
//	public R submit(@Valid @RequestBody DelayUserEntity delayUser) {
//		return R.status(delayUserService.saveOrUpdate(delayUser));
//	}

	/**
	 * 导出数据
	 */
//	@GetMapping("/export-delayUser")
//	@ApiOperationSupport(order = 9)
//	@ApiOperation(value = "导出数据", notes = "传入delayUser")
//	public void exportDelayUser(@ApiIgnore @RequestParam Map<String, Object> delayUser, BladeUser bladeUser, HttpServletResponse response) {
//		QueryWrapper<DelayUserEntity> queryWrapper = Condition.getQueryWrapper(delayUser, DelayUserEntity.class);
//		//if (!AuthUtil.isAdministrator()) {
//		//	queryWrapper.lambda().eq(DelayUser::getTenantId, bladeUser.getTenantId());
//		//}
//		queryWrapper.lambda().eq(DelayUserEntity::getIsDeleted, BladeConstant.DB_NOT_DELETED);
//		List<DelayUserExcel> list = delayUserService.exportDelayUser(queryWrapper);
//		ExcelUtil.export(response, "交易延迟用户记录数据" + DateUtil.time(), "交易延迟用户记录数据表", list, DelayUserExcel.class);
//	}

}
