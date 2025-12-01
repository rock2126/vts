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
package org.trade.payment.api;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.github.xiaoymin.knife4j.annotations.ApiOperationSupport;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import org.springblade.core.boot.ctrl.BladeController;
import org.springblade.core.excel.util.ExcelUtil;
import org.springblade.core.mp.support.Condition;
import org.springblade.core.mp.support.Query;
import org.springblade.core.secure.BladeUser;
import org.springblade.core.tool.api.R;
import org.springblade.core.tool.utils.DateUtil;
import org.springblade.system.entity.CountryEntity;
import org.springframework.web.bind.annotation.*;
import org.trade.payment.dto.*;
import org.trade.payment.service.IPaymentReportService;
import org.trade.payment.vo.*;
import org.trade.payment.vo.excel.*;
import springfox.documentation.annotations.ApiIgnore;

import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;
import java.util.List;
import java.util.Map;

/**
 * 渠道入金结算报表 控制器
 *
 * @author sam
 * @since 2024-12-13
 */
@RestController
@AllArgsConstructor
@RequestMapping("paymentApi/report")
@Api(value = "报表管理", tags = "报表管理")
public class PaymentReportApiController extends BladeController {

	private final IPaymentReportService paymentReportService;


	@GetMapping("/userReportList")
	@ApiOperationSupport(order = 1)
	@ApiOperation(value = "客户出入金统计报表", notes = "传入userReportVO")
	public R<IPage<UserReportPageVO>> userReportList(UserReportVO userReportVO, Query query) {
		IPage<UserReportPageVO> pages = paymentReportService.selectUserReportPage(Condition.getPage(query), userReportVO);
		return R.data(pages);
	}


	@GetMapping("/exportUserReportList")
	@ApiOperationSupport(order = 2)
	@ApiOperation(value = "导出客户出入金统计报表", produces = "application/octet-stream", notes = "传入userReportVO")
	public void exportCountry(UserReportVO userReportVO, HttpServletResponse response) {
		List<UserReportExportVO> userReportExportVOList = paymentReportService.selectUserReportExport(userReportVO);
		ExcelUtil.export(response, "客户出入金统计报表" + DateUtil.time(), "客户出入金统计报表", userReportExportVOList, UserReportExportVO.class);
	}

	@GetMapping("/userReportCount")
	@ApiOperationSupport(order = 3)
	@ApiOperation(value = "客户出入金合计", notes = "传入userReportVO")
	public R<UserReportCountVO> userReportCount(UserReportVO userReportVO) {
		UserReportCountVO userReportCountVO = paymentReportService.userReportCount(userReportVO);
		return R.data(userReportCountVO);
	}

	@GetMapping("/channelDepositReportList")
	@ApiOperationSupport(order = 4)
	@ApiOperation(value = "渠道入金结算报表", notes = "传入channelDepositReportVO")
	public R<IPage<ChannelDepositReportPageVO>> channelDepositReportList(@Valid ChannelDepositReportDTO channelDepositReportDTO, Query query) {
		IPage<ChannelDepositReportPageVO> pages = paymentReportService.selectChannelDepositReportPage(Condition.getPage(query), channelDepositReportDTO);
		return R.data(pages);
	}

	@GetMapping("/exportChannelDepositReportList")
	@ApiOperationSupport(order = 5)
	@ApiOperation(value = "导出渠道入金结算报表", produces = "application/octet-stream", notes = "传入channelDepositReportVO")
	public void exportChannelDepositReportList(@Valid ChannelDepositReportDTO channelDepositReportDTO, HttpServletResponse response) {
		List<ChannelDepositReportExportVO> channelDepositReportExportVOList = paymentReportService.exportChannelDepositReportList(channelDepositReportDTO);
		ExcelUtil.export(response, "渠道入金结算报表" + DateUtil.time(), "渠道入金结算报表", channelDepositReportExportVOList, ChannelDepositReportExportVO.class);
	}

	@GetMapping("/channelDepositReportCount")
	@ApiOperationSupport(order = 6)
	@ApiOperation(value = "渠道入金结算合计", notes = "传入channelDepositReportVO")
	public R<ChannelDepositReportPageVO> channelDepositReportCount(@Valid ChannelDepositReportDTO channelDepositReportDTO) {
		ChannelDepositReportPageVO channelDepositReportPageVO = paymentReportService.channelDepositReportCount(channelDepositReportDTO);
		return R.data(channelDepositReportPageVO);
	}

	@GetMapping("/channelWithdrawalReportList")
	@ApiOperationSupport(order = 7)
	@ApiOperation(value = "渠道出金结算报表", notes = "传入channelWithdrawalReportVO")
	public R<IPage<ChannelWithdrawalReportPageVO>> channelWithdrawalReportList(@Valid ChannelWithdrawalReportDTO channelWithdrawalReportDTO, Query query) {
		IPage<ChannelWithdrawalReportPageVO> pages = paymentReportService.selectChannelWithdrawalReportPage(Condition.getPage(query), channelWithdrawalReportDTO);
		return R.data(pages);
	}


