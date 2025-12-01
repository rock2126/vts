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
package org.trade.payment.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import org.trade.payment.dto.*;
import org.trade.payment.enums.DOrdrderSatusEnum;
import org.trade.payment.mapper.DepositOrderMapper;
import org.trade.payment.mapper.ReceiveResourceMapper;
import org.trade.payment.mapper.WithdrawalOrderMapper;
import org.trade.payment.service.IPaymentReportService;
import org.trade.payment.vo.*;
import org.trade.payment.vo.excel.*;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 渠道入金结算报表 服务实现类
 *
 * @author sam
 * @since 2024-12-13
 */
@Service
public class PaymentReportServiceImpl implements IPaymentReportService {

	@Resource
	private WithdrawalOrderMapper withdrawalOrderMapper;

	@Resource
	private DepositOrderMapper depositOrderMapper;

	@Resource
	private ReceiveResourceMapper receiveResourceMapper;

	private final Integer maxSize = 500000;

	@Override
	public IPage<ChannelDepositReportPageVO> selectChannelDepositReportPage(IPage<ChannelDepositReportPageVO> page, ChannelDepositReportDTO channelDepositReport) {
		//根据日/月维度统计数据
		List<ChannelDepositReportPageVO> channelDepositReportPageVOList = depositOrderMapper.selectChannelDepositReportPage(page, channelDepositReport);
		if(!CollectionUtils.isEmpty(channelDepositReportPageVOList)){
			channelDepositReportPageVOList.forEach(channelDepositReportPageVO -> {
				channelDepositReportPageVO.setChannelReceiptAmount(channelDepositReportPageVO.getOrderAmount().subtract(channelDepositReportPageVO.getPlatformDepositFee()).setScale(2,RoundingMode.DOWN));
				channelDepositReportPageVO.setPlatformAccountAmount(channelDepositReportPageVO.getBaseActualOrderAmount().subtract(channelDepositReportPageVO.getPlatformBaseDepositFee().subtract(channelDepositReportPageVO.getBaseHandlingFee())));
			});
		}
		return page.setRecords(channelDepositReportPageVOList);
	}


	@Override
	public IPage<ChannelWithdrawalReportPageVO> selectChannelWithdrawalReportPage(IPage<ChannelWithdrawalReportPageVO> page, ChannelWithdrawalReportDTO channelWithdrawalReportDTO) {
		//根据日/月维度统计数据
		List<ChannelWithdrawalReportPageVO> channelDepositReportPageVOList = withdrawalOrderMapper.selectChannelWithdrawalReportPage(page, channelWithdrawalReportDTO);
		return page.setRecords(channelDepositReportPageVOList);
	}


	@Override
	public IPage<PlatformDwReportPageVO> selectPlatformDwReportPage(IPage<PlatformDwReportPageVO> page, PlatformDwReportDTO platformDwReportDTO) {
		//根据日/月维度统计数据
		List<PlatformDwReportPageVO> platformDwReportPageVOS = withdrawalOrderMapper.selectPlatformDwReportPage(page, platformDwReportDTO);
		if (!CollectionUtils.isEmpty(platformDwReportPageVOS)) {
			platformDwReportPageVOS.forEach(platformDwReportPageVO -> {
				//平台结余=客户入金金额-客户到账金额-平台手续费合计
				platformDwReportPageVO.setPlatformBalance(platformDwReportPageVO.getCustomerDepositAmount()
					.subtract(platformDwReportPageVO.getCustomrReceiptAmount())
					.subtract(platformDwReportPageVO.getPlatformTotalFee()).setScale(2, RoundingMode.DOWN));
			});
		}
		return page.setRecords(platformDwReportPageVOS);
	}

