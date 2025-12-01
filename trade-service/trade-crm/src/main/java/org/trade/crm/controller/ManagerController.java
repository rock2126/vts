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
package org.trade.crm.controller;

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
import org.trade.crm.dto.ManagerDTO;
import org.trade.crm.entity.ManagerEntity;
import org.trade.crm.service.IManagerService;
import org.trade.crm.vo.ManagerVO;
import org.trade.crm.vo.search.ManagerSearchVO;
import org.trade.crm.wrapper.ManagerWrapper;
import springfox.documentation.annotations.ApiIgnore;

import javax.validation.Valid;
import java.util.Map;

/**
 * 经理用户 控制器
 *
 * @author trade
 * @since 2024-05-19
 */
@RestController
@AllArgsConstructor
@RequestMapping("crm/manager")
@Api(value = "经理用户", tags = "经理用户接口")
@PreAuth(RoleConstant.HAS_ROLE_ADMIN)
public class ManagerController extends BladeController {

	private final IManagerService managerService;

	/**
	 * 经理用户 详情
	 */
	@GetMapping("/detail")
	@ApiOperationSupport(order = 1)
	@ApiOperation(value = "详情", notes = "传入manager")
	public R<ManagerVO> detail(ManagerEntity manager) {
		ManagerEntity detail = managerService.getOne(Condition.getQueryWrapper(manager));
		return R.data(ManagerWrapper.build().entityVO(detail));
	}
	/**
	 * 经理用户 分页
	 */
	@GetMapping("/list")
	@ApiOperationSupport(order = 2)
	@ApiOperation(value = "分页", notes = "传入manager")
	public R<IPage<ManagerVO>> list(@ApiIgnore @RequestParam Map<String, Object> manager, Query query) {
		IPage<ManagerEntity> pages = managerService.page(Condition.getPage(query), Condition.getQueryWrapper(manager, ManagerEntity.class));
		return R.data(ManagerWrapper.build().pageVO(pages));
	}

	/**
	 * 经理用户 自定义分页
	 */
	@GetMapping("/page")
	@ApiOperationSupport(order = 3)
	@ApiOperation(value = "分页", notes = "传入manager")
	public R<IPage<ManagerDTO>> page(ManagerSearchVO managerSearch, Query query) {
		IPage<ManagerDTO> pages = managerService.selectManagerPage(Condition.getPage(query), managerSearch);
		return R.data(pages);
	}

	/**
	 * 经理用户 新增
	 */
	@PostMapping("/save")
	@ApiOperationSupport(order = 4)
	@ApiOperation(value = "新增", notes = "传入manager")
	public R save(@Valid @RequestBody ManagerEntity manager) {
		return R.status(managerService.save(manager));
	}

	/**
	 * 经理用户 修改
	 */
	@PostMapping("/update")
	@ApiOperationSupport(order = 5)
	@ApiOperation(value = "修改", notes = "传入manager")
	public R update(@Valid @RequestBody ManagerEntity manager) {
		return R.status(managerService.updateById(manager));
	}

	/**
	 * 经理用户 新增或修改
	 */
	@PostMapping("/submit")
	@ApiOperationSupport(order = 6)
	@ApiOperation(value = "新增或修改", notes = "传入manager")
	public R submit(@Valid @RequestBody ManagerEntity manager) {
		return R.status(managerService.saveOrUpdate(manager));
	}

	/**
	 * 经理用户 删除
	 */
	@PostMapping("/remove")
	@ApiOperationSupport(order = 7)
	@ApiOperation(value = "删除", notes = "传入ids")
	public R remove(@ApiParam(value = "主键集合", required = true) @RequestParam String ids) {
		return R.status(managerService.removeByIds(Func.toLongList(ids)));
	}

}
