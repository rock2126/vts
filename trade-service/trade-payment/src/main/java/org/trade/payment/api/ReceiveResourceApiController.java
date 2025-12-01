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
import org.trade.payment.dto.ReceiveResourceAddDTO;
import org.trade.payment.dto.ReceiveResourceOperationDTO;
import org.trade.payment.dto.ReceiveResourceQueryDTO;
import org.trade.payment.dto.ReceiveResourceUpdateDTO;
import org.trade.payment.entity.ReceiveResource;
import org.trade.payment.service.IReceiveResourceService;
import org.trade.payment.vo.PaymentVO;
import org.trade.payment.vo.ReceiveResourcePageVO;
import org.trade.payment.vo.ReceiveResourceVO;
import org.trade.payment.wrapper.ReceiveResourceWrapper;

import javax.validation.Valid;
import java.util.List;


@RestController
@AllArgsConstructor
@RequestMapping("paymentApi/receive")
@Api(value = "收款资源管理", tags = "收款资源管理")
public class ReceiveResourceApiController extends BladeController {

	private final IReceiveResourceService receiveResourceService;



	@GetMapping("/paymentTypeList")
	@ApiOperationSupport(order = 2)
	@ApiOperation(value = "支付类型列表", notes = "")
	public R<List<PaymentVO>> paymentTypeList() {
		return R.data(receiveResourceService.paymentTypeList());
	}

	@GetMapping("/receiveResourceListPage")
	@ApiOperationSupport(order = 1)
	@ApiOperation(value = "收款资源分页列表", notes = "")
	public R<IPage<ReceiveResourcePageVO>> receiveResourceListPage(@Valid ReceiveResourceQueryDTO receiveResourceQueryDTO, Query query) {
		IPage<ReceiveResourcePageVO> pages = receiveResourceService.receiveResourceListPage(Condition.getPage(query), receiveResourceQueryDTO);
		return R.data(pages);
	}

	@PostMapping("/save")
	@ApiOperationSupport(order = 2)
	@ApiLog(value = "支付收款资源新增")
	@ApiOperation(value = "新增", notes = "")
	public R save(@Valid @RequestBody ReceiveResourceAddDTO receiveResourceAddDTO) {
		receiveResourceAddDTO.setUserId(AuthUtil.getUserId());
		Boolean result = receiveResourceService.saveReceiveResource(receiveResourceAddDTO);
		return R.status(result);
	}

	@PostMapping("/update")
	@ApiOperationSupport(order = 3)
	@ApiLog(value = "支付收款资源修改")
	@ApiOperation(value = "修改", notes = "")
	public R update(@Valid @RequestBody ReceiveResourceUpdateDTO receiveResourceUpdateDTO) {
		Boolean result = receiveResourceService.updateReceiveResource(receiveResourceUpdateDTO);
		return R.status(result);
	}

	@PostMapping("/operation")
	@ApiOperationSupport(order = 4)
	@ApiLog(value = "支付收款资源禁启用")
	@ApiOperation(value = "禁启用", notes = "")
	public R operation(@Valid @RequestBody ReceiveResourceOperationDTO receiveResourceOperationDTO) {
		Boolean result = receiveResourceService.operation(receiveResourceOperationDTO);
		return R.status(result);
	}

	@GetMapping("/detail")
	@ApiOperationSupport(order = 5)
	@ApiOperation(value = "详情", notes = "")
	public R<ReceiveResourceVO> detail(ReceiveResource receiveResource) {
		ReceiveResource detail = receiveResourceService.getById(receiveResource.getId());
		return R.data(ReceiveResourceWrapper.build().entityVO(detail));
	}

}
