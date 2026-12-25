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
package org.trade.agent.api;

import com.baomidou.mybatisplus.core.metadata.IPage;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Operation;
import lombok.AllArgsConstructor;
import org.springblade.core.boot.ctrl.BladeController;
import org.springblade.core.mp.support.Condition;
import org.springblade.core.mp.support.Query;
import org.springblade.core.secure.BladeUser;
import org.springblade.core.secure.annotation.PreAuth;
import org.springblade.core.secure.utils.AuthUtil;
import org.springblade.core.tool.api.R;
import org.springblade.core.tool.constant.BladeConstant;
import org.springblade.core.tool.constant.RoleConstant;
import org.springblade.core.tool.utils.DateUtil;
import org.springblade.core.tool.utils.Func;
import org.springframework.web.bind.annotation.*;
import org.trade.agent.dto.WithdrawalRecordAuditDTO;
import org.trade.agent.dto.WithdrawalRecordDTO;
import org.trade.agent.entity.WithdrawalRecordEntity;
import org.trade.agent.enums.SourceEnum;
import org.trade.agent.enums.TransactionTypeEnum;
import org.trade.agent.excel.WithdrawalRecordExcel;
import org.trade.agent.service.IWithdrawalRecordService;
import org.trade.agent.vo.WithdrawalRecordCountVO;
import org.trade.agent.vo.WithdrawalRecordVO;

import jakarta.validation.Valid;

/**
 * 提现记录表 控制器
 *
 * @author BladeX
 * @since 2025-04-09
 */
@RestController
@AllArgsConstructor
@PreAuth(RoleConstant.HAS_ROLE_ADMIN)
@RequestMapping("agentApi/withdrawalRecord")
@Tag(name = "运营后台提现记录")
public class WithdrawalRecordController extends BladeController {

	private final IWithdrawalRecordService withdrawalRecordService;

	@GetMapping("/count")
	@Operation(summary = "未提已提佣金统计", description = "传入withdrawalRecord")
	public R<WithdrawalRecordCountVO> withdrawalRecordCount(WithdrawalRecordDTO withdrawalRecordDTO) {
		WithdrawalRecordCountVO withdrawalRecordCountVO = withdrawalRecordService.withdrawalRecordCount(withdrawalRecordDTO);
		return R.data(withdrawalRecordCountVO);
	}

	/**
	 * 提现记录表 自定义分页
	 */
	@GetMapping("/page")
	@Operation(summary = "分页", description = "传入withdrawalRecord")
	public R<IPage<WithdrawalRecordVO>> page(WithdrawalRecordDTO withdrawalRecordDTO, Query query) {
		withdrawalRecordDTO.setSourceType(SourceEnum.MANAGER);
		withdrawalRecordDTO.setTransactionType(TransactionTypeEnum.OUT);
		IPage<WithdrawalRecordVO> pages = withdrawalRecordService.selectWithdrawalRecordPage(Condition.getPage(query), withdrawalRecordDTO);
		return R.data(pages);
	}

	@PostMapping("/refuseOrPass")
	@Operation(summary = "拒绝/通过", description = "传入withdrawalRecord")
	public R refuseOrPass(@Valid @RequestBody WithdrawalRecordAuditDTO withdrawalRecordAuditDTO) {
		return R.status(withdrawalRecordService.refuseOrPass(withdrawalRecordAuditDTO));
	}



}
