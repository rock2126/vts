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

import org.trade.agent.context.BaseRecord;
import org.trade.agent.context.BaseRecordVO;
import org.trade.agent.count.AgentTradeStats;
import org.trade.agent.dto.UsersDTO;
import org.trade.agent.entity.AgentTradeRecordsEntity;
import org.trade.agent.vo.TradeRecordsVO;
import org.trade.agent.excel.TradeRecordsExcel;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 交易记录表 Mapper 接口
 *
 * @author BladeX
 * @since 2025-04-09
 */
public interface TradeRecordsMapper extends BaseMapper<AgentTradeRecordsEntity> {

	/**
	 * 自定义分页
	 *
	 * @param page
	 * @param tradeRecords
	 * @return
	 */
	List<TradeRecordsVO> selectTradeRecordsPage(IPage page, TradeRecordsVO tradeRecords);


	/**
	 * 获取导出数据
	 *
	 * @param queryWrapper
	 * @return
	 */
	List<TradeRecordsExcel> exportTradeRecords(@Param("ew") Wrapper<AgentTradeRecordsEntity> queryWrapper);


	/**
	 * 根据用户ID列表批量统计交易数据
	 * @param userIds 用户ID列表
	 * @return 按用户ID分组的交易统计
	 */
	List<AgentTradeStats> selectTradeStatsByUserIds(@Param("userIds") List<Long> userIds,@Param("dto") UsersDTO usersDTO);


	AgentTradeStats selectOneTradeStatsByUserIdsAndTime(@Param("userIds") List<Long> userIds,@Param("dto") UsersDTO usersDTO);

	/**
	 * 根据多个用户查询交易订单数据
	 * @param userIds
	 * @return
	 */
	BaseRecordVO selectTradeRecordsCount(@Param("userIds") List<Long> userIds, @Param("startTime") LocalDateTime startTime, @Param("endTime") LocalDateTime endTime);

	TradeRecordsVO selectTotalTradeRecordsByTime(@Param("dto") UsersDTO usersDTO);

	TradeRecordsVO selectUserTotalTradeRecordsByTime(@Param("dto") UsersDTO usersDTO);
}
