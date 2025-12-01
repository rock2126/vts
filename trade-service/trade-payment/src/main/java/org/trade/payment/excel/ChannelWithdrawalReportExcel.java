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
package org.trade.payment.excel;


import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;
import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import com.alibaba.excel.annotation.write.style.ContentRowHeight;
import com.alibaba.excel.annotation.write.style.HeadRowHeight;
import java.io.Serializable;


/**
 * 渠道出金结算报表 Excel实体类
 *
 * @author sam
 * @since 2024-12-13
 */
@Data
@ColumnWidth(25)
@HeadRowHeight(20)
@ContentRowHeight(18)
public class ChannelWithdrawalReportExcel implements Serializable {

	private static final long serialVersionUID = 1L;

	/**
	 * 支付渠道类型（Apay,Cpay)
	 */
	@ColumnWidth(20)
	@ExcelProperty("支付渠道类型")
	private String channelType;
	/**
	 * 入金币种
	 */
	@ColumnWidth(20)
	@ExcelProperty("入金币种")
	private String symbol;
	/**
	 * 账户组ID
	 */
	@ColumnWidth(20)
	@ExcelProperty("账户组ID")
	private String statisticsDate;
	/**
	 * 出金金订单数
	 */
	@ColumnWidth(20)
	@ExcelProperty("出金金订单数")
	private Long orderQuantity;
	/**
	 * 出金成功数
	 */
	@ColumnWidth(20)
	@ExcelProperty("出金成功数")
	private Long successesQuantity;
	/**
	 * 渠道出金金额
	 */
	@ColumnWidth(20)
	@ExcelProperty("渠道出金金额")
	private BigDecimal channelWithdrawAmount;
	/**
	 * 渠道出金手续费
	 */
	@ColumnWidth(20)
	@ExcelProperty("渠道出金手续费")
	private BigDecimal channelWithdrawFee;
	/**
	 * 渠道出金汇率
	 */
	@ColumnWidth(20)
	@ExcelProperty("渠道出金汇率")
	private BigDecimal channelWithdrawExchangeRate;
	/**
	 * 渠道出金合计
	 */
	@ColumnWidth(20)
	@ExcelProperty("渠道出金合计")
	private BigDecimal channelWithdrawTotalAcmount;
	/**
	 * 客户出金金额
	 */
	@ColumnWidth(20)
	@ExcelProperty("客户出金金额")
	private BigDecimal customerWithdrawAmount;
	/**
	 * 客户出金手续费
	 */
	@ColumnWidth(20)
	@ExcelProperty("客户出金手续费")
	private BigDecimal customerWithdrawFee;
	/**
	 * 客户到账金额
	 */
	@ColumnWidth(20)
	@ExcelProperty("客户到账金额")
	private BigDecimal customrReceiptAmount;
	/**
	 * 平台出金手续费
	 */
	@ColumnWidth(20)
	@ExcelProperty("平台出金手续费")
	private BigDecimal platformWithdrawFee;
	/**
	 * 平台汇率
	 */
	@ColumnWidth(20)
	@ExcelProperty("平台汇率")
	private BigDecimal platformExchangeRate;
	/**
	 * 平台实际出金
	 */
	@ColumnWidth(20)
	@ExcelProperty("平台实际出金")
	private BigDecimal platformActualAmount;
	/**
	 * 备注
	 */
	@ColumnWidth(20)
	@ExcelProperty("备注")
	private String remark;
	/**
	 * 是否删除
	 */
	@ColumnWidth(20)
	@ExcelProperty("是否删除")
	private Integer isDeleted;

}
