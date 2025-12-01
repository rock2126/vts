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
 * 出金订单管理表 Excel实体类
 *
 * @author sam
 * @since 2024-12-11
 */
@Data
@ColumnWidth(25)
@HeadRowHeight(20)
@ContentRowHeight(18)
public class WithdrawalOrderExcel implements Serializable {

	private static final long serialVersionUID = 1L;

	/**
	 * 订单编号
	 */
	@ColumnWidth(20)
	@ExcelProperty("订单编号")
	private String orderNo;
	/**
	 * 渠道订单编号
	 */
	@ColumnWidth(20)
	@ExcelProperty("渠道订单编号")
	private String channelOrderNo;
	/**
	 * 客户账户
	 */
	@ColumnWidth(20)
	@ExcelProperty("客户账户")
	private String account;
	/**
	 * 账户组ID
	 */
	@ColumnWidth(20)
	@ExcelProperty("账户组ID")
	private Long accountGroupId;
	/**
	 * 账号组编号
	 */
	@ColumnWidth(20)
	@ExcelProperty("账号组编号")
	private String accountGroupCode;
	/**
	 * 交易品种
	 */
	@ColumnWidth(20)
	@ExcelProperty("交易品种")
	private String symbol;
	/**
	 * 基准货币单位
	 */
	@ColumnWidth(20)
	@ExcelProperty("基准货币单位")
	private String baseCurrency;
	/**
	 * 支付渠道类型（Apay,Cpay)
	 */
	@ColumnWidth(20)
	@ExcelProperty("支付渠道类型")
	private String channelType;
	/**
	 * 平台手续费
	 */
	@ColumnWidth(20)
	@ExcelProperty("平台手续费")
	private BigDecimal handlingFee;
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
	 * 渠道收取金额
	 */
	@ColumnWidth(20)
	@ExcelProperty("渠道收取金额")
	private BigDecimal channelFee;
	/**
	 * 渠道汇率
	 */
	@ColumnWidth(20)
	@ExcelProperty("渠道汇率")
	private BigDecimal channelExchangeReate;
	/**
	 * 兑换汇率
	 */
	@ColumnWidth(20)
	@ExcelProperty("兑换汇率")
	private BigDecimal exchangeRate;
	/**
	 * 转账地址
	 */
	@ColumnWidth(20)
	@ExcelProperty("转账地址")
	private String address;
	/**
	 * 审批人
	 */
	@ColumnWidth(20)
	@ExcelProperty("审批人")
	private String approver;
	/**
	 * 审批时间
	 */
	@ColumnWidth(20)
	@ExcelProperty("审批时间")
	private Date approverTime;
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
