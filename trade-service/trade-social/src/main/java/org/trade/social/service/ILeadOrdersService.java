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
package org.trade.social.service;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import org.trade.core.entity.OrdersEntity;
import org.trade.core.entity.TradeRecordsEntity;
import org.trade.core.enums.TradeType;
import org.trade.social.entity.LeadEntity;
import org.trade.social.entity.LeadOrdersEntity;
import org.trade.social.vo.LeadOrderVO;
import org.trade.social.vo.LeadOrdersVO;
import org.trade.social.excel.LeadOrdersExcel;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import org.trade.social.vo.detail.LeadBagOrderVO;
import org.trade.social.vo.detail.HistoryOrderVO;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 带单人订单 服务类
 *
 * @author BladeX
 * @since 2024-07-15
 */
public interface ILeadOrdersService extends IService<LeadOrdersEntity> {
	/**
	 * 自定义分页
	 *
	 * @param page
	 * @param leadOrders
	 * @return
	 */
	IPage<LeadOrdersVO> selectLeadOrdersPage(IPage<LeadOrdersVO> page, LeadOrdersVO leadOrders);


	/**
	 * 导出数据
	 *
	 * @param queryWrapper
	 * @return
	 */
	List<LeadOrdersExcel> exportLeadOrders(Wrapper<LeadOrdersEntity> queryWrapper);

	/**
	 * 查询带单人盈亏订单
	 *
	 * @param leadId    带单人
	 * @param startTime 开始时间
	 * @param endTime   结束时间
	 * @return
	 */
	List<LeadOrdersEntity> listProfit(Long leadId, LocalDateTime startTime, LocalDateTime endTime);

	/**
	 * 查询带单人盈亏订单
	 *
	 * @param leadId    带单人
	 * @param startTime 开始时间
	 * @param endTime   结束时间
	 * @return
	 */
	BigDecimal getProfitTotal(Long leadId, LocalDateTime startTime, LocalDateTime endTime);

	/**
	 * 获取带单人订单
	 *
	 * @param leadId    带单人Id
	 * @param startTime 开始时间
	 * @param endTime   结束时间
	 * @return
	 */
	List<LeadOrderVO> listOrders(Long leadId, LocalDateTime startTime, LocalDateTime endTime);

	/**
	 * 获取带单人交易次数
	 *
	 * @param leadId
	 * @return
	 */
	Long tradeCount(Long leadId);

	/**
	 * 获取带单人持仓订单
	 *
	 * @param leadId 带单人Id
	 * @return
	 */
	IPage<LeadBagOrderVO> listBagOrders(IPage page,Long leadId);

	/**
	 * 获取带单人已平仓订单
	 *
	 * @param leadId 带单人Id
	 * @return
	 */
	List<HistoryOrderVO> listHistoryOrders(IPage page,Long leadId);

	/**
	 * 获取带人单交易总金额
	 *
	 * @param leadId 带单人Id
	 * @return
	 */
	BigDecimal getLeadTradeMarginTotal(Long leadId);



	OrdersEntity getTradeOrderById(Long tradeOrderId, String status, TradeType tradeType);


}
