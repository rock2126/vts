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
import org.trade.agent.dto.InvitesCountDTO;
import org.trade.agent.dto.UsersCountDTO;
import org.trade.agent.dto.UsersDTO;
import org.trade.agent.entity.UserStatisticsEntity;
import org.trade.agent.vo.*;
import org.trade.agent.excel.UserStatisticsExcel;
import com.baomidou.mybatisplus.core.metadata.IPage;
import org.springblade.core.mp.base.BaseService;
import java.util.List;
import java.util.Map;

/**
 * 用户交易统计表 服务类
 *
 * @author BladeX
 * @since 2025-04-09
 */
public interface IUserStatisticsService extends IService<UserStatisticsEntity> {
	/**
	 * 自定义分页
	 *
	 * @param page
	 * @param userStatistics
	 * @return
	 */
	IPage<UserStatisticsVO> selectUserStatisticsPage(IPage<UserStatisticsVO> page, UserStatisticsVO userStatistics);


	/**
	 * 导出数据
	 *
	 * @param queryWrapper
	 * @return
	 */
	List<UserStatisticsExcel> exportUserStatistics(Wrapper<UserStatisticsEntity> queryWrapper);

    IPage<AgentCommissionRecordsVO> commissionDetailsListPage(IPage<AgentCommissionRecordsVO> page);

	UserStatisticsVO countData();

	List<InvitesVO> invitesCount(InvitesCountDTO invitesCountDTO);

	AgentCountVO agentCount(UsersDTO usersDTO);

	List<CommissionDataVO> commissionLineCount(InvitesCountDTO invitesCountDTO);

	AgentCountVO userCount(UsersCountDTO usersDTO);
}
