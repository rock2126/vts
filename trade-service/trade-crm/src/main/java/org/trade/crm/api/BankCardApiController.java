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
package org.trade.crm.api;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.github.xiaoymin.knife4j.annotations.ApiOperationSupport;
import io.jsonwebtoken.lang.Assert;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import lombok.AllArgsConstructor;
import org.springblade.common.utils.I18nUtil;
import org.springblade.core.boot.ctrl.BladeController;
import org.springblade.core.log.annotation.ApiLog;
import org.springblade.core.mp.support.Condition;
import org.springblade.core.mp.support.Query;
import org.springblade.core.secure.annotation.PreAuth;
import org.springblade.core.tool.api.R;
import org.springframework.web.bind.annotation.*;
import org.trade.crm.entity.BankCardEntity;
import org.trade.crm.service.IBankCardService;
import org.trade.crm.vo.BankCardVO;
import org.trade.crm.vo.ExamineVO;
import org.trade.crm.wrapper.BankCardWrapper;
import springfox.documentation.annotations.ApiIgnore;

import javax.validation.Valid;
import javax.validation.constraints.NotNull;
import java.util.Map;

/**
 * 银行卡绑定 控制器
 *
 * @author trade
 * @since 2024-05-11
 */
@RestController
@AllArgsConstructor
@RequestMapping("crmApi/bankCard")
@Api(value = "银行卡绑定", tags = "银行卡绑定接口")
public class BankCardApiController extends BladeController {

	private final IBankCardService bankCardService;

	/**
	 * 银行卡绑定 详情
	 */
	@GetMapping("/detail")
	@ApiOperationSupport(order = 10)
	@PreAuth("hasPermission('crm:bankCard:detail')")
	@ApiOperation(value = "银行卡绑定-详情", notes = "传入ID")
	public R<BankCardVO> detail(@ApiParam(value = "主键id", required = true) @NotNull @RequestParam Long id) {
		BankCardEntity bankCardDetail = bankCardService.getById(id);
		Assert.notNull(bankCardDetail, I18nUtil.language("validate.not_null", "bankCardDetail"));
		return R.data(BankCardWrapper.build().entityVO(bankCardDetail));
	}
	/**
	 * 银行卡绑定 分页
	 */
	@GetMapping("/list")
	@ApiOperationSupport(order = 20)
	@PreAuth("hasPermission('crm:bankCard:list')")
	@ApiOperation(value = "银行卡绑定-分页", notes = "传入bankCard")
	public R<IPage<BankCardVO>> list(@ApiIgnore @RequestParam Map<String, Object> bankCard, Query query) {
		QueryWrapper<BankCardEntity> queryWrapper = Condition.getQueryWrapper(bankCard, BankCardEntity.class);
		queryWrapper.eq("is_deleted", 0);
		queryWrapper.orderByDesc("created_time");
		IPage<BankCardEntity> pages = bankCardService.page(Condition.getPage(query), queryWrapper);
		return R.data(BankCardWrapper.build().pageVO(pages));
	}

	/**
	 * 银行卡绑定 审核
	 */
	@ApiLog(value = "银行卡绑定-审核")
	@PostMapping("/update")
	@ApiOperationSupport(order = 30)
	@PreAuth("hasPermission('crm:bankCard:update')")
	@ApiOperation(value = "银行卡绑定-审核", notes = "传入examineVO")
	public R examine(@Valid @RequestBody ExamineVO examineVO) {
		return R.status(bankCardService.examine(examineVO));
	}

	/**
	 * 银行卡绑定 删除
	 */
	@ApiLog(value = "银行卡绑定-删除")
	@PostMapping("/remove")
	@ApiOperationSupport(order = 40)
	@PreAuth("hasPermission('crm:bankCard:remove')")
	@ApiOperation(value = "银行卡绑定-删除", notes = "传入id")
	public R remove(@ApiParam(value = "主键id", required = true) @NotNull @RequestParam Long id) {
		BankCardEntity bankCard = bankCardService.getById(id);
		Assert.notNull(bankCard, I18nUtil.language("validate.not_null", "bankCard"));
		bankCard.setIsDeleted(true);
		return R.status(bankCardService.saveOrUpdate(bankCard));
	}

}
