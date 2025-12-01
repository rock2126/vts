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
 * 渠道入金结算报表 Excel实体类
 *
 * @author sam
 * @since 2024-12-13
 */
@Data
@ColumnWidth(25)
@HeadRowHeight(20)
@ContentRowHeight(18)
public class ChannelDepositReportExcel implements Serializable {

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
	 * 入金订单数
	 */
	@ColumnWidth(20)
	@ExcelProperty("入金订单数")
	private Long orderQuantity;
	/**
	 * 入金成功数
	 */
	@ColumnWidth(20)
	@ExcelProperty("入金成功数")
	private Long successesQuantity;
	/**
	 * 兑换汇率
	 */
	@ColumnWidth(20)
	@ExcelProperty("兑换汇率")
	private BigDecimal customerTransferAmount;
	/**
	 * 平台入金手续费
	 */
	@ColumnWidth(20)
	@ExcelProperty("平台入金手续费")
	private BigDecimal platformDepositFee;
	/**
	 * 渠道汇率
	 */
	@ColumnWidth(20)
	@ExcelProperty("渠道汇率")
	private BigDecimal channelExchangeRate;
	/**
	 * 平台汇率
	 */
	@ColumnWidth(20)
	@ExcelProperty("平台汇率")
	private BigDecimal platformExchangeRate;
	/**
	 * 平台汇收益
	 */
	@ColumnWidth(20)
	@ExcelProperty("平台汇收益")
	private BigDecimal platformExchangeIncome;
	/**
	 * 渠道结算金额
	 */
	@ColumnWidth(20)
	@ExcelProperty("渠道结算金额")
	private BigDecimal channelSettlementAmount;
	/**
	 * 客户入金手续费
	 */
	@ColumnWidth(20)
	@ExcelProperty("客户入金手续费")
	private BigDecimal customerDepositFee;
	/**
	 * 渠道到账合计
	 */
	@ColumnWidth(20)
	@ExcelProperty("渠道到账合计")
	private BigDecimal channelReceiptAmount;
	/**
	 * 客户入金金额
	 */
	@ColumnWidth(20)
	@ExcelProperty("客户入金金额")
	private BigDecimal customrDepositAmount;
	/**
	 * 客户入金手续费
	 */
	@ColumnWidth(20)
	@ExcelProperty("客户入金手续费")
	private BigDecimal customrDepositFee;
	/**
	 * 客户转入金额
	 */
	@ColumnWidth(20)
	@ExcelProperty("客户转入金额")
	private BigDecimal customrTransferAmount;
	/**
	 * 平台入账合计
	 */
	@ColumnWidth(20)
	@ExcelProperty("平台入账合计")
	private BigDecimal platformAccountAmount;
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
