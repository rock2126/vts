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
import com.cregis.core.client.CregisClient;
import com.github.xiaoymin.knife4j.annotations.ApiOperationSupport;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import lombok.AllArgsConstructor;
import org.springblade.core.api.crypto.annotation.crypto.ApiCrypto;
import org.springblade.core.api.crypto.annotation.decrypt.ApiDecryptAes;
import org.springblade.core.boot.ctrl.BladeController;
import org.springblade.core.mp.support.Condition;
import org.springblade.core.mp.support.Query;
import org.springblade.core.tool.api.R;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.trade.payment.dto.PaymentMethodDTO;
import org.trade.payment.service.IChannelConfigService;
import org.trade.payment.vo.PaymentMethodVO;
import org.trade.payment.vo.PaymentTypeVO;

import java.util.List;

/**
 * 渠道管理
 *
 * @author sam
 * @since 2024-12-10
 */
@RestController
@AllArgsConstructor
@RequestMapping("paymentClient/common")
@Api(value = "客户端支付公共API", tags = "客户端支付公共API")
public class ClientPaymentCommonApiController extends BladeController {

	private final IChannelConfigService channelConfigService;



	@GetMapping("/fundsMethodPageList")
	@ApiOperationSupport(order = 1)
	@ApiOperation(value = "出金入金方式列表", notes = "列表分页")
	@ApiCrypto
	public R<IPage<PaymentMethodVO>> depositMethodList(@ApiDecryptAes Query query, PaymentMethodDTO paymentMethodDTO) {
		IPage<PaymentMethodVO> pages = channelConfigService.fundsMethodPageList(Condition.getPage(query), paymentMethodDTO);
		return R.data(pages);

	}

	@Deprecated
	@GetMapping("/paymentMethodList")
	@ApiOperationSupport(order = 2)
	@ApiOperation(value = "出入金方式列表", notes = "")
	@ApiCrypto
	public R<List<PaymentTypeVO>> paymentTypeList(@ApiDecryptAes @ApiParam(value = "资金类型(1入金，2出金)", required = true) @RequestParam Integer fundsType) {
		return R.data(channelConfigService.paymentTypeList(fundsType));
	}

}
