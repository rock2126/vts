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
package org.trade.crm.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.github.xiaoymin.knife4j.annotations.ApiOperationSupport;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import lombok.AllArgsConstructor;
import org.springblade.core.boot.ctrl.BladeController;
import org.springblade.core.mp.support.Condition;
import org.springblade.core.mp.support.Query;
import org.springblade.core.secure.annotation.PreAuth;
import org.springblade.core.tool.api.R;
import org.springblade.core.tool.constant.RoleConstant;
import org.springblade.core.tool.utils.Func;
import org.springframework.web.bind.annotation.*;
import org.trade.crm.entity.BankCardEntity;
import org.trade.crm.service.IBankCardService;
import org.trade.crm.vo.BankCardVO;
import org.trade.crm.wrapper.BankCardWrapper;
import springfox.documentation.annotations.ApiIgnore;

import javax.validation.Valid;
import java.util.Map;

/**
 * 银行卡 控制器
 *
 * @author trade
 * @since 2024-05-11
 */
@RestController
@AllArgsConstructor
@RequestMapping("crm/bankCard")
@Api(value = "银行卡", tags = "银行卡接口")
@PreAuth(RoleConstant.HAS_ROLE_ADMIN)
public class BankCardController extends BladeController {

	private final IBankCardService bankCardService;

	/**
	 * 银行卡 详情
	 */
	@GetMapping("/detail")
	@ApiOperationSupport(order = 1)
	@ApiOperation(value = "详情", notes = "传入bankCard")
	public R<BankCardVO> detail(BankCardEntity bankCard) {
		BankCardEntity detail = bankCardService.getOne(Condition.getQueryWrapper(bankCard));
		return R.data(BankCardWrapper.build().entityVO(detail));
	}
	/**
	 * 银行卡 分页
	 */
	@GetMapping("/list")
	@ApiOperationSupport(order = 2)
	@ApiOperation(value = "分页", notes = "传入bankCard")
	public R<IPage<BankCardVO>> list(@ApiIgnore @RequestParam Map<String, Object> bankCard, Query query) {
		IPage<BankCardEntity> pages = bankCardService.page(Condition.getPage(query), Condition.getQueryWrapper(bankCard, BankCardEntity.class));
		return R.data(BankCardWrapper.build().pageVO(pages));
	}

	/**
	 * 银行卡 自定义分页
	 */
	@GetMapping("/page")
	@ApiOperationSupport(order = 3)
	@ApiOperation(value = "分页", notes = "传入bankCard")
	public R<IPage<BankCardVO>> page(BankCardVO bankCard, Query query) {
		IPage<BankCardVO> pages = bankCardService.selectBankCardPage(Condition.getPage(query), bankCard);
		return R.data(pages);
	}

	/**
	 * 银行卡 新增
	 */
	@PostMapping("/save")
	@ApiOperationSupport(order = 4)
	@ApiOperation(value = "新增", notes = "传入bankCard")
	public R save(@Valid @RequestBody BankCardEntity bankCard) {
		return R.status(bankCardService.save(bankCard));
	}

	/**
	 * 银行卡 修改
	 */
	@PostMapping("/update")
	@ApiOperationSupport(order = 5)
	@ApiOperation(value = "修改", notes = "传入bankCard")
	public R update(@Valid @RequestBody BankCardEntity bankCard) {
		return R.status(bankCardService.updateById(bankCard));
	}

	/**
	 * 银行卡 新增或修改
	 */
	@PostMapping("/submit")
	@ApiOperationSupport(order = 6)
	@ApiOperation(value = "新增或修改", notes = "传入bankCard")
	public R submit(@Valid @RequestBody BankCardEntity bankCard) {
		return R.status(bankCardService.saveOrUpdate(bankCard));
	}

	/**
	 * 银行卡 删除
	 */
	@PostMapping("/remove")
	@ApiOperationSupport(order = 7)
	@ApiOperation(value = "删除", notes = "传入ids")
	public R remove(@ApiParam(value = "主键集合", required = true) @RequestParam String ids) {
		return R.status(bankCardService.removeByIds(Func.toLongList(ids)));
	}


}
