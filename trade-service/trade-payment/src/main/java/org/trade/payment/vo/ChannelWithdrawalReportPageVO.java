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
public class ChannelWithdrawalReportPageVO{
	private static final long serialVersionUID = 1L;

	@ApiModelProperty(value = "渠道名称")
	private String channelName;
	/**
	 * 入金币种
	 */
	@ApiModelProperty(value = "渠道币种")
	private String symbol;
	/**
	 * 账户组ID
	 */
	@ApiModelProperty(value = "统计日期")
	private String statisticsDate;
	/**
	 * 出金金订单数
	 */
	@ApiModelProperty(value = "出金订单数")
	private Long orderQuantity;
	/**
	 * 出金成功数
	 */
	@ApiModelProperty(value = "出金成功数")
	private Long successesQuantity;


	@ApiModelProperty(value = "通道名称")
	private String channelRevealName;
	/**
	 * 渠道出金金额
	 */
	@ApiModelProperty(value = "渠道出金金额")
	private BigDecimal channelWithdrawAmount;
	/**
	 * 渠道出金手续费
	 */
	@ApiModelProperty(value = "渠道出金手续费")
	private BigDecimal channelWithdrawFee;
	/**
	 * 渠道出金汇率
	 */
	@ApiModelProperty(value = "渠道出金汇率")
	private BigDecimal channelWithdrawExchangeRate;
	/**
	 * 渠道出金合计
	 */
	@ApiModelProperty(value = "渠道出金合计")
	private BigDecimal channelWithdrawTotalAmount;
	/**
	 * 客户出金金额
	 */
	@ApiModelProperty(value = "客户出金金额")
	private BigDecimal baseOrderAmount;
	/**
	 * 客户出金手续费
	 */
	@ApiModelProperty(value = "客户出金手续费")
	private BigDecimal baseHandlingFee;

	/**
	 * 客户到账金额
	 */
	@ApiModelProperty(value = "客户到账金额")
	private BigDecimal customerReceiptAmount;
	/**
	 * 平台出金手续费
	 */
	@ApiModelProperty(value = "平台出金手续费")
	private BigDecimal platformWithdrawFee;
	/**
	 * 平台汇率
	 */
	@ApiModelProperty(value = "平台汇率")
	private BigDecimal platformExchangeRate;
	/**
	 * 平台实际出金
	 */
	@ApiModelProperty(value = "平台实际出金")
	private BigDecimal platformActualAmount;
}
