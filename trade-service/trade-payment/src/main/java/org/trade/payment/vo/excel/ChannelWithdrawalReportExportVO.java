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
package org.trade.payment.vo.excel;

import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import com.alibaba.excel.annotation.write.style.ContentRowHeight;
import com.alibaba.excel.annotation.write.style.HeadRowHeight;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 渠道出金结算报表 视图实体类
 *
 * @author sam
 * @since 2024-12-13
 */
@Data
@ColumnWidth(40)
@HeadRowHeight(20)
@ContentRowHeight(18)
public class ChannelWithdrawalReportExportVO {
	private static final long serialVersionUID = 1L;

	@ExcelProperty("payment channel")
	@ColumnWidth(20)
	private String channelName;
	/**
	 * 入金币种
	 */
	@ExcelProperty(value = "Deposit currency")
	@ColumnWidth(30)
	private String symbol;
	/**
	 * 账户组ID
	 */
	@ExcelProperty("Statistics date")
	@ColumnWidth(30)
	private String statisticsDate;
	/**
	 * 出金金订单数
	 */
	@ExcelProperty("Number of gold withdrawal orders")
	@ColumnWidth(40)
	private Long orderQuantity;
	/**
	 * 出金成功数
	 */
	@ExcelProperty("Number of successful withdrawals")
	@ColumnWidth(50)
	private Long successesQuantity;
	/**
	 * 渠道出金金额
	 */
	@ExcelProperty("Channel withdrawal amount")
	@ColumnWidth(40)
	private BigDecimal channelWithdrawAmount;
	/**
	 * 渠道出金手续费
	 */
	@ExcelProperty( "Channel withdrawal fees")
	@ColumnWidth(40)
	private BigDecimal channelWithdrawFee;
	/**
	 * 渠道出金汇率
	 */
	@ExcelProperty("Channel withdrawal exchange rate")
	@ColumnWidth(40)
	private BigDecimal channelWithdrawExchangeRate;
	/**
	 * 渠道出金合计
	 */
	@ExcelProperty( "Total channel withdrawals")
	@ColumnWidth(40)
	private BigDecimal channelWithdrawTotalAmount;
	/**
	 * 客户出金金额
	 */
	@ExcelProperty("Customer withdrawal amount")
	@ColumnWidth(40)
	private BigDecimal baseOrderAmount;
	/**
	 * 客户出金手续费
	 */
	@ExcelProperty("Customer withdrawal fees")
	@ColumnWidth(40)
	private BigDecimal baseHandlingFee;

	/**
	 * 客户到账金额
	 */
	@ExcelProperty("Amount received by customers")
	@ColumnWidth(40)
	private BigDecimal customrReceiptAmount;
	/**
	 * 平台出金手续费
	 */
	@ExcelProperty("Platform withdrawal fees")
	@ColumnWidth(40)
	private BigDecimal platformWithdrawFee;
	/**
	 * 平台汇率
	 */
	@ExcelProperty("Platform exchange rate")
	@ColumnWidth(40)
	private BigDecimal platformExchangeRate;
	/**
	 * 平台实际出金
	 */
	@ExcelProperty( "Actual withdrawals from the platform")
	@ColumnWidth(50)
	private BigDecimal platformActualAmount;
}
