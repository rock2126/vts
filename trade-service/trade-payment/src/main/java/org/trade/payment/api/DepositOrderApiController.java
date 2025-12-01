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
import org.springblade.core.tool.api.R;
import org.springframework.web.bind.annotation.*;
import org.trade.payment.dto.*;
import org.trade.payment.service.IChannelConfigService;
import org.trade.payment.service.IDepositOrderService;
import org.trade.payment.vo.DepositOrderDetailVO;
import org.trade.payment.vo.DepositOrderPageVO;
import org.trade.payment.vo.DepositOrderReviewPageVO;
import org.trade.payment.vo.OrderDetailVO;

import javax.validation.Valid;
import java.util.UUID;

/**
 * 入金 控制器
 *
 * @author sam
 * @since 2024-12-10
 */
@RestController
@AllArgsConstructor
@RequestMapping("paymentApi/deposit")
@Api(value = "后台入金管理", tags = "后台入金管理")
public class DepositOrderApiController extends BladeController {


	private final IChannelConfigService channelConfigService;

	private final IDepositOrderService depositOrderService;



	@GetMapping("/depositOrderListPage")
	@ApiOperationSupport(order = 3)
	@ApiOperation(value = "后端入金订单查询", notes = "")
	public R<IPage<DepositOrderPageVO>> depositOrderListPage(@Valid DepositOrderQueryDTO depositOrderQueryDTO, Query query) {
		IPage<DepositOrderPageVO> pages = depositOrderService.depositOrderListPage(Condition.getPage(query), depositOrderQueryDTO);
		return R.data(pages);
	}


	@GetMapping("/getDepositOrderByOrderNo")
	@ApiOperationSupport(order = 4)
	@ApiOperation(value = "根据订单号查询入金订单记录", notes = "")
	public R<DepositOrderDetailVO> getDepositOrderByOrderNo(@Valid DepositOrderSearchDTO depositOrderSearchDTO) {
		DepositOrderDetailVO depositOrderVO = depositOrderService.getByOrderNo(depositOrderSearchDTO.getOrderNo());
		return R.data(depositOrderVO);
	}


	@GetMapping("/depositOrderReviewListPage")
	@ApiOperationSupport(order = 5)
	@ApiOperation(value = "后端入金审核列表", notes = "")
	public R<IPage<DepositOrderReviewPageVO>> depositOrderReviewListPage(@Valid DepositOrderReviewQueryDTO depositOrderReviewQueryDTO, Query query) {
		IPage<DepositOrderReviewPageVO> pages = depositOrderService.depositOrderReviewListPage(Condition.getPage(query), depositOrderReviewQueryDTO);
		return R.data(pages);
	}

	@PostMapping("/approval")
	@ApiOperationSupport(order = 6)
	@ApiLog(value = "支付入金审核")
	@ApiOperation(value = "后台入金审核", notes = "")
	public R approval(@Valid @RequestBody DepositOrderReviewDTO depositOrderReviewDTO) {
		return R.status(depositOrderService.approval(depositOrderReviewDTO));
	}



}
