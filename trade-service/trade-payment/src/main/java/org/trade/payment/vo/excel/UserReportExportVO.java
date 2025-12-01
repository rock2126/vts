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
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;


@Data
@ColumnWidth(35)
@HeadRowHeight(20)
@ContentRowHeight(18)
public class UserReportExportVO {
	private static final long serialVersionUID = 1L;

	/**
	 * 交易账户号
	 */
	@ColumnWidth(30)
	@ExcelProperty("Trading account number")
	private String account;

	/**
	 * 交易账户ID
	 */
	@ColumnWidth(35)
	@ExcelProperty("Trading account ID")
	private String tradeAccountId;


	/**
	 * 货币类型
	 */
	@ColumnWidth(30)
	@ExcelProperty( "currency type")
	private String baseCurrency;

	/**
	 * 订单数量
	 */
	@ColumnWidth(30)
	@ExcelProperty("Order quantity")
	private Long orderQuantity;

//	@ColumnWidth(20)
//	@ExcelProperty( "入金订单数量")
//	private Long depositOrderQuantity;
//
//	@ColumnWidth(20)
//	@ExcelProperty( "出金订单数量")
//	private Long withdrawOrderQuantity;

	/**
	 * 入金成功数量
	 */
	@ColumnWidth(45)
	@ExcelProperty("Number of successful deposits")
	private Long depositSuccessQuantity;


	/**
	 * 出金成功数量
	 */
	@ColumnWidth(45)
	@ExcelProperty("Number of successful withdrawals")
	private Long withdrawSuccessQuantity;


	/**
	 * 入金金额
	 */
	@ColumnWidth(30)
	@ExcelProperty("Deposit amount")
	private BigDecimal customerDepositAmount;

	/**
	 * 入金手续费
	 */
	@ColumnWidth(30)
	@ExcelProperty("Deposit fee")
	private BigDecimal depositHandlingFee;

	/**
	 * 出金金额
	 */
	@ColumnWidth(30)
	@ExcelProperty("Withdrawal amount")
	private BigDecimal customerWithdrawAmount;

	/**
	 * 出金手续费
	 */
	@ColumnWidth(30)
	@ExcelProperty( "Withdrawal fees")
	private BigDecimal withdrawHandlingFee;

	/**
	 * 到账金额
	 */
	@ColumnWidth(30)
	@ExcelProperty("Amount received")
	private BigDecimal withdrawalReceiptAmount;

	/**
	 * 手续费合计
	 */
	@ColumnWidth(30)
	@ExcelProperty("Total handling fees")
	private BigDecimal totalHandlingFee;

	/**
	 * 出入金合计
	 */
	@ColumnWidth(45)
	@ExcelProperty("Total deposits and withdrawals")
	private BigDecimal totalDwAmount;


}