	@Override
	public List<UserReportExportVO> selectUserReportExport(UserReportVO userReportVO) {
		IPage<UserReportPageVO> page = new Page<>();
		page.setSize(maxSize);
		IPage<UserReportCountVO> iPage = withdrawalOrderMapper.selectUserReportPage(page, userReportVO);
		List<UserReportExportVO> userReportExportVOList = new ArrayList<>();
		if (!CollectionUtils.isEmpty(iPage.getRecords())) {
			iPage.getRecords().forEach(userReportCountVO -> {
				UserReportExportVO userReportExportVO = new UserReportExportVO();
				BeanUtils.copyProperties(userReportCountVO, userReportExportVO);
				userReportExportVOList.add(userReportExportVO);
			});
		}
		if (!CollectionUtils.isEmpty(userReportExportVOList)) {
			userReportExportVOList.forEach(userReportCountVO -> {
				userReportCountVO.setTotalHandlingFee(userReportCountVO.getDepositHandlingFee().
					add(userReportCountVO.getWithdrawHandlingFee()));
				userReportCountVO.setTotalDwAmount(userReportCountVO.getCustomerDepositAmount().
					add(userReportCountVO.getCustomerWithdrawAmount()));
			});
		}
		return userReportExportVOList;
	}

	@Override
	public List<ChannelDepositReportExportVO> exportChannelDepositReportList(ChannelDepositReportDTO channelDepositReportDTO) {
		//根据日/月维度统计数据
		IPage<ChannelDepositReportPageVO> page = new Page<>();
		page.setSize(maxSize);
		List<ChannelDepositReportPageVO> channelDepositReportPageVOList = depositOrderMapper.selectChannelDepositReportPage(page, channelDepositReportDTO);
		List<ChannelDepositReportExportVO> channelDepositReportExportVOList = new ArrayList<>();
		if (!CollectionUtils.isEmpty(channelDepositReportPageVOList)) {
			channelDepositReportPageVOList.forEach(channelDepositReportPageVO -> {
				ChannelDepositReportExportVO channelDepositReportExportVO = new ChannelDepositReportExportVO();
				BeanUtils.copyProperties(channelDepositReportPageVO, channelDepositReportExportVO);
				channelDepositReportExportVOList.add(channelDepositReportExportVO);
			});
		}

		return channelDepositReportExportVOList;
	}

	@Override
	public List<ChannelWithdrawalReportExportVO> exportChannelWithdrawalReportList(ChannelWithdrawalReportDTO channelWithdrawalReportDTO) {
		//根据日/月维度统计数据
		IPage<ChannelWithdrawalReportDTO> page = new Page<>();
		page.setSize(maxSize);
		List<ChannelWithdrawalReportExportVO> channelWithdrawalReportExportVOList = new ArrayList<>();
		List<ChannelWithdrawalReportPageVO> channelDepositReportPageVOList = withdrawalOrderMapper.selectChannelWithdrawalReportPage(page, channelWithdrawalReportDTO);
		if (!CollectionUtils.isEmpty(channelDepositReportPageVOList)) {
			channelDepositReportPageVOList.forEach(channelWithdrawalReportPageVO -> {
				ChannelWithdrawalReportExportVO channelWithdrawalReportExportVO = new ChannelWithdrawalReportExportVO();
				BeanUtils.copyProperties(channelWithdrawalReportPageVO, channelWithdrawalReportExportVO);
				channelWithdrawalReportExportVOList.add(channelWithdrawalReportExportVO);
			});
		}
		return channelWithdrawalReportExportVOList;
	}

	@Override
	public List<PlatformDwReportExportVO> exportPlatformReportList(PlatformDwReportDTO platformDwReportDTO) {
		//根据日/月维度统计数据
		List<PlatformDwReportExportVO> platformDwReportExportVOList = new ArrayList<>();
		IPage<PlatformDwReportPageVO> page = new Page<>();
		page.setSize(maxSize);
		List<PlatformDwReportPageVO> platformDwReportPageVOS = withdrawalOrderMapper.selectPlatformDwReportPage(page, platformDwReportDTO);
		if (!CollectionUtils.isEmpty(platformDwReportPageVOS)) {
			platformDwReportPageVOS.forEach(platformDwReportPageVO -> {
				PlatformDwReportExportVO platformDwReportExportVO = new PlatformDwReportExportVO();
				BeanUtils.copyProperties(platformDwReportPageVO, platformDwReportExportVO);
				platformDwReportExportVOList.add(platformDwReportExportVO);
			});
		}
		if (!CollectionUtils.isEmpty(platformDwReportExportVOList)) {
			platformDwReportExportVOList.forEach(platformDwReportPageVO -> {
				//平台结余=客户入金金额-客户到账金额-平台手续费合计
				platformDwReportPageVO.setPlatformBalance(platformDwReportPageVO.getCustomerDepositAmount()
					.subtract(platformDwReportPageVO.getCustomrReceiptAmount())
					.subtract(platformDwReportPageVO.getPlatformTotalFee()).setScale(2, RoundingMode.DOWN));
			});
		}
		return platformDwReportExportVOList;
	}

