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
import org.trade.agent.context.BaseRecord;
import org.trade.agent.context.BaseRecordVO;
import org.trade.agent.entity.AgentTradeRecordsEntity;
import org.trade.agent.vo.TradeRecordsVO;
import org.trade.agent.excel.TradeRecordsExcel;
import com.baomidou.mybatisplus.core.metadata.IPage;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 交易记录表 服务类
 *
 * @author BladeX
 * @since 2025-04-09
 */
public interface ITradeRecordsService extends IService<AgentTradeRecordsEntity> {
	/**
	 * 自定义分页
	 *
	 * @param page
	 * @param tradeRecords
	 * @return
	 */
	IPage<TradeRecordsVO> selectTradeRecordsPage(IPage<TradeRecordsVO> page, TradeRecordsVO tradeRecords);


	/**
	 * 导出数据
	 *
	 * @param queryWrapper
	 * @return
	 */
	List<TradeRecordsExcel> exportTradeRecords(Wrapper<AgentTradeRecordsEntity> queryWrapper);

	BaseRecordVO getUserTradeCount(List<Long> userIds, LocalDateTime startTime, LocalDateTime endTime);
}
