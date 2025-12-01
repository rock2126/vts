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
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import lombok.AllArgsConstructor;
import org.springblade.core.boot.ctrl.BladeController;
import org.springblade.core.mp.support.Condition;
import org.springblade.core.mp.support.Query;
import org.springblade.core.tool.api.R;
import org.springframework.web.bind.annotation.*;
import org.trade.agent.dto.*;
import org.trade.agent.entity.UsersEntity;
import org.trade.agent.enums.UserTypeEnum;
import org.trade.agent.service.IRebateConfigService;
import org.trade.agent.service.IUserStatisticsService;
import org.trade.agent.service.IUsersService;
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
@RequestMapping("agent/users")
@Api(value = "代理商后台用户列表", tags = "代理商后台用户列表")
public class ClientUsersController extends BladeController {

	private final IUsersService usersService;
	private final IRebateConfigService rebateConfigService;
	private final IUserStatisticsService userStatisticsService;

	@GetMapping("/userPage")
	@ApiOperation(value = "名下客户列表", notes = "传入users")
	public R<IPage<UsersVO>> userPage(UsersDTO usersDTO, Query query) {
		usersDTO.setPlatformType(UserTypeEnum.AGENT);
		IPage<UsersVO> pages = usersService.selectUsersListPage(Condition.getPage(query), usersDTO);
		return R.data(pages);
	}

	@GetMapping("/rebateStandardsQuery")
	@ApiOperation(value = "返佣标准查询", notes = "传入users")
	public R<RebateInfoVO> rebateStandardsQuery(SubUsersDTO subUsersDTO) {
		RebateInfoVO rebateInfoVO = usersService.rebateStandardsQuery(subUsersDTO);
		return R.data(rebateInfoVO);
	}


	@GetMapping("/subUserList")
	@ApiOperation(value = "子用户列表查询", notes = "传入users")
	public R<List<UsersVO>> subUserList(SubUsersDTO subUsersDTO) {
		subUsersDTO.setPlatformType(UserTypeEnum.AGENT);
		List<UsersVO> usersVOList = usersService.subUserListQuery(subUsersDTO);
		return R.data(usersVOList);
	}


	@GetMapping("/agentDataCount")
	@ApiOperation(value = "代理商统计", notes = "传入usersDTO")
	public R<AgentCountDataVO> agentCount(UsersDTO usersDTO) {
		AgentCountDataVO agentCount = usersService.agentDataCount(usersDTO);
		return R.data(agentCount);
	}

	@PostMapping("/addRemark")
	@ApiOperation(value = "新增备注", notes = "传入usersDTO")
	public R addRemark(@Valid @RequestBody UsersRemarkAddDTO usersRemarkAddDTO) {
		UsersEntity usersEntity = usersService.getById(usersRemarkAddDTO.getId());
		usersEntity.setRemark(usersRemarkAddDTO.getRemark());
		return R.status(usersService.saveOrUpdate(usersEntity));
	}


	@PostMapping("/agentRebateConfigUpdate")
	@ApiOperation(value = "返佣配置修改", notes = "传入users")
	public R agentRebateConfigUpdate(@Valid @RequestBody AgentRebateConfigUpdateDTO agentRebateConfigUpdateDTO) {
		Boolean result = rebateConfigService.agentRebateConfigUpdate(agentRebateConfigUpdateDTO);
		return R.status(result);
	}

	@GetMapping("/getUserInfo")
	@ApiOperation(value = "查询用户信息", notes = "")
	public R<UserInfoVO> getUserInfo(@ApiParam(value = "id", required = false) @RequestParam(required = false) Long id) {
		UserInfoVO userInfoVO = usersService.getUserInfo(id);
		return R.data(userInfoVO);
	}


	@GetMapping("/getMyCountData")
	@ApiOperation(value = "代理个人数据查看", notes = "传入usersDTO")
	public R<AgentCountVO> userCount(MyDataCountDTO myDataCountDTO) {
		UsersCountDTO usersDTO = new UsersCountDTO();
		usersDTO.setUserId(myDataCountDTO.getUserId());
		AgentCountVO agentCount = userStatisticsService.userCount(usersDTO);
		return R.data(agentCount);
	}


}
