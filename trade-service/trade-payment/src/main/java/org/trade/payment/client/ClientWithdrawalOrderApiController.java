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
package org.trade.payment.client;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.github.xiaoymin.knife4j.annotations.ApiOperationSupport;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import org.springblade.core.api.crypto.annotation.crypto.ApiCrypto;
import org.springblade.core.api.crypto.annotation.decrypt.ApiDecryptAes;
import org.springblade.core.boot.ctrl.BladeController;
import org.springblade.core.log.annotation.ApiLog;
import org.springblade.core.mp.support.Condition;
import org.springblade.core.mp.support.Query;
import org.springblade.core.secure.utils.AuthUtil;
import org.springblade.core.tool.api.R;
import org.springframework.web.bind.annotation.*;
import org.trade.payment.dto.OrderSearchDTO;
import org.trade.payment.dto.WithdrawalOrderAddDTO;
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
@RequestMapping("paymentClient/withdrawl")
@Api(value = "客户端出金管理", tags = "客户端出金管理")
public class ClientWithdrawalOrderApiController extends BladeController {


	private final IChannelConfigService channelConfigService;

	private final IWithdrawalOrderService withdrawalOrderService;


	@PostMapping("/create")
	@ApiOperationSupport(order = 1)
	@ApiLog(value = "支付生成出金提币订单")
	@ApiOperation(value = "生成出金提币订单", notes = "")
	public R<WithdrawalOrderResultVO> createWithdrawalOrder(@Valid @RequestBody WithdrawalOrderAddDTO withdrawalOrderAddDTO) {
		withdrawalOrderAddDTO.setUserId(AuthUtil.getUserId());
		WithdrawalOrderResultVO withdrawalOrderResultVO = withdrawalOrderService.createWithdrawalOrder(withdrawalOrderAddDTO);
		return R.data(withdrawalOrderResultVO);
	}


	@GetMapping("/withdrawalOrderList")
	@ApiOperationSupport(order = 2)
	@ApiOperation(value = "客户端出金记录", notes = "")
	@ApiCrypto
	public R<IPage<WithdrawalOrderClientPageVO>> withdrawalOrderList(@ApiDecryptAes @Valid WithdrawalClientSearchVO withdrawalClientSearchVO, Query query) {
		withdrawalClientSearchVO.setUserId(AuthUtil.getUserId());
		IPage<WithdrawalOrderClientPageVO> pages = withdrawalOrderService.withdrawalOrderClientPageList(Condition.getPage(query), withdrawalClientSearchVO);
		return R.data(pages);
	}


	@GetMapping("/getOrderDetail")
	@ApiOperationSupport(order = 4)
	@ApiOperation(value = "查询订单明细", notes = "")
	public R<WOrderDetailVO> getOrderDetail(@Valid OrderSearchDTO orderSearchDTO) {
		WOrderDetailVO wOrderDetailVO = withdrawalOrderService.getOrderDetail(orderSearchDTO.getId());
		return R.data(wOrderDetailVO);
	}


}