	@Override
	public UserReportCountVO userReportCount(UserReportVO userReportVO) {
		UserReportCountVO userReportCountVO = withdrawalOrderMapper.selectUserReportCount(userReportVO);
		return userReportCountVO;
	}

	@Override
	public ChannelDepositReportPageVO channelDepositReportCount(ChannelDepositReportDTO channelDepositReportDTO) {
		ChannelDepositReportPageVO channelDepositReportPageVO = depositOrderMapper.selectChannelDepositReportCount(channelDepositReportDTO);
		if (null != channelDepositReportPageVO) {
			channelDepositReportPageVO.setPlatformAccountAmount(channelDepositReportPageVO.getBaseActualOrderAmount().subtract(channelDepositReportPageVO.getPlatformBaseDepositFee().subtract(channelDepositReportPageVO.getBaseHandlingFee())));
		}
		return channelDepositReportPageVO;
	}

	@Override
	public ChannelWithdrawalReportPageVO channelWithdrawalReportCount(ChannelWithdrawalReportDTO channelWithdrawalReportDTO) {
		return withdrawalOrderMapper.selectChannelWithdrawalReportCount(channelWithdrawalReportDTO);
	}

	@Override
	public PlatformDwReportPageVO platformReportCount(PlatformDwReportVO platformDwReportVO) {
		PlatformDwReportPageVO platformDwReportPageVO = withdrawalOrderMapper.selectPlatformDwReportCount(platformDwReportVO);
		if (null != platformDwReportPageVO) {
			//平台结余=客户入金金额-客户到账金额-平台手续费合计
			platformDwReportPageVO.setPlatformBalance(platformDwReportPageVO.getCustomerDepositAmount()
				.subtract(platformDwReportPageVO.getCustomrReceiptAmount())
				.subtract(platformDwReportPageVO.getPlatformTotalFee()).setScale(2, RoundingMode.DOWN));
		}
		return platformDwReportPageVO;
	}

	@Override
	public IPage<ResourceReportPageVO> receiveResourceReportList(IPage<ResourceReportPageVO> page, ResourceReportDTO resourceReportDTO) {
		DepositOrderReviewQueryDTO depositOrderReviewQueryDTO = new DepositOrderReviewQueryDTO();
		BeanUtils.copyProperties(resourceReportDTO, depositOrderReviewQueryDTO);
		depositOrderReviewQueryDTO.setStatus(2);
		List<ResourceReportPageVO> resourceReportPageVOList = receiveResourceMapper.depositOrderReviewListPage(page, depositOrderReviewQueryDTO);
		if (!CollectionUtils.isEmpty(resourceReportPageVOList)) {
			resourceReportPageVOList.forEach(resourceReportPageVO -> {
				//新兑换汇率(基准汇率*（1+汇差）
				BigDecimal exchangeDiffercnce= null != resourceReportPageVO.getExchangeDifferencePercentage() ? resourceReportPageVO.getExchangeDifferencePercentage().divide(BigDecimal.valueOf(100),8,RoundingMode.DOWN) : BigDecimal.ZERO.divide(BigDecimal.valueOf(100),RoundingMode.DOWN);
				BigDecimal userExchangeDifference = resourceReportPageVO.getExchangeRate().multiply((BigDecimal.valueOf(1).add(exchangeDiffercnce)));
				resourceReportPageVO.setExchangeRate(userExchangeDifference);
				resourceReportPageVO.setResouceAccount(resourceReportPageVO.getAddress());
			});
		}
		page.setRecords(resourceReportPageVOList);
		return page;
	}

