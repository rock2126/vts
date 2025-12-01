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
package org.trade.follow.service;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import org.trade.follow.entity.FollowerOrdersEntity;
import org.trade.follow.vo.FollowerOrdersVO;
import org.trade.follow.excel.FollowerOrdersExcel;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import org.trade.follow.vo.detail.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 跟单人订单 服务类
 *
 * @author BladeX
 * @since 2024-07-15
 */
public interface IFollowerOrdersService extends IService<FollowerOrdersEntity> {
	/**
	 * 自定义分页
	 *
	 * @param page
	 * @param followerOrders
	 * @return
	 */
	IPage<FollowerOrdersEntity> selectFollowerOrdersPage(IPage<FollowerOrdersVO> page, FollowerOrdersVO followerOrders);


	/**
	 * 导出数据
	 *
	 * @param queryWrapper
	 * @return
	 */
	List<FollowerOrdersExcel> exportFollowerOrders(Wrapper<FollowerOrdersEntity> queryWrapper);


	/**
	 * 根据带单人Id获取总分润
	 *
	 * @param leadId    带单人Id
	 * @param startTime 开始时间
	 * @param endTime   结束时间
	 * @return
	 */
	BigDecimal getProfitSharing(Long leadId, LocalDateTime startTime, LocalDateTime endTime);


	/**
	 * 根据带单人Id获取跟单总盈亏
	 *
	 * @param leadId    带单人Id
	 * @param startTime 开始时间
	 * @param endTime   结束时间
	 * @return
	 */
	BigDecimal getProfitByLeadId(Long leadId, LocalDateTime startTime, LocalDateTime endTime);

	/**
	 * 根据带单人Id获取跟单总盈亏
	 *
	 * @param leadId    带单人Id
	 * @param startTime 开始时间
	 * @param endTime   结束时间
	 * @return
	 */
	BigDecimal getProfitByLeadIdAndFollowerId(Long leadId, Long followerId, LocalDateTime startTime, LocalDateTime endTime);

	/**
	 * 获取总盈亏
	 *
	 * @param followerId
	 * @param leadId
	 * @return
	 */
	BigDecimal getProfitByFollowerIdByLeadId(Long followerId, Long leadId);

	/**
	 * 获取订单保证金
	 *
	 * @param followerId
	 * @param leadId
	 * @return
	 */
	BigDecimal getOrderMarginTotal(Long followerId, Long leadId);


	/**
	 * 获取总分润
	 *
	 * @param followerId
	 * @param leadId
	 * @return
	 */
	BigDecimal getProfitSharingTotal(Long followerId, Long leadId);


	List<FollowerOrdersEntity> listProfitByFollowerAccountId(Long accountId);

	/**
	 * 查询分润详情
	 *
	 * @param leadId
	 * @return
	 */
	List<ProfitSharingDetailVO> listProfitSharingDetail(IPage page,Long leadId, LocalDateTime startTime, LocalDateTime endTime);


	/**
	 * 历史持仓数据
	 *
	 * @param leadId
	 * @param followerId
	 * @return
	 */
	List<FollowerHistoryOrderVO> listHistoryOrders(IPage page, FollowerHistoryOrderQuery query);

	List<FollowerBagOrderVO> listBagOrders(IPage page, FollowerBagOrderQuery query);

}
