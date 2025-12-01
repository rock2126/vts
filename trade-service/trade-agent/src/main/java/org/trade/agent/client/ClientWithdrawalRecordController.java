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
package org.trade.agent.client;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import org.springblade.core.boot.ctrl.BladeController;
import org.springblade.core.mp.support.Condition;
import org.springblade.core.mp.support.Query;
import org.springblade.core.secure.utils.AuthUtil;
import org.springblade.core.tool.api.R;
import org.springblade.core.tool.utils.Func;
import org.springframework.web.bind.annotation.*;
import org.trade.agent.dto.SettingsDTO;
import org.trade.agent.dto.WithdrawalRecordAuditDTO;
import org.trade.agent.dto.WithdrawalRecordDTO;
import org.trade.agent.dto.WithdrawalRequestDTO;
import org.trade.agent.entity.AgentTradeAccountEntity;
import org.trade.agent.enums.SourceEnum;
import org.trade.agent.service.ISettingsService;
import org.trade.agent.service.ITradeAccountService;
import org.trade.agent.service.IWithdrawalRecordService;
import org.trade.agent.vo.*;

import javax.validation.Valid;
import java.util.List;

/**
 * 提现记录表 控制器
 *
 * @author BladeX
 * @since 2025-04-09
 */
@RestController
@AllArgsConstructor
@RequestMapping("agent/withdrawalRecord")
@Api(value = "代理商后台提现记录", tags = "代理商后台提现记录")
public class ClientWithdrawalRecordController extends BladeController {

	private final IWithdrawalRecordService withdrawalRecordService;

	private final ITradeAccountService tradeAccountService;

	private final ISettingsService settingsService;

	@GetMapping("/page")
	@ApiOperation(value = "钱包流水分页", notes = "传入withdrawalRecord")
	public R<IPage<WithdrawalRecordVO>> page(WithdrawalRecordDTO withdrawalRecordDTO, Query query) {
		withdrawalRecordDTO.setSourceType(SourceEnum.AGENT);
		IPage<WithdrawalRecordVO> pages = withdrawalRecordService.selectWithdrawalRecordPage(Condition.getPage(query), withdrawalRecordDTO);
		return R.data(pages);
	}


	@PostMapping("/submitWithdrawal")
	@ApiOperation(value = "提交提现", notes = "传入settings")
	public R submitWithdrawal(@Valid @RequestBody WithdrawalRequestDTO withdrawalRequestDTO) {
		withdrawalRequestDTO.setUserId(AuthUtil.getUserId());
		return R.status(withdrawalRecordService.submitWithdrawal(withdrawalRequestDTO));
	}

	@GetMapping("/tradeAccountList")
	@ApiOperation(value = "提现交易账户列表", notes = "")
	public R<List<AccountListVO>> tradeAccountList() {
		List<AccountListVO> levelConfigVOList = withdrawalRecordService.tradeAccountList();
		return R.data(levelConfigVOList);
	}

	@GetMapping("/getSettingInfo")
	@ApiOperation(value = "获取配置信息", notes = "")
	public R<SettingsVO> getSettingInfo() {
		SettingsVO settingsVO = settingsService.getSettingInfo();
		return R.data(settingsVO);
	}


}