	@Override
	public List<ResourceReportExportVO> exportReceiveResourceReportList(ResourceReportDTO resourceReportDTO) {
		IPage page = new Page();
		page.setSize(maxSize);
		DepositOrderReviewQueryDTO depositOrderReviewQueryDTO = new DepositOrderReviewQueryDTO();
		BeanUtils.copyProperties(resourceReportDTO, depositOrderReviewQueryDTO);
		depositOrderReviewQueryDTO.setStatus(2);
		List<ResourceReportPageVO> pageVOS = receiveResourceMapper.depositOrderReviewListPage(page, depositOrderReviewQueryDTO);
		List<ResourceReportExportVO> resourceReportExportVOS = new ArrayList<>();
		if (!CollectionUtils.isEmpty(pageVOS)) {
			pageVOS.forEach(receiveResourcePageVO -> {
				ResourceReportExportVO resourceReportExportVO = new ResourceReportExportVO();
				BeanUtils.copyProperties(receiveResourcePageVO, resourceReportExportVO);
				resourceReportExportVO.setResouceAccount(receiveResourcePageVO.getAddress());
				//新兑换汇率(基准汇率*（1+汇差）
				BigDecimal exchangeDiffercnce= null != receiveResourcePageVO.getExchangeDifferencePercentage() ? receiveResourcePageVO.getExchangeDifferencePercentage().divide(BigDecimal.valueOf(100),8,RoundingMode.DOWN) : BigDecimal.ZERO.divide(BigDecimal.valueOf(100),RoundingMode.DOWN);
				BigDecimal userExchangeDifference = receiveResourcePageVO.getExchangeRate().multiply((BigDecimal.valueOf(1).add(exchangeDiffercnce)));
				receiveResourcePageVO.setExchangeRate(userExchangeDifference);
				resourceReportExportVOS.add(resourceReportExportVO);
			});
		}
		return resourceReportExportVOS;
	}

	@Override
	public ResourceReportPageVO receiveResourceReportCount(ResourceReportDTO resourceReportDTO) {
		resourceReportDTO.setStatus(DOrdrderSatusEnum.SUCCESS.getStatus());
		return receiveResourceMapper.receiveResourceReportCount(resourceReportDTO);
	}

	@Override
	public IPage<UserReportPageVO> selectUserReportPage(IPage<UserReportPageVO> page, UserReportVO userReportVO) {
		//查询结果拼装层级关系
		IPage<UserReportCountVO> iPage = withdrawalOrderMapper.selectUserReportPage(page, userReportVO);
		List<UserReportCountVO> userReportCountVOList = iPage.getRecords();
		List<UserReportPageVO> userReportPageVOList = new ArrayList<>();
		if (!CollectionUtils.isEmpty(userReportCountVOList)) {
			// 按 account分组
			Map<String, List<UserReportCountVO>> groupedByAccount = userReportCountVOList.stream()
				.collect(Collectors.groupingBy(UserReportCountVO::getAccount));
			groupedByAccount.forEach((account, reportCountVOList) -> {
				UserReportPageVO userReportPageVO = new UserReportPageVO();
				userReportPageVO.setAccount(account);
				userReportPageVO.setUserReportCountVOList(reportCountVOList);
				if (!CollectionUtils.isEmpty(reportCountVOList)) {
					reportCountVOList.forEach(userReportCountVO -> {
						//出入金合计=入金金额+入金手续费-到账金额
						userReportCountVO.setTotalHandlingFee(userReportCountVO.getDepositHandlingFee().
							add(userReportCountVO.getWithdrawHandlingFee()));
						userReportCountVO.setTotalDwAmount(userReportCountVO.getCustomerDepositAmount().add(userReportCountVO.getDepositHandlingFee()).
							subtract(userReportCountVO.getWithdrawalReceiptAmount()));
					});
				}
				userReportPageVOList.add(userReportPageVO);
			});
		}
		IPage<UserReportPageVO> userReportPageVOIPage = new Page<>();
		userReportPageVOIPage.setPages(iPage.getPages());
		userReportPageVOIPage.setSize(userReportPageVOIPage.getSize());
		userReportPageVOIPage.setRecords(userReportPageVOList);
		userReportPageVOIPage.setCurrent(userReportPageVOIPage.getCurrent());
		userReportPageVOIPage.setTotal(userReportPageVOIPage.getTotal());
		return userReportPageVOIPage;

	}


}
