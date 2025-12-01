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
package org.trade.crm.api;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.github.xiaoymin.knife4j.annotations.ApiOperationSupport;
import io.jsonwebtoken.lang.Assert;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import lombok.AllArgsConstructor;
import org.springblade.common.utils.I18nUtil;
import org.springblade.core.boot.ctrl.BladeController;
import org.springblade.core.log.annotation.ApiLog;
import org.springblade.core.mp.support.Condition;
import org.springblade.core.mp.support.Query;
import org.springblade.core.secure.annotation.PreAuth;
import org.springblade.core.tool.api.R;
import org.springframework.web.bind.annotation.*;
import org.trade.core.feign.IAccountClient;
import org.trade.crm.service.IClientService;
import org.trade.crm.vo.save.ClientSaveVO;
import org.trade.crm.vo.detail.ClientDetailVO;
import org.trade.crm.vo.page.ClientPageVO;
import org.trade.crm.vo.save.ClientUpdateVO;
import org.trade.crm.vo.search.ClientSearchVO;

import javax.validation.Valid;
import javax.validation.constraints.NotNull;

/**
 * 客户 控制器
 *
 * @author trade
 * @since 2024-05-20
 */
@RestController
@AllArgsConstructor
@RequestMapping("crmApi/client")
@Api(value = "客户", tags = "客户接口")
public class ClientApiController extends BladeController {

	private final IClientService clientService;
	private final IAccountClient accountClient;

	/**
	 * 客户用户-详情
	 */
	@GetMapping("/detail")
	@ApiOperationSupport(order = 10)
	@PreAuth("hasPermission('crm:client:detail')")
	@ApiOperation(value = "客户用户-详情", notes = "传入manager")
	public R<ClientDetailVO> detail(@ApiParam(value = "主键id", required = true) @NotNull @RequestParam Long id) {
		return R.data(clientService.detail(id));
	}

	/**
	 * 客户用户-自定义分页
	 */
	@GetMapping("/list")
	@ApiOperationSupport(order = 20)
	@PreAuth("hasPermission('crm:client:list')")
	@ApiOperation(value = "客户用户-分页", notes = "传入manager")
	public R<IPage<ClientPageVO>> page(ClientSearchVO clientSearch, Query query) {
		IPage<ClientPageVO> pages = clientService.selectClientPage(Condition.getPage(query), clientSearch);
		return R.data(pages);
	}

	/**
	 * 客户用户-新增
	 */
	@ApiLog(value = "客户用户-新增")
	@PostMapping("/submit")
	@ApiOperationSupport(order = 30)
	@PreAuth("hasPermission('crm:client:submit')")
	@ApiOperation(value = "客户用户-新增", notes = "传入manager")
	public R submit(@Valid @RequestBody ClientSaveVO clientSaveVO) {
		String uid = clientService.clientSave(clientSaveVO);
		return R.status(uid != null);
	}

	/**
	 * 客户用户-修改
	 */
	@ApiLog(value = "客户用户-修改")
	@PostMapping("/update")
	@ApiOperationSupport(order = 40)
	@PreAuth("hasPermission('crm:client:update')")
	@ApiOperation(value = "客户用户-修改", notes = "传入manager")
	public R update(@Valid @RequestBody ClientUpdateVO clientUpdateVO) {
		Assert.notNull(clientUpdateVO.getId(), I18nUtil.language("validate.not_null", "id"));
		return R.status(clientService.clientUpdate(clientUpdateVO));
	}

	/**
	 * 客户用户-删除
	 */
	@ApiLog(value = "客户用户-删除")
	@PostMapping("/remove")
	@ApiOperationSupport(order = 50)
	@PreAuth("hasPermission('crm:client:remove')")
	@ApiOperation(value = "客户用户-逻辑删除", notes = "传入ids")
	public R remove(@ApiParam(value = "主键集合", required = true) @NotNull @RequestParam String ids) {
		return R.status(clientService.clientDelete(ids));
	}

}
