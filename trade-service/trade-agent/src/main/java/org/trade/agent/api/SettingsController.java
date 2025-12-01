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
import com.github.xiaoymin.knife4j.annotations.ApiOperationSupport;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import lombok.AllArgsConstructor;
import org.springblade.core.boot.ctrl.BladeController;
import org.springblade.core.mp.support.Condition;
import org.springblade.core.mp.support.Query;
import org.springblade.core.tool.api.R;
import org.springframework.beans.BeanUtils;
import org.springframework.util.CollectionUtils;
import org.springframework.web.bind.annotation.*;
import org.trade.agent.dto.SettingsDTO;
import org.trade.agent.entity.SettingsEntity;
import org.trade.agent.entity.UserStatisticsEntity;
import org.trade.agent.service.ILevelConfigService;
import org.trade.agent.service.IRebateConfigService;
import org.trade.agent.service.ISettingsService;
import org.trade.agent.service.ITradeSymbolGroupService;
import org.trade.agent.vo.*;

import javax.validation.Valid;
import java.util.List;
import java.util.Map;

/**
 * 代理商设置表 控制器
 *
 * @author BladeX
 * @since 2025-04-09
 */
@RestController
@AllArgsConstructor
@RequestMapping("agentApi/settings")
@Api(value = "运营后台代理商模式设置", tags = "运营后台代理商模式设置")
public class SettingsController extends BladeController {

	private final ISettingsService settingsService;

	private final ITradeSymbolGroupService tradeSymbolGroupService;

	@GetMapping("/settingsQuery")
	@ApiOperation(value = "代理模式设置查询", notes = "传入settings")
	public R<SettingsVO> settingsQuery() {
		SettingsVO settingsVO = settingsService.settingsQuery();
		return R.data(settingsVO);
	}

	@PostMapping("/saveOrUpdate")
	@ApiOperation(value = "代理模式设置保存/更新", notes = "传入settings")
	public R saveOrUpdate(@Valid @RequestBody SettingsDTO settingsDTO) {
		return R.status(settingsService.saveOrUpdateSettings(settingsDTO));
	}

	@GetMapping("/accountGroupList")
	@ApiOperation(value = "账户组列表", notes = "传入dto")
	public R<List<AgentAccountGroupVO>> accountGroupList() {
		return R.data(settingsService.accountGroupList());
	}


	@GetMapping("/tradeSymbolsTree")
	@ApiOperation(value = "交易组品种树", notes = "传入账户组ID")
	public R<List<AgentTradeSymbolGroupVO>> tradeSymbolsTree(@ApiParam(value = "accountGroupId", required = false) @RequestParam(required = false) Long accountGroupId) {
		return R.data(tradeSymbolGroupService.getSymbolGroupsWithSymbols(accountGroupId));
	}


}
