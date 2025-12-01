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
import org.trade.payment.dto.*;
import org.trade.payment.service.IDepositOrderService;
import org.trade.payment.vo.*;

import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;

/**
 * 入金 控制器
 *
 * @author sam
 * @since 2024-12-10
 */
@RestController
@AllArgsConstructor
@RequestMapping("paymentClient/deposit")
@Api(value = "客户端入金管理", tags = "客户端入金管理")
public class ClientDepositOrderApiController extends BladeController {


	private final IDepositOrderService depositOrderService;


	@PostMapping("/create")
	@ApiOperationSupport(order = 1)
	@ApiOperation(value = "生成入金订单", notes = "传入depositOrderVO对象")
	@ApiLog(value = "支付生成入金订单")
	public R<DepositOrderResultVO> createDepositOrder(@Valid @RequestBody DepositOrderAddDTO depositOrderAddDTO) {
		depositOrderAddDTO.setUserId(AuthUtil.getUserId());
		DepositOrderResultVO resultVO = depositOrderService.createDepositOrder(depositOrderAddDTO);
		return R.data(resultVO);
	}

	@GetMapping("/depositOrderList")
	@ApiOperationSupport(order = 2)
	@ApiOperation(value = "客户端入金记录", notes = "")
	@ApiCrypto
	public R<IPage<DepositOrderClientPageVO>> depositOrderList(@ApiDecryptAes @Valid DepositOrderClientQueryDTO depositOrderClientQueryDTO, Query query) {
		IPage<DepositOrderClientPageVO> pages = depositOrderService.selectDepositOrderPage(Condition.getPage(query), depositOrderClientQueryDTO);
		return R.data(pages);
	}


	@PostMapping("/submitCertificate")
	@ApiOperationSupport(order = 3)
	@ApiLog(value = "支付提交入金凭证")
	@ApiOperation(value = "提交入金订单凭证", notes = "传入depositOrderVO对象")
	public R submitCertificate(@Valid @RequestBody DepositOrderCertificateAddDTO depositOrderAddDTO) {
		depositOrderAddDTO.setUserId(AuthUtil.getUserId());
		Boolean result = depositOrderService.submitCertificate(depositOrderAddDTO);
		return R.status(result);
	}


	@PostMapping("/cancelDepositOrdder")
	@ApiOperationSupport(order = 4)
	@ApiLog(value = "支付取消入金订单")
	@ApiOperation(value = "取消入金订单", notes = "")
	public R cancelDepositOrdder(@Valid @RequestBody DepositOrderCancelDTO depositOrderCancelDTO) {
		depositOrderCancelDTO.setUserId(AuthUtil.getUserId());
		Boolean result = depositOrderService.cancelDepositOrdder(depositOrderCancelDTO);
		return R.status(result);
	}

	@GetMapping("/getOrderDetail")
	@ApiOperationSupport(order = 4)
	@ApiOperation(value = "查询订单明细", notes = "")
	public R<OrderDetailVO> getOrderDetail(@ApiDecryptAes @Valid OrderSearchDTO orderSearchDTO) {
		return R.data(depositOrderService.getOrderDetail(orderSearchDTO));
	}


}
