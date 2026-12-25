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
import org.trade.agent.dto.CommissionRecordsDTO;
import org.trade.agent.dto.InvitesCountDTO;
import org.trade.agent.dto.SubCommissionRecordsDTO;
import org.trade.agent.entity.CommissionRecordsEntity;
import org.trade.agent.vo.*;
import org.trade.agent.excel.CommissionRecordsExcel;
import com.baomidou.mybatisplus.core.metadata.IPage;
import org.springblade.core.mp.base.BaseService;
import java.util.List;

/**
 * 代理商返佣记录表 服务类
 *
 * @author BladeX
 * @since 2025-04-09
 */
public interface ICommissionRecordsService extends IService<CommissionRecordsEntity> {
	/**
	 * 自定义分页
	 *
	 * @param page
	 * @param commissionRecordsDTO
	 * @return
	 */
	IPage<CommissionRecordsVO> selectCommissionRecordsPage(IPage<CommissionRecordsVO> page, CommissionRecordsDTO commissionRecordsDTO);


	/**
	 * 导出数据
	 *
	 * @param queryWrapper
	 * @return
	 */
	List<CommissionRecordsExcel> exportCommissionRecords(Wrapper<CommissionRecordsEntity> queryWrapper);

	CommissionRecordsCountVO commissionRecordsCount(CommissionRecordsDTO commissionRecordsDTO);

	List<CommissionRecordsVO> subUserList(SubCommissionRecordsDTO subCommissionRecordsDTO);

    void processRebate();

	void processOrderJob();

	List<AgentCommissionRecordsVO> commissionDetailsListPage(IPage<AgentCommissionRecordsVO> page, Long agentId);

	List<CommissionDataVO> commissionLineCount(InvitesCountDTO invitesCountDTO);

	List<CommissionDataVO> commissionCount();

	InvitationCountVO invitationCount(Long agentId);

	void instantSettlement();

	void processRecords(List<CommissionRecordsEntity> records, org.trade.agent.enums.StatisticPeriodEnum periodType);

	void handlerTradeOrder(org.trade.agent.entity.AgentTradeRecordsEntity record);
}
