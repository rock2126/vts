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
package org.trade.agent.mapper;

import io.lettuce.core.ScanIterator;
import org.trade.agent.dto.InvitesCountDTO;
import org.trade.agent.dto.UserPageDTO;
import org.trade.agent.dto.UsersDTO;
import org.trade.agent.entity.UsersEntity;
import org.trade.agent.vo.InvitationCountVO;
import org.trade.agent.vo.InvitesVO;
import org.trade.agent.vo.UsersVO;
import org.trade.agent.excel.UsersExcel;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import org.apache.ibatis.annotations.Param;
import org.trade.payment.LoginUserVO;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Set;

/**
 * 代理商用户 Mapper 接口
 *
 * @author BladeX
 * @since 2025-04-09
 */
public interface UsersMapper extends BaseMapper<UsersEntity> {

	/**
	 * 自定义分页
	 *
	 * @param page
	 * @param usersDTO
	 * @return
	 */
	List<UsersVO> selectUsersPage(IPage page, @Param("dto") UsersDTO usersDTO);


	/**
	 * 获取导出数据
	 *
	 * @param queryWrapper
	 * @return
	 */
	List<UsersExcel> exportUsers(@Param("ew") Wrapper<UsersEntity> queryWrapper);

	List<LoginUserVO> selectUserAccount(@Param("accountEmailPhone") String accountEmailPhone, @Param("userId") Long userId);

	UsersEntity getUserInfo(@Param("userName") String username);

    List<UsersVO> selectUsersByIds(@Param("userIds") Set<Long> userIds);

	List<Long> findUserIdsByCondition(@Param("dto") UsersDTO dto);

	/**
	 * 分页查询所有后代
	 * @param page
	 * @param topAgentIds
	 * @return
	 */
	List<UsersVO> selectDescendantsByTopAgentIds(IPage page, @Param("topAgentIds") List<Long> topAgentIds);

	List<Long> selectTopAgentIdsByUserIds(@Param("userIds") List<Long> topAgentIds);

	List<Long> selectUserIdsByUserName(@Param("userName") String userName);

    List<InvitesVO> getInvitesByTimeType(@Param("dto") InvitesCountDTO invitesCountDTO);

	List<InvitesVO> getInvitesMultiLevelByTimeType(@Param("dto") InvitesCountDTO invitesCountDTO);

	InvitationCountVO invitationCount(@Param("agentId") Long agentId);

	InvitationCountVO invitationSigleCount(@Param("agentId") Long agentId);

	List<UsersEntity> getTotalMoneyByUserIds(@Param("userIds") List<Long> agentIds,@Param("dto") UsersDTO usersDTO);

	Integer getNextAgentCount(@Param("dto") UsersDTO usersDTO);

    List<Long> getValidAgentIds(@Param("agentIds") List<Long> subAgentIds);

	List<UsersVO> selectUsersList(@Param("dto") UsersDTO usersDTO);

	List<UsersVO> selectAllUsersPage(IPage<UsersVO> page, @Param("dto") UserPageDTO userPageDTO);
}
