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
package org.trade.crm.client;

import com.github.xiaoymin.knife4j.annotations.ApiOperationSupport;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import lombok.AllArgsConstructor;

import org.springblade.core.boot.ctrl.BladeController;
import org.springblade.core.secure.annotation.PreAuth;
import org.springblade.core.tool.api.R;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.trade.core.vo.AccountGroupVO;
import org.trade.crm.service.IBankCardService;
import org.trade.crm.service.IClientService;
import org.trade.crm.service.IKycAuthService;

import javax.validation.constraints.NotBlank;
import java.util.List;

/**
 * 客户交易账户 控制器
 *
 * @author trade
 * @since 2024-05-20
 */
@RestController
@AllArgsConstructor
@RequestMapping("crmClient/account")
@PreAuth("hasAnyRole('client')")
@Api(value = "客户交易账户", tags = "客户交易账户接口")
public class ClientAccountApiController extends BladeController {

	private final IBankCardService bankCardService;
	private final IKycAuthService kycAuthService;
	private final IClientService clientService;

	/**
	 * 客户用户-交易账户组
	 */
	@GetMapping("/accountGroup")
	@ApiOperationSupport(order = 10)
	@ApiOperation(value = "客户用户-交易账户组", notes = "传入manager")
	public R<List<AccountGroupVO>> accountGroup(@ApiParam(value = "是否模拟", required = false) @RequestParam(required = false) Boolean isSimulate) {
		return R.data(clientService.clientAccountGroup(isSimulate));
	}

}
