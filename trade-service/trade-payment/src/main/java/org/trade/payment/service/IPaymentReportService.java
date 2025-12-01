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
package org.trade.payment.service;

import org.trade.payment.dto.ChannelDepositReportDTO;
import org.trade.payment.dto.ChannelWithdrawalReportDTO;
import org.trade.payment.dto.PlatformDwReportDTO;
import org.trade.payment.dto.ResourceReportDTO;
import org.trade.payment.vo.*;
import com.baomidou.mybatisplus.core.metadata.IPage;
import org.trade.payment.vo.excel.*;

import java.util.List;

/**
 * 渠道入金结算报表 服务类
 *
 * @author sam
 * @since 2024-12-13
 */
public interface IPaymentReportService {
	/**
	 * 自定义分页
	 *
	 * @param page
	 * @param channelDepositReport
	 * @return
	 */
	IPage<ChannelDepositReportPageVO> selectChannelDepositReportPage(IPage<ChannelDepositReportPageVO> page, ChannelDepositReportDTO channelDepositReport);



	IPage<UserReportPageVO> selectUserReportPage(IPage<UserReportPageVO> page, UserReportVO rserReportVO);


	IPage<ChannelWithdrawalReportPageVO> selectChannelWithdrawalReportPage(IPage<ChannelWithdrawalReportPageVO> page, ChannelWithdrawalReportDTO channelWithdrawalReport);


	IPage<PlatformDwReportPageVO> selectPlatformDwReportPage(IPage<PlatformDwReportPageVO> page, PlatformDwReportDTO platformDwReportDTO);


	List<UserReportExportVO> selectUserReportExport(UserReportVO userReportVO);

	List<ChannelDepositReportExportVO> exportChannelDepositReportList(ChannelDepositReportDTO channelDepositReportDTO);

	List<ChannelWithdrawalReportExportVO> exportChannelWithdrawalReportList( ChannelWithdrawalReportDTO channelWithdrawalReportDTO);

	List<PlatformDwReportExportVO> exportPlatformReportList(PlatformDwReportDTO platformDwReportVO);

	UserReportCountVO userReportCount(UserReportVO userReportVO);

	ChannelDepositReportPageVO channelDepositReportCount(ChannelDepositReportDTO channelDepositReportDTO);

	ChannelWithdrawalReportPageVO channelWithdrawalReportCount(ChannelWithdrawalReportDTO channelWithdrawalReportDTO);

	PlatformDwReportPageVO platformReportCount(PlatformDwReportVO platformDwReportVO);

	IPage<ResourceReportPageVO> receiveResourceReportList(IPage<ResourceReportPageVO> page, ResourceReportDTO resourceReportDTO);

	List<ResourceReportExportVO> exportReceiveResourceReportList(ResourceReportDTO resourceReportDTO);

	ResourceReportPageVO receiveResourceReportCount(ResourceReportDTO resourceReportDTO);
}
