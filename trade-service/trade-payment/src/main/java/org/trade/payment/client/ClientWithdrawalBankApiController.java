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
import io.swagger.annotations.ApiParam;
import lombok.AllArgsConstructor;
import org.springblade.core.api.crypto.annotation.crypto.ApiCrypto;
import org.springblade.core.api.crypto.annotation.decrypt.ApiDecryptAes;
import org.springblade.core.boot.ctrl.BladeController;
import org.springblade.core.log.annotation.ApiLog;
import org.springblade.core.mp.support.Condition;
import org.springblade.core.mp.support.Query;
import org.springblade.core.tool.api.R;
import org.springframework.web.bind.annotation.*;
import org.trade.payment.dto.WithdrawalBankModifyDTO;
import org.trade.payment.service.IWithdrawalBankService;
import org.trade.payment.vo.WithdrawalBankPageVO;

import javax.validation.Valid;

/**
 * 用户出金地址管理表 控制器
 *
 * @author sam
 * @since 2024-12-11
 */
@RestController
@AllArgsConstructor
@RequestMapping("paymentClient/withdrawalBank")
@Api(value = "客户端出金银行卡管理", tags = "客户端出金银行卡管理")
public class ClientWithdrawalBankApiController extends BladeController {

	private final IWithdrawalBankService withdrawalBankService;


	@GetMapping("/pageList")
	@ApiOperationSupport(order = 1)
	@ApiOperation(value = "出金银行卡分页列表", notes = "")
	@ApiCrypto
	public R<IPage<WithdrawalBankPageVO>> bankPageList(@ApiDecryptAes Query query) {
		IPage<WithdrawalBankPageVO> pages = withdrawalBankService.selectWithdrawalBankPage(Condition.getPage(query));
		return R.data(pages);
	}


	@PostMapping("/modify")
	@ApiOperationSupport(order = 2)
	@ApiOperation(value = "银行卡信息修改", notes = "")
	@ApiLog(value = "支付银行卡信息修改")
	public R modifyWithdrawalBank(@Valid @RequestBody WithdrawalBankModifyDTO withdrawalBankModifyDTO) {
		boolean result = withdrawalBankService.modifyWithdrawalBank(withdrawalBankModifyDTO);
		return R.status(result);
	}


	@PostMapping("/remove")
	@ApiOperationSupport(order = 3)
	@ApiOperation(value = "银行卡信息删除", notes = "传入id")
	@ApiLog(value = "支付银行卡信息删除")
	public R remove(@ApiParam(value = "主键ID", required = true) @RequestParam Long id) {
		return R.status(withdrawalBankService.deleteLogic(id));
	}


}
