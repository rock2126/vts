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
package org.trade.payment.api;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.github.xiaoymin.knife4j.annotations.ApiOperationSupport;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import org.springblade.core.boot.ctrl.BladeController;
import org.springblade.core.log.annotation.ApiLog;
import org.springblade.core.mp.support.Condition;
import org.springblade.core.mp.support.Query;
import org.springblade.core.secure.utils.AuthUtil;
import org.springblade.core.tool.api.R;
import org.springframework.web.bind.annotation.*;
import org.trade.payment.dto.WithdrawalOrderApprovalSearchDTO;
import org.trade.payment.dto.WithdrawalSearchDTO;
import org.trade.payment.service.IChannelConfigService;
import org.trade.payment.service.IWithdrawalOrderService;
import org.trade.payment.vo.*;

import javax.validation.Valid;

/**
 * 入金 控制器
 *
 * @author sam
 * @since 2024-12-10
 */
@RestController
@AllArgsConstructor
@RequestMapping("paymentApi/withdrawl")
@Api(value = "后台出金管理", tags = "后台出金管理")
public class WithdrawalOrderApiController extends BladeController {


	private final IChannelConfigService channelConfigService;

	private final IWithdrawalOrderService withdrawalOrderService;



	@GetMapping("/withdrawalOrderPageList")
	@ApiOperationSupport(order = 3)
	@ApiOperation(value = "出金订单查询", notes = "")
	public R<IPage<WithdrawalOrderPageVO>> withdrawalOrderPageList(@Valid WithdrawalSearchDTO withdrawalSearchDTO, Query query) {
		IPage<WithdrawalOrderPageVO> pages = withdrawalOrderService.withdrawalOrderPageList(Condition.getPage(query), withdrawalSearchDTO);
		return R.data(pages);
	}


	@GetMapping("/withdrawalOrderApprovalList")
	@ApiOperationSupport(order = 4)
	@ApiOperation(value = "出金审批列表", notes = "")
	public R<IPage<WithdrawalOrderApprovalPageVO>> withdrawalOrderApprovalList(@Valid WithdrawalOrderApprovalSearchDTO withdrawalOrderApprovalSearchDTO, Query query) {
		IPage<WithdrawalOrderApprovalPageVO> pages = withdrawalOrderService.withdrawalOrderApprovalPageList(Condition.getPage(query), withdrawalOrderApprovalSearchDTO);
		return R.data(pages);
	}


	@PostMapping("/approval")
	@ApiOperationSupport(order = 5)
	@ApiOperation(value = "审批通过/拒绝", notes = "")
	@ApiLog(value = "支付出金审批")
	public R approval(@Valid @RequestBody WithdrawalOrderApprovalVO withdrawalOrderApprovalVO) {
		withdrawalOrderApprovalVO.setUserId(AuthUtil.getUserId());
		Boolean result = withdrawalOrderService.approval(withdrawalOrderApprovalVO);
		return R.status(result);

	}



}
