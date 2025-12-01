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
 * 入金订单表 Excel实体类
 *
 * @author sam
 * @since 2024-12-11
 */
@Data
@ColumnWidth(25)
@HeadRowHeight(20)
@ContentRowHeight(18)
public class DepositOrderExcel implements Serializable {

	private static final long serialVersionUID = 1L;

	/**
	 * 订单编号
	 */
	@ColumnWidth(20)
	@ExcelProperty("订单编号")
	private String orderNo;
	/**
	 * 渠头订单编号
	 */
	@ColumnWidth(20)
	@ExcelProperty("渠头订单编号")
	private String channelOrderNo;
	/**
	 * 客户账户
	 */
	@ColumnWidth(20)
	@ExcelProperty("客户账户")
	private String account;
	/**
	 * 交易账户ID
	 */
	@ColumnWidth(20)
	@ExcelProperty("交易账户ID")
	private Long tradeAccountId;
	/**
	 * 账户组ID
	 */
	@ColumnWidth(20)
	@ExcelProperty("账户组ID")
	private Long accountGroupId;
	/**
	 * 支付渠道类型（Apay,Cpay)
	 */
	@ColumnWidth(20)
	@ExcelProperty("支付渠道类型")
	private String channelType;
	/**
	 * 订单金额
	 */
	@ColumnWidth(20)
	@ExcelProperty("订单金额")
	private BigDecimal orderAmount;
	/**
	 * 支付（到账）金额
	 */
	@ColumnWidth(20)
	@ExcelProperty("支付（到账）金额")
	private BigDecimal receiptAmount;
	/**
	 * 汇率
	 */
	@ColumnWidth(20)
	@ExcelProperty("汇率")
	private BigDecimal exchangeRate;
	/**
	 *
	 */
	@ColumnWidth(20)
	@ExcelProperty("")
	private BigDecimal channelAccountAmount;
	/**
	 *
	 */
	@ColumnWidth(20)
	@ExcelProperty("")
	private BigDecimal channelSettlementExchaneRate;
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
