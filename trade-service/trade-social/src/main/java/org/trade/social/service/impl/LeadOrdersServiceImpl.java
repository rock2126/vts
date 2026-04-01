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
package org.trade.social.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import org.trade.core.entity.OrdersEntity;
import org.trade.core.entity.TradeRecordsEntity;
import org.trade.core.enums.TradeType;
import org.trade.social.entity.LeadEntity;
import org.trade.social.entity.LeadOrdersEntity;
import org.trade.social.vo.LeadOrderVO;
import org.trade.social.vo.LeadOrdersVO;
import org.trade.social.excel.LeadOrdersExcel;
import org.trade.social.mapper.LeadOrdersMapper;
import org.trade.social.service.ILeadOrdersService;
import org.springframework.stereotype.Service;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.trade.social.vo.detail.LeadBagOrderQuery;
import org.trade.social.vo.detail.LeadBagOrderVO;
import org.trade.social.vo.detail.HistoryOrderVO;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;

/**
 * 带单人订单 服务实现类
 *
 * @author BladeX
 * @since 2024-07-15
 */
@Service
public class LeadOrdersServiceImpl extends ServiceImpl<LeadOrdersMapper, LeadOrdersEntity> implements ILeadOrdersService {

	@Override
	public IPage<LeadOrdersVO> selectLeadOrdersPage(IPage<LeadOrdersVO> page, LeadOrdersVO leadOrders) {
		return page.setRecords(baseMapper.selectLeadOrdersPage(page, leadOrders));
	}


	@Override
	public List<LeadOrdersExcel> exportLeadOrders(Wrapper<LeadOrdersEntity> queryWrapper) {
		List<LeadOrdersExcel> leadOrdersList = baseMapper.exportLeadOrders(queryWrapper);
		//leadOrdersList.forEach(leadOrders -> {
		//	leadOrders.setTypeName(DictCache.getValue(DictEnum.YES_NO, LeadOrders.getType()));
		//});
		return leadOrdersList;
	}

	@Override
	public List<LeadOrdersEntity> listProfit(Long leadId, LocalDateTime startDatetime, LocalDateTime endDatetime) {
		QueryWrapper<LeadOrdersEntity> queryWrapper = new QueryWrapper<>();
		queryWrapper.le(startDatetime != null, "create_time", startDatetime);
		queryWrapper.ge(endDatetime != null, "create_time", endDatetime);
		queryWrapper.eq("lead_id", leadId);
		queryWrapper.eq("in_out", TradeType.OUT.getCode());
		queryWrapper.isNotNull("profit");
		return this.list(queryWrapper);
	}

	@Override
	public BigDecimal getProfitTotal(Long leadId, LocalDateTime startTime, LocalDateTime endTime) {
		return listProfit(leadId, startTime, endTime).stream().map(LeadOrdersEntity::getProfit).reduce(BigDecimal.ZERO, BigDecimal::add);
	}

	@Override
	public List<LeadOrderVO> listOrders(Long leadId, LocalDateTime startTime, LocalDateTime endTime) {
		return baseMapper.listOrders(leadId, startTime, endTime);
	}

	@Override
	public Long tradeCount(Long leadId) {
		QueryWrapper<LeadOrdersEntity> queryWrapper = new QueryWrapper<>();
		queryWrapper.eq("lead_id", leadId);
		queryWrapper.isNotNull("profit");
		return this.count(queryWrapper);
	}

	@Override
	public IPage<LeadBagOrderVO> listBagOrders(IPage page, Long leadId) {
		LeadBagOrderQuery query = new LeadBagOrderQuery();
		query.setLeadId(leadId);
		return page.setRecords(listBagOrders(page, query));
	}

	public List<LeadBagOrderVO> listBagOrders(IPage page, LeadBagOrderQuery query) {
		return baseMapper.listBagOrders(page, query);
	}

	@Override
	public List<HistoryOrderVO> listHistoryOrders(IPage page, Long leadId) {
		return baseMapper.listHistoryOrders(page, leadId);
	}


	@Override
	public BigDecimal getLeadTradeMarginTotal(Long leadId) {
		return baseMapper.getLeadTradeMarginTotal(leadId);
	}


	@Override
	public OrdersEntity getTradeOrderById(Long tradeOrderId, String status, TradeType tradeType) {
		return baseMapper.getTradeOrderById(tradeOrderId, status, tradeType.getCode());
	}
}
