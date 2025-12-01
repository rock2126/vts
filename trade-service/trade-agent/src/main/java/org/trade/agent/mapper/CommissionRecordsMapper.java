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
import org.springblade.system.entity.User;
import org.trade.agent.count.AgentCommissionTotal;
import org.trade.agent.count.AgentFundStats;
import org.trade.agent.dto.AgentCommissionRecordsDTO;
import org.trade.agent.dto.CommissionRecordsDTO;
import org.trade.agent.dto.UsersDTO;
import org.trade.agent.entity.CommissionRecordsEntity;
import org.trade.agent.enums.CountTimeTypeEnum;
import org.trade.agent.vo.*;
import org.trade.agent.excel.CommissionRecordsExcel;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import org.apache.ibatis.annotations.Param;

import java.util.Date;
import java.util.List;

/**
 * 代理商返佣记录表 Mapper 接口
 *
 * @author BladeX
 * @since 2025-04-09
 */
public interface CommissionRecordsMapper extends BaseMapper<CommissionRecordsEntity> {

	/**
	 * 自定义分页
	 *
	 * @param page
	 * @param commissionRecordsDTO
	 * @return
	 */
	List<CommissionRecordsVO> selectCommissionRecordsPage(IPage page,@Param("dto") CommissionRecordsDTO commissionRecordsDTO);


	List<AgentCommissionRecordsVO> commissionDetailsListPage(IPage page, @Param("agentId") Long agentId);
	/**
	 * 获取导出数据
	 *
	 * @param queryWrapper
	 * @return
	 */
	List<CommissionRecordsExcel> exportCommissionRecords(@Param("ew") Wrapper<CommissionRecordsEntity> queryWrapper);

	CommissionRecordsCountVO commissionRecordsCount(@Param("dto") CommissionRecordsDTO commissionRecordsDTO);


	/**
	 * 批量查询代理商未结算返佣（每个代理商自己）
	 */
	List<AgentCommissionTotal> getUnsettledCommissionsByAgentIds(@Param("agentIds") List<Long> agentIds,@Param("dto") UsersDTO usersDTO);

	/**
	 * 根据用户ID列表查询总产生佣金（包含已结算+未结算分组）
	 */
	List<AgentCommissionTotal> getTotalCommissionByUserIds(@Param("agentIds") List<Long> agentIds, @Param("dto") UsersDTO userDTO);

	AgentCommissionRecordsVO getTotalCommissionByTime(@Param("dto") UsersDTO usersDTO);

	/**
	 * 根据用户ID列表查询总产生佣金（包含已结算+未结算，不分组）
	 * @param agentIds
	 * @return
	 */
	AgentCommissionTotal getOneTotalCommissionByUserIds(@Param("agentIds") List<Long> agentIds,@Param("startDate") Date startDate,@Param("endDate") Date endDate);

	/**
	 * 名下客户累计产生佣金
	 * @param agentIds
	 * @return
	 */
	List<AgentCommissionTotal> getSubUserCommissionsByAgentIds(@Param("agentIds") List<Long> agentIds,@Param("dto") UsersDTO usersDTO);


	List<CommissionDataVO> commissionCount(@Param("agentId") Long agentId, @Param("countTimeType") CountTimeTypeEnum countTimeTypeEnum);

	InvitationCountVO invitationCount(@Param("agentId") Long agentId);

	List<CommissionRecordsEntity> selectCommissionByUserIds(@Param("userIdList") List<String> userIdList,@Param("dto") UsersDTO usersDTO,@Param("agentIds") List<Long> agentIds);

	CommissionRecordsCountVO commissionRecordsGroupCount(@Param("dto") CommissionRecordsDTO commissionRecordsDTO);
}
