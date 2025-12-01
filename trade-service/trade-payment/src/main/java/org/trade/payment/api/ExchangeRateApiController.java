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
import io.swagger.annotations.ApiParam;
import lombok.AllArgsConstructor;
import org.springblade.core.boot.ctrl.BladeController;
import org.springblade.core.log.annotation.ApiLog;
import org.springblade.core.mp.support.Condition;
import org.springblade.core.mp.support.Query;
import org.springblade.core.secure.utils.AuthUtil;
import org.springblade.core.tool.api.R;
import org.springframework.web.bind.annotation.*;
import org.trade.payment.dto.ExchangeRateAddDTO;
import org.trade.payment.dto.ExchangeRateSearchDTO;
import org.trade.payment.dto.ExchangeRateUpdateDTO;
import org.trade.payment.entity.ExchangeRateEntity;
import org.trade.payment.service.IExchangeRateService;
import org.trade.payment.vo.ExchangeRateVO;
import org.trade.payment.wrapper.ExchangeRateWrapper;

import javax.validation.Valid;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 汇率管理表 控制器
 *
 * @author sam
 * @since 2024-12-12
 */
@RestController
@AllArgsConstructor
@RequestMapping("paymentApi/exchangeRate")
@Api(value = "汇率管理", tags = "汇率管理")
public class ExchangeRateApiController extends BladeController {

	private final IExchangeRateService exchangeRateService;

	/**
	 * 汇率管理表 详情
	 */
	@GetMapping("/detail")
	@ApiOperationSupport(order = 1)
	@ApiOperation(value = "详情", notes = "传入exchangeRate")
	public R<ExchangeRateVO> detail(ExchangeRateEntity exchangeRate) {
		ExchangeRateEntity detail = exchangeRateService.getOne(Condition.getQueryWrapper(exchangeRate));
		return R.data(ExchangeRateWrapper.build().entityVO(detail));
	}

	/**
	 * 汇率管理表 分页
	 */
	@GetMapping("/list")
	@ApiOperationSupport(order = 2)
	@ApiOperation(value = "分页", notes = "exchangeRateSearchVO")
	public R<IPage<ExchangeRateVO>> list(ExchangeRateSearchDTO exchangeRateSearchDTO, Query query) {
		Map<String, Object> exchangeRate = new HashMap<>();
		exchangeRate.put("currencyName", exchangeRateSearchDTO.getCurrencyName());
		exchangeRate.put("currencyCode", exchangeRateSearchDTO.getCurrencyCode());
		exchangeRate.put("is_deleted", 0);
		IPage<ExchangeRateEntity> pages = exchangeRateService.page(Condition.getPage(query), Condition.getQueryWrapper(exchangeRate, ExchangeRateEntity.class)
			.orderByDesc("create_time"));
		return R.data(ExchangeRateWrapper.build().pageVO(pages));
	}


	/**
	 * 汇率管理表 新增
	 */
	@PostMapping("/save")
	@ApiOperationSupport(order = 3)
	@ApiLog(value = "支付汇率新增")
	@ApiOperation(value = "新增", notes = "传入exchangeRateAddVO")
	public R save(@Valid @RequestBody ExchangeRateAddDTO exchangeRateAddDTO) {
		exchangeRateAddDTO.setUserId(AuthUtil.getUserId());
		Boolean result = exchangeRateService.saveExchangeRate(exchangeRateAddDTO);
		return R.status(result);
	}


	/**
	 * 汇率管理表 修改
	 */
	@PostMapping("/update")
	@ApiOperationSupport(order = 4)
	@ApiLog(value = "支付汇率修改")
	@ApiOperation(value = "修改", notes = "传入exchangeRateUpdateVO")
	public R update(@Valid @RequestBody ExchangeRateUpdateDTO exchangeRateUpdateDTO) {
		return R.status(exchangeRateService.updateExchangeRate(exchangeRateUpdateDTO));
	}

	/**
	 * 汇率管理表 删除
	 */
	@PostMapping("/remove")
	@ApiOperationSupport(order = 5)
	@ApiLog(value = "支付汇率删除")
	@ApiOperation(value = "逻辑删除", notes = "传入ID")
	public R remove(@ApiParam(value = "主键ID", required = true) @RequestParam Long id) {
		return R.status(exchangeRateService.deleteLogic(id));
	}


	@PostMapping("/symbolTypeList")
	@ApiOperationSupport(order = 6)
	@ApiOperation(value = "汇率出入金币种列表", notes = "")
	public R<List<ExchangeRateVO>> symbolTypeList() {
		return R.data(exchangeRateService.symbolTypeList());
	}


}
