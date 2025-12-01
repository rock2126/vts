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
package org.trade.payment.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

/**
 * 渠道出金结算报表 视图实体类
 *
 * @author sam
 * @since 2024-12-13
 */
@Data
public class PlatformDwReportPageVO{
	private static final long serialVersionUID = 1L;
	/**
	 * 入金币种
	 */
	@ApiModelProperty(value = "Statistics currency")
	private String symbol;
	/**
	 * 统计日期
	 */
	@ApiModelProperty(value = "Statistics date")
	private String statisticsDate;

	@ApiModelProperty(value = "Total number of orders")
	private Long orderQuantity;

	@ApiModelProperty(value = "Number of successful deposits")
	private Long depositSuccessesQuantity;


	@ApiModelProperty(value = "Number of successful withdrawals")
	private Long withdrawalSuccessesQuantity;


	@ApiModelProperty(value = "客户入金金额")
	private BigDecimal customerDepositAmount;


	/**
	 * 客户入金手续费
	 */
	@ApiModelProperty(value = "客户入金手续费")
	private BigDecimal customerDepositFee;




	@ApiModelProperty(value = "Customer withdrawal amount")
	private BigDecimal customerWithdrawAmount;


	/**
	 * 客户出金手续费
	 */
	@ApiModelProperty(value = "Customer withdrawal fees")
	private BigDecimal customerWithdrawFee;


	/**
	 * 客户到账金额
	 */
	@ApiModelProperty(value = "客户到账金额")
	private BigDecimal customrReceiptAmount;

	/**
	 * 平台出金手续费
	 */
	@ApiModelProperty(value = "平台出金手续费")
	private BigDecimal platformWithdrawFee;



	@ApiModelProperty(value = "平台入金手续费")
	private BigDecimal platformDepositFee;


	@ApiModelProperty(value = "平台手续费合计")
	private BigDecimal platformTotalFee;


	@ApiModelProperty(value = "平台结余")
	private BigDecimal platformBalance;


}
