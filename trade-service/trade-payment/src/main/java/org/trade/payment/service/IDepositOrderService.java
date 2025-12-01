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

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import org.trade.payment.dto.*;
import org.trade.payment.entity.DepositOrderEntity;
import org.trade.payment.vo.*;
import org.trade.payment.excel.DepositOrderExcel;
import com.baomidou.mybatisplus.core.metadata.IPage;

import java.math.BigDecimal;
import java.util.List;

/**
 * 入金订单表 服务类
 *
 * @author sam
 * @since 2024-12-11
 */
public interface IDepositOrderService extends IService<DepositOrderEntity> {
	/**
	 * 自定义分页
	 *
	 * @param page
	 * @param depositOrderClientQueryDTO
	 * @return
	 */
	IPage<DepositOrderClientPageVO> selectDepositOrderPage(IPage<DepositOrderClientPageVO> page, DepositOrderClientQueryDTO depositOrderClientQueryDTO);


	/**
	 * 导出数据
	 *
	 * @param queryWrapper
	 * @return
	 */
	List<DepositOrderExcel> exportDepositOrder(Wrapper<DepositOrderEntity> queryWrapper);

	DepositOrderResultVO createDepositOrder(DepositOrderAddDTO depositOrderVO);

	IPage<DepositOrderPageVO> depositOrderListPage(IPage<DepositOrderPageVO> page, DepositOrderQueryDTO depositOrderQueryDTO);

	void updateOrdertatus(String param);

	DepositOrderDetailVO getByOrderNo(String orderNo);

	void depositOrderHandler(CallbackRechargeLogDTO cllbackRechargeLogVO);

	Page<DepositOrderCPageVO> depositCrmOrderPageList(DepositOrderReqDTO depositOrderReqDTO);

	Page<DepositOrderDetailCPageVO> depositOrderDetailPageList(DepositOrderDetailReqDTO depositOrderDetailReqDTO);

	List<DwReportVO> getDwReportData(DwReportReqDTO dwReportReqDTO);

	IPage<DepositOrderReviewPageVO> depositOrderReviewListPage(IPage<DepositOrderReviewPageVO> page, DepositOrderReviewQueryDTO depositOrderReviewQueryDTO);

	Boolean approval(DepositOrderReviewDTO depositOrderReviewDTO);

	Boolean submitCertificate(DepositOrderCertificateAddDTO depositOrderAddDTO);

	Boolean cancelDepositOrdder(DepositOrderCancelDTO depositOrderCancelDTO);

	BigDecimal getTotalOrderAmount(ReceiveResouceDTO receiveResouceDTO);

	void updateResourceStatus(String param);

	OrderDetailVO getOrderDetail(OrderSearchDTO orderSearchDTO);

	void updateOtcOrdertatus(String param);

	DepositOrderEntity getOtcDepositOrderByParam(DepositOrderAddDTO depositOrderAddDTO);
}
