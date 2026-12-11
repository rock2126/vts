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
import org.apache.ibatis.annotations.Param;
import org.springframework.util.CollectionUtils;
import org.trade.core.enums.TradeType;
import org.trade.social.entity.FollowerOrdersEntity;
import org.trade.social.entity.LeadEntity;
import org.trade.social.vo.FollowerOrdersVO;
import org.trade.social.excel.FollowerOrdersExcel;
import org.trade.social.mapper.FollowerOrdersMapper;
import org.trade.social.service.IFollowerOrdersService;
import org.springframework.stereotype.Service;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.trade.social.vo.detail.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.Objects;

/**
 * 跟单人订单 服务实现类
 *
 * @author BladeX
 * @since 2024-07-15
 */
@Service
public class FollowerOrdersServiceImpl extends ServiceImpl<FollowerOrdersMapper, FollowerOrdersEntity> implements IFollowerOrdersService {

	@Override
	public IPage<FollowerOrdersEntity> selectFollowerOrdersPage(IPage<FollowerOrdersVO> page, FollowerOrdersVO followerOrders) {
		return null;
	}


	@Override
	public List<FollowerOrdersExcel> exportFollowerOrders(Wrapper<FollowerOrdersEntity> queryWrapper) {
		return null;
	}

	@Override
	public BigDecimal getProfitSharing(Long leadId, LocalDateTime startTime, LocalDateTime endTime) {
		QueryWrapper<FollowerOrdersEntity> queryWrapper = new QueryWrapper<>();
		queryWrapper.eq("lead_id", leadId);
		queryWrapper.eq("in_out", TradeType.OUT.getCode());
		queryWrapper.isNotNull("profit_sharing_amount");
		queryWrapper.ge(startTime != null, "profit_sharing_time", startTime);
		queryWrapper.le(endTime != null, "profit_sharing_time", endTime);
		List<FollowerOrdersEntity> followerOrdersEntities = list(queryWrapper);
		if (CollectionUtils.isEmpty(followerOrdersEntities)) {
			return BigDecimal.ZERO;
		}
		return followerOrdersEntities.stream().map(FollowerOrdersEntity::getProfitSharingAmount).reduce(BigDecimal.ZERO, BigDecimal::add);
	}


	@Override
	public BigDecimal getProfitByLeadId(Long leadId, LocalDateTime startTime, LocalDateTime endTime) {
		QueryWrapper<FollowerOrdersEntity> queryWrapper = new QueryWrapper<>();
		queryWrapper.eq("lead_id", leadId);
		queryWrapper.eq("in_out", TradeType.OUT.getCode());
		queryWrapper.isNotNull("profit");
		queryWrapper.ge(startTime != null, "create_time", startTime);
		queryWrapper.le(endTime != null, "create_time", endTime);
		List<FollowerOrdersEntity> followerOrdersEntities = list(queryWrapper);
		if (CollectionUtils.isEmpty(followerOrdersEntities)) {
			return BigDecimal.ZERO;
		}
		return followerOrdersEntities.stream().map(FollowerOrdersEntity::getProfit).reduce(BigDecimal.ZERO, BigDecimal::add);
	}

	@Override
	public BigDecimal getProfitByLeadIdAndFollowerId(Long leadId, Long followerId, LocalDateTime startTime, LocalDateTime endTime) {
		QueryWrapper<FollowerOrdersEntity> queryWrapper = new QueryWrapper<>();
		queryWrapper.eq("lead_id", leadId);
		queryWrapper.eq("follower_id", followerId);
		queryWrapper.eq("in_out", TradeType.OUT.getCode());
		queryWrapper.isNotNull("profit");
		queryWrapper.ge(startTime != null, "create_time", startTime);
		queryWrapper.le(endTime != null, "create_time", endTime);
		List<FollowerOrdersEntity> followerOrdersEntities = list(queryWrapper);
		if (CollectionUtils.isEmpty(followerOrdersEntities)) {
			return BigDecimal.ZERO;
		}
		return followerOrdersEntities.stream().map(FollowerOrdersEntity::getProfit).reduce(BigDecimal.ZERO, BigDecimal::add);
	}

	@Override
	public BigDecimal getProfitByFollowerIdByLeadId(Long followerId, Long leadId) {
		QueryWrapper<FollowerOrdersEntity> queryWrapper = new QueryWrapper<>();
		queryWrapper.eq("follower_id", followerId);
		queryWrapper.eq("lead_id", leadId);
		queryWrapper.eq("in_out", TradeType.OUT.getCode());
		List<FollowerOrdersEntity> followerOrdersEntities = list(queryWrapper);
		if (CollectionUtils.isEmpty(followerOrdersEntities)) {
			return BigDecimal.ZERO;
		}
		return followerOrdersEntities.stream().map(FollowerOrdersEntity::getProfit).filter(Objects::nonNull).reduce(BigDecimal.ZERO, BigDecimal::add);
	}

	@Override
	public BigDecimal getOrderMarginTotal(Long followerId, Long leadId) {
		QueryWrapper<FollowerOrdersEntity> queryWrapper = new QueryWrapper<>();
		queryWrapper.eq("follower_id", followerId);
		queryWrapper.eq("lead_id", leadId);
		queryWrapper.eq("in_out", TradeType.IN.getCode());
		List<FollowerOrdersEntity> followerOrdersEntities = list(queryWrapper);
		if (CollectionUtils.isEmpty(followerOrdersEntities)) {
			return BigDecimal.ZERO;
		}
		return followerOrdersEntities.stream().map(FollowerOrdersEntity::getOrderMargin).filter(Objects::nonNull).reduce(BigDecimal.ZERO, BigDecimal::add);
	}

	@Override
	public BigDecimal getProfitSharingTotal(Long followerId, Long leadId) {
		QueryWrapper<FollowerOrdersEntity> queryWrapper = new QueryWrapper<>();
		queryWrapper.eq("follower_id", followerId);
		queryWrapper.eq("lead_id", leadId);
		queryWrapper.eq("in_out", TradeType.OUT.getCode());
		List<FollowerOrdersEntity> followerOrdersEntities = list(queryWrapper);
		if (CollectionUtils.isEmpty(followerOrdersEntities)) {
			return BigDecimal.ZERO;
		}
		return followerOrdersEntities.stream().map(FollowerOrdersEntity::getProfitSharingAmount).filter(Objects::nonNull).reduce(BigDecimal.ZERO, BigDecimal::add);
	}

	@Override
	public List<FollowerOrdersEntity> listProfitByFollowerAccountId(Long accountId) {
		QueryWrapper<FollowerOrdersEntity> queryWrapper = new QueryWrapper<>();
		queryWrapper.eq("trade_account_id", accountId);
		queryWrapper.eq("in_out", TradeType.OUT.getCode());
		queryWrapper.isNotNull("profit");
		return list(queryWrapper);
	}

	@Override
	public List<ProfitSharingDetailVO> listProfitSharingDetail(IPage page, Long leadId, LocalDateTime startTime, LocalDateTime endTime) {
		return baseMapper.listProfitSharingDetail(page, leadId, startTime, endTime);
	}

	@Override
	public List<FollowerHistoryOrderVO> listHistoryOrders(IPage page, FollowerHistoryOrderQuery query) {
		return baseMapper.listHistoryOrders(page, query);
	}

	@Override
	public List<FollowerBagOrderVO> listBagOrders(IPage page, FollowerBagOrderQuery query) {
		return baseMapper.listBagOrders(page, query);
	}

}
