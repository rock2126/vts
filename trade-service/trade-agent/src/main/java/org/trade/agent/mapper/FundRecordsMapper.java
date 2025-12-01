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

import org.trade.agent.count.AgentFundStats;
import org.trade.agent.dto.UsersDTO;
import org.trade.agent.entity.FundRecordsEntity;
import org.trade.agent.vo.FundRecordsCountVO;
import org.trade.agent.vo.FundRecordsVO;
import org.trade.agent.excel.FundRecordsExcel;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 资金出入金记录表 Mapper 接口
 *
 * @author BladeX
 * @since 2025-04-09
 */
public interface FundRecordsMapper extends BaseMapper<FundRecordsEntity> {

	/**
	 * 自定义分页
	 *
	 * @param page
	 * @param fundRecords
	 * @return
	 */
	List<FundRecordsVO> selectFundRecordsPage(IPage page, FundRecordsVO fundRecords);


	/**
	 * 获取导出数据
	 *
	 * @param queryWrapper
	 * @return
	 */
	List<FundRecordsExcel> exportFundRecords(@Param("ew") Wrapper<FundRecordsEntity> queryWrapper);

	void batchUpdateStatus(List<FundRecordsEntity> funds);

	/**
	 * 根据用户ID列表批量统计资金数据
	 * @param userIds 用户ID列表
	 * @return 按用户ID分组的资金统计
	 */
	List<AgentFundStats> selectFundStatsByUserIds(@Param("userIds") List<Long> userIds,@Param("dto") UsersDTO usersDTO);

	//AgentFundStats selectOneFundStatsByUserIds(@Param("userIds") List<Long> userIds);

	AgentFundStats selectOneFundStatsByUserIdsAndTime(@Param("userIds") List<Long> userIds,@Param("dto") UsersDTO usersDTO);

    List<FundRecordsEntity> selectFundRecordsByPeriod(@Param("startTime") LocalDateTime startTime, @Param("endTime") LocalDateTime endTime);

    FundRecordsCountVO selectTotalFundRecordByTime(@Param("dto") UsersDTO usersDTO);


	FundRecordsCountVO selectUserTotalFundRecordByTime(@Param("dto") UsersDTO usersDTO);
}
