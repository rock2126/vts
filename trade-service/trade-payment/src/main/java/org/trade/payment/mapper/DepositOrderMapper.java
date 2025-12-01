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

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.trade.payment.dto.*;
import org.trade.payment.entity.DepositOrderEntity;
import org.trade.payment.entity.ReceiveResource;
import org.trade.payment.excel.DepositOrderExcel;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import org.apache.ibatis.annotations.Param;
import org.trade.payment.vo.*;

import java.math.BigDecimal;
import java.util.List;

/**
 * 入金订单表 Mapper 接口
 *
 * @author sam
 * @since 2024-12-11
 */
public interface DepositOrderMapper extends BaseMapper<DepositOrderEntity> {


	List<DepositOrderPageVO> selectDepositOrderPage(IPage page, @Param("dto") DepositOrderQueryDTO depositOrderQueryDTO);


	List<DepositOrderPageVO> selectClientDepositOrderPage(IPage page, @Param("dto") DepositOrderQueryDTO depositOrderQueryDTO);


	List<DepositOrderCPageVO> selectDepositUerOrderPage(IPage page, @Param("dto") DepositOrderReqDTO depositOrderReqDTO);




	/**
	 * 获取导出数据
	 *
	 * @param queryWrapper
	 * @return
	 */
	List<DepositOrderExcel> exportDepositOrder(@Param("ew") Wrapper<DepositOrderEntity> queryWrapper);

	List<DwReportVO> getDwReportData(@Param("dto") DwReportReqDTO dwReportReqDTO);


	/**
	 * 渠道入金报表
	 * @param page
	 * @param channelDepositReport
	 * @return
	 */
	List<ChannelDepositReportPageVO> selectChannelDepositReportPage(IPage<ChannelDepositReportPageVO> page, @Param("dto") ChannelDepositReportDTO channelDepositReport);


	List<DepositOrderDetailCPageVO> selectDepositOrderUserDetailPage(IPage<DepositOrderDetailCPageVO> page, @Param("dto") DepositOrderDetailReqDTO depositOrderDetailReqDTO);

	ChannelDepositReportPageVO selectChannelDepositReportCount(@Param("dto")  ChannelDepositReportDTO channelDepositReportDTO);

	List<DepositOrderReviewPageVO> depositOrderReviewListPage(IPage page, @Param("dto") DepositOrderReviewQueryDTO depositOrderReviewQueryDTO);

	BigDecimal selectByTotalDepositOrderAmount(@Param("dto") ReceiveResouceDTO receiveResouceDTO);
}
