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
 * 渠道入金结算报表 视图实体类
 *
 * @author sam
 * @since 2024-12-13
 */
@Data
@ColumnWidth(40)
@HeadRowHeight(20)
@ContentRowHeight(18)
public class ChannelDepositReportExportVO {
	private static final long serialVersionUID = 1L;


	@ExcelProperty(value = "payment channel")
	@ColumnWidth(20)
	private String channelName;
	/**
	 * 入金币种
	 */
	@ExcelProperty(value = "Deposit currency")
	@ColumnWidth(20)
	private String symbol;
	/**
	 *统计日期
	 */
	@ExcelProperty(value = "Statistics date")
	@ColumnWidth(20)
	private String statisticsDate;
	/**
	 * 入金订单数
	 */
	@ExcelProperty(value = "Number of deposit orders")
	@ColumnWidth(40)
	private Long orderQuantity;
	/**
	 * 入金成功数
	 */
	@ExcelProperty(value = "Number of successful deposit orders")
	@ColumnWidth(50)
	private Long successesQuantity;
	/**
	 * 兑换汇率
	 */
	@ExcelProperty(value = "exchange rate")
	@ColumnWidth(20)
	private BigDecimal customerTransferAmount;
	/**
	 * 平台入金手续费基准货币
	 */
	@ExcelProperty(value = "Platform deposit fee")
	@ColumnWidth(30)
	private BigDecimal platformDepositFee;
	/**
	 * 渠道汇率
	 */
	@ExcelProperty(value = "channel exchange rate")
	@ColumnWidth(35)
	private BigDecimal channelExchangeRate;
	/**
	 * 平台汇率
	 */
	@ExcelProperty(value = "Platform exchange rate")
	@ColumnWidth(35)
	private BigDecimal platformExchangeRate;
	/**
	 * 平台汇收益
	 */
	@ExcelProperty("Platform exchange income")
	@ColumnWidth(35)
	private BigDecimal platformExchangeIncome;
	/**
	 * 渠道结算金额
	 */
	@ExcelProperty("Channel settlement amount")
	@ColumnWidth(35)
	private BigDecimal channelSettlementAmount;
	/**
	 * 客户入金手续费基准货币
	 */
	@ExcelProperty("Customer deposit fee")
	@ColumnWidth(35)
	private BigDecimal baseHandlingFee;
	/**
	 * 渠道到账合计
	 */
	@ExcelProperty("Total channel arrivals")
	@ColumnWidth(35)
	private BigDecimal channelReceiptAmount;
	/**
	 * 客户入金金额基准货币
	 */
	@ExcelProperty("Customer deposit amount")
	@ColumnWidth(35)
	private BigDecimal baseOrderAmount;
	/**
	 * 客户入金手续费法币
	 */
	@ExcelProperty("Customer deposit fee")
	@ColumnWidth(35)
	private BigDecimal handlingFee;
	/**
	 * 客户转入金额法币
	 */
	@ExcelProperty( "Customer transfer amount")
	@ColumnWidth(35)
	private BigDecimal orderAmount;
	/**
	 * 平台入账合计
	 */
	@ExcelProperty( "Total platform accounts")
	@ColumnWidth(35)
	private BigDecimal platformAccountAmount;


	/**
	 * 客户转入金额基准货币
	 */
	@ColumnWidth(35)
	@ExcelProperty("Customer transfer amount")
	private BigDecimal baseActualOrderAmount;



	/**
	 * 平台入金手续费基准货币
	 */
	@ColumnWidth(35)
	@ExcelProperty( "Platform deposit fee")
	private BigDecimal platformBaseDepositFee;



}
