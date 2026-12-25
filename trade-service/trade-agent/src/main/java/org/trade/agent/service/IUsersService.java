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
package org.trade.agent.service;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.extension.service.IService;
import org.apache.ibatis.annotations.Param;
import org.trade.agent.dto.*;
import org.trade.agent.entity.LevelConfigEntity;
import org.trade.agent.entity.UsersEntity;
import org.trade.agent.vo.*;
import org.trade.agent.excel.UsersExcel;
import com.baomidou.mybatisplus.core.metadata.IPage;

import java.util.Date;
import java.util.List;

/**
 * 代理商用户 服务类
 *
 * @author BladeX
 * @since 2025-04-09
 */
public interface IUsersService extends IService<UsersEntity> {
	/**
	 * 自定义分页
	 *
	 * @param page
	 * @param usersDTO
	 * @return
	 */
	IPage<UsersVO> selectUsersPage(IPage<UsersVO> page, UsersDTO usersDTO);


	/**
	 * 导出数据
	 *
	 * @param queryWrapper
	 * @return
	 */
	List<UsersExcel> exportUsers(Wrapper<UsersEntity> queryWrapper);

	List<UsersVO> subUserListQuery(SubUsersDTO subUsersDTO);

	Boolean saveAgent(AgentAddDTO agentAddDTO);



	Boolean bindAgent(AgentBindDTO agentBindDTO);

	RebateInfoVO rebateStandardsQuery(SubUsersDTO subUsersDTO);

	AgentLevelConfigVO agentRebateStandardsQuery(SubUsersDTO subUsersDTO, LevelConfigEntity levelConfigEntity);



	AgentCountDataVO agentDataCount(UsersDTO usersDTO);

	Boolean levelUpdate(LevelUpdateDTO levelUpdateDTO);

	Boolean upgradeAgent(UpgradeAgentDTO upgradeAgentDTO);


	public Boolean moneyChange(MoneyChangeDTO moneyChangeDTO);

	UserInfoVO getUserInfo(Long id);

	IPage<UsersVO> selectUsersListPage(IPage<UsersVO> page, UsersDTO usersDTO);


	List<InvitesVO> selectInvitesCount(InvitesCountDTO invitesCountDTO);

	List<InvitesVO> getInvitesMultiLevelByTimeType(InvitesCountDTO invitesCountDTO);

	InvitationCountVO invitationCount(@Param("agentId") Long agentId);

	InvitationCountVO invitationSignleCount(Long agentId);

	Boolean agentReg(UserRegsiterDTO userStatisticsVO);

	Boolean sendCheckCode(SendCheckCodeDTO sendCheckCodeDTO);

	Boolean userReg(UserRegDTO userRegDTO);

	Boolean modifyPwd(ModifyPwdDTO modifyPwdDTO);

	List<Long> getValidAgentIds(List<Long> subAgentIds);

	String getRegType();

	IPage<UsersVO> userPage(IPage<UsersVO> page, UserPageDTO userPageDTO);

	boolean isInSubtree(Long ancestorId, Long targetUserId);

	void assertInSubtree(Long targetUserId);
}
