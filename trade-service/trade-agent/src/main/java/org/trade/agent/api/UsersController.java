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
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import lombok.AllArgsConstructor;
import org.springblade.core.boot.ctrl.BladeController;
import org.springblade.core.mp.support.Condition;
import org.springblade.core.mp.support.Query;
import org.springblade.core.tool.api.R;
import org.springframework.beans.BeanUtils;
import org.springframework.web.bind.annotation.*;
import org.trade.agent.dto.*;
import org.trade.agent.enums.SourceEnum;
import org.trade.agent.enums.UserTypeEnum;
import org.trade.agent.service.*;
import org.trade.agent.vo.*;

import javax.validation.Valid;
import java.util.List;

/**
 * 代理商用户 控制器
 *
 * @author BladeX
 * @since 2025-04-09
 */
@RestController
@AllArgsConstructor
@RequestMapping("agentApi/users")
@Api(value = "运营后台用户列表", tags = "运营后台用户列表")
public class UsersController extends BladeController {

	private final IUsersService usersService;

	private final ILevelConfigService levelConfigService;

	private final IRebateConfigService rebateConfigService;

	private final IUserStatisticsService userStatisticsService;

	private final IMultiLevelConfigService multiLevelConfigService;

	private final ICommissionRecordsService commissionRecordsService;


	@GetMapping("/rebateStandardsQuery")
	@ApiOperation(value = "返佣标准查询", notes = "传入users")
	public R<RebateInfoVO> rebateStandardsQuery(SubUsersDTO subUsersDTO) {
		RebateInfoVO rebateInfoVO = usersService.rebateStandardsQuery(subUsersDTO);
		return R.data(rebateInfoVO);
	}


	@PostMapping("/rebateConfigUpdate")
	@ApiOperation(value = "返佣配置修改", notes = "传入users")
	public R rebateConfigUpdate(@Valid @RequestBody RebateConfigUpdateDTO rebateConfigUpdateDTO) {
		Boolean result = rebateConfigService.rebateConfigUpdate(rebateConfigUpdateDTO);
		return R.status(result);
	}


	@GetMapping("/subUserListQuery")
	@ApiOperation(value = "子用户列表查询", notes = "传入users")
	public R<List<UsersVO>> subUserListQuery(SubUsersDTO subUsersDTO) {
		subUsersDTO.setPlatformType(UserTypeEnum.USER);
		List<UsersVO> usersVOList = usersService.subUserListQuery(subUsersDTO);
		return R.data(usersVOList);
	}


	@GetMapping("/page")
	@ApiOperation(value = "代理商列表分页", notes = "传入users")
	public R<IPage<UsersVO>> page(UsersDTO usersDTO, Query query) {
		usersDTO.setPlatformType(UserTypeEnum.USER);
		IPage<UsersVO> pages = usersService.selectUsersListPage(Condition.getPage(query), usersDTO);
		return R.data(pages);
	}

	@GetMapping("/userPage")
	@ApiOperation(value = "客户列表分页", notes = "传入users")
	public R<IPage<UsersVO>> userPage(UserPageDTO userPageDTO, Query query) {
		IPage<UsersVO> pages = usersService.userPage(Condition.getPage(query), userPageDTO);
		return R.data(pages);
	}

	@PostMapping("/saveAgent")
	@ApiOperation(value = "添加代理", notes = "传入agentAddDTO")
	public R saveAgent(@Valid @RequestBody AgentAddDTO agentAddDTO) {
		agentAddDTO.getMultiLevelConfigDTOList().forEach(multiLevelConfigDTO -> {
			multiLevelConfigDTO.setId(null);
		});
		return R.status(usersService.saveAgent(agentAddDTO));
	}

	@PostMapping("/bindAgent")
	@ApiOperation(value = "绑定代理", notes = "")
	public R bindAgent(@Valid @RequestBody AgentBindDTO agentBindDTO) {
		return R.status(usersService.bindAgent(agentBindDTO));
	}


	@GetMapping("/multiLevelConfigList")
	@ApiOperation(value = "多层级配置列表", notes = "")
	public R<List<CommonMultiLevelConfigVO>> multiLevelConfigList(@ApiParam(value = "代理商用户ID", required = false) @RequestParam(required = false) Long agentId) {
		List<CommonMultiLevelConfigVO> commonMultiLevelConfigVOList = multiLevelConfigService.multiLevelConfigList(agentId);
		return R.data(commonMultiLevelConfigVOList);
	}

	@GetMapping("/levelConfigList")
	@ApiOperation(value = "代理等级列表", notes = "")
	public R<List<LevelConfigListVO>> levelConfigList() {
		List<LevelConfigListVO> levelConfigVOList = levelConfigService.levelConfigList();
		return R.data(levelConfigVOList);
	}

	@GetMapping("/levelRebateConfigList")
	@ApiOperation(value = "代理等级返佣配置列表", notes = "")
	public R<List<RebateConfigVO>> levelRebateConfigList(@ApiParam(value = "等级ID", required = true) @RequestParam Long levelId) {
		List<RebateConfigVO> levelConfigVOList = rebateConfigService.levelRebateConfigList(levelId);
		return R.data(levelConfigVOList);
	}

	@GetMapping("/agentCount")
	@ApiOperation(value = "代理商统计", notes = "传入usersDTO")
	public R<AgentCountVO> agentCount(UsersDTO usersDTO) {
		AgentCountVO agentCount = userStatisticsService.agentCount(usersDTO);
		return R.data(agentCount);
	}

	@GetMapping("/userCount")
	@ApiOperation(value = "用户列表统计", notes = "传入usersDTO")
	public R<AgentCountVO> userCount(UsersCountDTO usersDTO) {
		AgentCountVO agentCount = userStatisticsService.userCount(usersDTO);
		return R.data(agentCount);
	}


}
