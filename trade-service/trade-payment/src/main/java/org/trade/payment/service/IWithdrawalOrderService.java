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
import org.apache.ibatis.annotations.Param;
import org.trade.payment.dto.*;
import org.trade.payment.entity.WithdrawalOrderEntity;
import org.trade.payment.vo.*;
import org.trade.payment.excel.WithdrawalOrderExcel;
import com.baomidou.mybatisplus.core.metadata.IPage;

import java.util.List;

/**
 * 出金订单管理表 服务类
 *
 * @author sam
 * @since 2024-12-11
 */
public interface IWithdrawalOrderService extends IService<WithdrawalOrderEntity> {

	/**
	 * 导出数据
	 *
	 * @param queryWrapper
	 * @return
	 */
	List<WithdrawalOrderExcel> exportWithdrawalOrder(Wrapper<WithdrawalOrderEntity> queryWrapper);

	WithdrawalOrderResultVO createWithdrawalOrder(WithdrawalOrderAddDTO withdrawalOrderAddDTO);

	Boolean approval(WithdrawalOrderApprovalVO withdrawalOrderApprovalVO);

	IPage<WithdrawalOrderPageVO> withdrawalOrderPageList(IPage<WithdrawalOrderPageVO> page, WithdrawalSearchDTO withdrawalSearchDTO);


	IPage<WithdrawalOrderClientPageVO> withdrawalOrderClientPageList(IPage<WithdrawalOrderClientPageVO> page, WithdrawalClientSearchVO withdrawalSearchVO);


	IPage<WithdrawalOrderApprovalPageVO> withdrawalOrderApprovalPageList(IPage<WithdrawalOrderApprovalPageVO> page, WithdrawalOrderApprovalSearchDTO withdrawalOrderApprovalSearchDTO);

	void withdrawalOrderHandler(CallbackWithdrawalLogDTO callbackWithdrawalLogDTO);

	Page<WithdrawalOrderCPageVO> withdrawalCrmOrderPageList(WithdrawalOrderReqDTO withdrawalOrderReqDTO);

	Page<WithdrawalOrderDetailCPageVO> withdrawalOrderDetailPageList(WithdrawalOrderDetailReqDTO withdrawalOrderDetailReqDTO);

	List<DwReportVO> getDwReportData(DwReportReqDTO dwReportReqDTO);

	WOrderDetailVO getOrderDetail(Long id);
}