	@GetMapping("/exportChannelWithdrawalReportList")
	@ApiOperationSupport(order = 8)
	@ApiOperation(value = "导出渠道出金结算报表", produces = "application/octet-stream", notes = "传入channelWithdrawalReportVO")
	public void exportChannelWithdrawalReportList(@Valid ChannelWithdrawalReportDTO channelWithdrawalReportDTO, HttpServletResponse response) {
		List<ChannelWithdrawalReportExportVO> channelWithdrawalReportExportVOList = paymentReportService.exportChannelWithdrawalReportList(channelWithdrawalReportDTO);
		ExcelUtil.export(response, "渠道出金结算报表" + DateUtil.time(), "渠道出金结算报表", channelWithdrawalReportExportVOList, ChannelWithdrawalReportExportVO.class);
	}

	@GetMapping("/channelWithdrawalReportCount")
	@ApiOperationSupport(order = 9)
	@ApiOperation(value = "渠道出金结算合计", notes = "传入channelWithdrawalReportVO")
	public R<ChannelWithdrawalReportPageVO> channelWithdrawalReportCount(@Valid ChannelWithdrawalReportDTO channelWithdrawalReportDTO) {
		ChannelWithdrawalReportPageVO channelWithdrawalReportPageVO = paymentReportService.channelWithdrawalReportCount(channelWithdrawalReportDTO);
		return R.data(channelWithdrawalReportPageVO);
	}


	@GetMapping("/platformReportList")
	@ApiOperationSupport(order = 10)
	@ApiOperation(value = "平台出入金核算报表", notes = "传入platformDwReportVO")
	public R<IPage<PlatformDwReportPageVO>> platformReportList(@Valid PlatformDwReportDTO platformDwReportDTO, Query query) {
		IPage<PlatformDwReportPageVO> pages = paymentReportService.selectPlatformDwReportPage(Condition.getPage(query), platformDwReportDTO);
		return R.data(pages);
	}


	@GetMapping("/exportPlatformReportList")
	@ApiOperationSupport(order = 11)
	@ApiOperation(value = "导出平台出入金核算报表导出", produces = "application/octet-stream", notes = "传入platformDwReportVO")
	public void exportPlatformReportList(@Valid PlatformDwReportDTO platformDwReportDTO, HttpServletResponse response) {
		List<PlatformDwReportExportVO> platformDwReportExportVOList = paymentReportService.exportPlatformReportList(platformDwReportDTO);
		ExcelUtil.export(response, "平台出入金核算报表" + DateUtil.time(), "平台出入金核算报表", platformDwReportExportVOList, PlatformDwReportExportVO.class);
	}

	@GetMapping("/platformReportCount")
	@ApiOperationSupport(order = 12)
	@ApiOperation(value = "平台出入金核算合计", notes = "传入platformDwReportVO")
	public R<PlatformDwReportPageVO> platformReportCount(@Valid PlatformDwReportVO platformDwReportVO) {
		PlatformDwReportPageVO platformDwReportPageVO = paymentReportService.platformReportCount(platformDwReportVO);
		return R.data(platformDwReportPageVO);
	}


	@GetMapping("/receiveResourceReportList")
	@ApiOperationSupport(order = 13)
	@ApiOperation(value = "收款资源汇总报表", notes = "")
	public R<IPage<ResourceReportPageVO>> receiveResourceReportCount(@Valid ResourceReportDTO resourceReportDTO, Query query) {
		IPage<ResourceReportPageVO> resourceReportPageVO = paymentReportService.receiveResourceReportList(Condition.getPage(query), resourceReportDTO);
		return R.data(resourceReportPageVO);
	}

	@GetMapping("/receiveResourceReportCount")
	@ApiOperationSupport(order = 14)
	@ApiOperation(value = "收款资源汇总报表合计", notes = "传入platformDwReportVO")
	public R<ResourceReportPageVO> receiveResourceReportCount(@Valid ResourceReportDTO resourceReportDTO) {
		ResourceReportPageVO resourceReportPageVO = paymentReportService.receiveResourceReportCount(resourceReportDTO);
		return R.data(resourceReportPageVO);
	}


	@GetMapping("/exportReceiveResourceReportList")
	@ApiOperationSupport(order = 15)
	@ApiOperation(value = "导出收款资源汇总报表", produces = "application/octet-stream", notes = "传入platformDwReportVO")
	public void exportReceiveResourceReportList(@Valid ResourceReportDTO resourceReportDTO, HttpServletResponse response) {
		List<ResourceReportExportVO> receiveResourceReportList = paymentReportService.exportReceiveResourceReportList(resourceReportDTO);
		ExcelUtil.export(response, "导出收款资源汇总报表" + DateUtil.time(), "导出收款资源汇总报表", receiveResourceReportList, ResourceReportExportVO.class);
	}


}
