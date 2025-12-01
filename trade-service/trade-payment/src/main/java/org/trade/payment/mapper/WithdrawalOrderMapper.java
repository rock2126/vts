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
package org.trade.payment.mapper;

import org.trade.payment.dto.*;
import org.trade.payment.entity.WithdrawalOrderEntity;
import org.trade.payment.vo.*;
import org.trade.payment.excel.WithdrawalOrderExcel;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 出金订单管理表 Mapper 接口
 *
 * @author sam
 * @since 2024-12-11
 */
public interface WithdrawalOrderMapper extends BaseMapper<WithdrawalOrderEntity> {


	List<WithdrawalOrderDetailCPageVO> selectWithdrawalOrderDetailPage(IPage page, @Param("dto") WithdrawalOrderDetailReqDTO withdrawalOrderSearchDTO);


	List<WithdrawalOrderCommonVO> selectWithdrawalOrderPage(IPage page, @Param("dto") WithdrawalOrderSearchDTO withdrawalOrderSearchDTO);

	List<WithdrawalOrderCommonVO> selectClientWithdrawalOrderPage(IPage page, @Param("dto") WithdrawalOrderSearchDTO withdrawalOrderSearchDTO);


	List<WithdrawalOrderCPageVO> selectWithdrawalOrderCPage(IPage page, @Param("dto") WithdrawalOrderReqDTO withdrawalOrderReqDTO);


	/**
	 * 获取导出数据
	 *
	 * @param queryWrapper
	 * @return
	 */
	List<WithdrawalOrderExcel> exportWithdrawalOrder(@Param("ew") Wrapper<WithdrawalOrderEntity> queryWrapper);


	/**
	 * 客户出入金报表
	 * @param page
	 * @param userReportVO
	 * @return
	 */
	IPage<UserReportCountVO> selectUserReportPage(IPage<UserReportPageVO> page, @Param("dto") UserReportVO userReportVO);


	/**
	 * 渠道出金报表
	 * @param page
	 * @param channelWithdrawalReport
	 * @return
	 */
	List<ChannelWithdrawalReportPageVO> selectChannelWithdrawalReportPage(IPage page,@Param("dto") ChannelWithdrawalReportDTO channelWithdrawalReport);


	/**
	 * 平台出入金报表
	 * @param page
	 * @param platformDwReportDTO
	 * @return
	 */
	List<PlatformDwReportPageVO> selectPlatformDwReportPage(IPage<PlatformDwReportPageVO> page, @Param("dto") PlatformDwReportDTO platformDwReportDTO);


	UserReportCountVO selectUserReportCount(@Param("dto") UserReportVO userReportVO);

	PlatformDwReportPageVO selectPlatformDwReportCount(@Param("dto") PlatformDwReportVO platformDwReportVO);

	ChannelWithdrawalReportPageVO selectChannelWithdrawalReportCount(@Param("dto") ChannelWithdrawalReportDTO channelWithdrawalReportDTO);
}
