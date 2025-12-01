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
import org.trade.crm.entity.ClientGroupEntity;
import org.trade.crm.service.IClientGroupService;
import org.trade.crm.vo.ClientGroupVO;
import org.trade.crm.wrapper.ClientGroupWrapper;
import springfox.documentation.annotations.ApiIgnore;

import javax.validation.Valid;
import java.util.Map;

/**
 * 客户用户组 控制器
 *
 * @author trade
 * @since 2024-05-20
 */
@RestController
@AllArgsConstructor
@RequestMapping("crm/clientGroup")
@Api(value = "客户用户组", tags = "客户用户组接口")
@PreAuth(RoleConstant.HAS_ROLE_ADMIN)
public class ClientGroupController extends BladeController {

	private final IClientGroupService clientGroupService;

	/**
	 * 客户用户组 详情
	 */
	@GetMapping("/detail")
	@ApiOperationSupport(order = 1)
	@ApiOperation(value = "详情", notes = "传入clientGroup")
	public R<ClientGroupVO> detail(ClientGroupEntity clientGroup) {
		ClientGroupEntity detail = clientGroupService.getOne(Condition.getQueryWrapper(clientGroup));
		return R.data(ClientGroupWrapper.build().entityVO(detail));
	}
	/**
	 * 客户用户组 分页
	 */
	@GetMapping("/list")
	@ApiOperationSupport(order = 2)
	@ApiOperation(value = "分页", notes = "传入clientGroup")
	public R<IPage<ClientGroupVO>> list(@ApiIgnore @RequestParam Map<String, Object> clientGroup, Query query) {
		IPage<ClientGroupEntity> pages = clientGroupService.page(Condition.getPage(query), Condition.getQueryWrapper(clientGroup, ClientGroupEntity.class));
		return R.data(ClientGroupWrapper.build().pageVO(pages));
	}

	/**
	 * 客户用户组 自定义分页
	 */
	@GetMapping("/page")
	@ApiOperationSupport(order = 3)
	@ApiOperation(value = "分页", notes = "传入clientGroup")
	public R<IPage<ClientGroupVO>> page(ClientGroupVO clientGroup, Query query) {
		IPage<ClientGroupVO> pages = clientGroupService.selectClientGroupPage(Condition.getPage(query), clientGroup);
		return R.data(pages);
	}

	/**
	 * 客户用户组 新增
	 */
	@PostMapping("/save")
	@ApiOperationSupport(order = 4)
	@ApiOperation(value = "新增", notes = "传入clientGroup")
	public R save(@Valid @RequestBody ClientGroupEntity clientGroup) {
		return R.status(clientGroupService.save(clientGroup));
	}

	/**
	 * 客户用户组 修改
	 */
	@PostMapping("/update")
	@ApiOperationSupport(order = 5)
	@ApiOperation(value = "修改", notes = "传入clientGroup")
	public R update(@Valid @RequestBody ClientGroupEntity clientGroup) {
		return R.status(clientGroupService.updateById(clientGroup));
	}

	/**
	 * 客户用户组 新增或修改
	 */
	@PostMapping("/submit")
	@ApiOperationSupport(order = 6)
	@ApiOperation(value = "新增或修改", notes = "传入clientGroup")
	public R submit(@Valid @RequestBody ClientGroupEntity clientGroup) {
		return R.status(clientGroupService.saveOrUpdate(clientGroup));
	}

	/**
	 * 客户用户组 删除
	 */
	@PostMapping("/remove")
	@ApiOperationSupport(order = 7)
	@ApiOperation(value = "逻辑删除", notes = "传入ids")
	public R remove(@ApiParam(value = "主键集合", required = true) @RequestParam String ids) {
		return R.status(clientGroupService.deleteLogic(Func.toLongList(ids)));
	}

}
