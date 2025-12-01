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
@ColumnWidth(35)
@HeadRowHeight(20)
@ContentRowHeight(18)
public class PlatformDwReportExportVO {
	private static final long serialVersionUID = 1L;

	/**
	 * 统计日期
	 */
	@ExcelProperty("Statistics date")
	@ColumnWidth(20)
	private String statisticsDate;


	/**
	 * 统计币种
	 */
	@ExcelProperty( "Statistics currency")
	@ColumnWidth(30)
	private String symbol;

	/**
	 * 订单总数
	 */
	@ExcelProperty("Total number of orders")
	@ColumnWidth(30)
	private Long orderQuantity;


	/**
	 * 入金成功数
	 */
	@ExcelProperty("Number of successful deposits")
	@ColumnWidth(40)
	private Long depositSuccessesQuantity;


	/**
	 * 出金成功数
	 */
	@ExcelProperty("Number of successful withdrawals")
	@ColumnWidth(40)
	private Long withdrawalSuccessesQuantity;


	/**
	 * 客户入金金额
	 */
	@ExcelProperty("Customer deposit amount")
	@ColumnWidth(35)
	private BigDecimal customerDepositAmount;


	/**
	 * 客户入金手续费
	 */
	@ExcelProperty("Customer deposit fee")
	@ColumnWidth(35)
	private BigDecimal customerDepositFee;


	/**
	 * 平台入金手续费
	 */
	@ExcelProperty("Platform deposit fee")
	@ColumnWidth(35)
	private BigDecimal platformDepositFee;


	/**
	 * 客户出金金额
	 */
	@ExcelProperty("Customer withdrawal amount")
	@ColumnWidth(35)
	private BigDecimal customerWithdrawAmount;



	/**
	 * 客户出金手续费
	 */
	@ExcelProperty("Customer withdrawal fee")
	@ColumnWidth(35)
	private BigDecimal customerWithdrawFee;


	/**
	 * 客户到账金额
	 */
	@ExcelProperty("Amount received by customers")
	@ColumnWidth(35)
	private BigDecimal customrReceiptAmount;
	/**
	 * 平台出金手续费
	 */
	@ExcelProperty("Platform withdrawal fees")
	@ColumnWidth(35)
	private BigDecimal platformWithdrawFee;



	/**
	 * 平台手续费合计
	 */
	@ExcelProperty("Total platform handling fees")
	@ColumnWidth(35)
	private BigDecimal platformTotalFee;


	/**
	 * 结余
	 */
	@ExcelProperty( "balance")
	@ColumnWidth(35)
	private BigDecimal platformBalance;


}
