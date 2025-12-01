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
import java.util.Date;

/**
 * 渠道出金结算报表 视图实体类
 *
 * @author sam
 * @since 2024-12-13
 */
@Data
@ColumnWidth(25)
@HeadRowHeight(20)
@ContentRowHeight(18)
public class ResourceReportExportVO {

	private static final long serialVersionUID = 1L;
	@ExcelProperty("渠道类型")
	@ColumnWidth(20)
	private String channelNo;

	@ExcelProperty("客户账号")
	@ColumnWidth(20)
	private String account;

	@ExcelProperty("交易账号ID")
	@ColumnWidth(20)
	private Long tradeAccountId;


	@ExcelProperty("资源账号")
	@ColumnWidth(20)
	private String resouceAccount;


	@ExcelProperty("订单金额")
	@ColumnWidth(20)
	private BigDecimal baseOrderAmount;

	@ExcelProperty("支付金额")
	@ColumnWidth(20)
	private BigDecimal receiptAmount;

	@ExcelProperty("汇率")
	@ColumnWidth(20)
	private BigDecimal exchangeRate;

	@ExcelProperty("订单编号")
	@ColumnWidth(20)
	private String orderNo;

	@ExcelProperty("法币")
	@ColumnWidth(20)
	private String symbol;

	@ExcelProperty("到账时间")
	@ColumnWidth(20)
	private Date receiptTime;

	@ExcelProperty("创建时间")
	@ColumnWidth(20)
	private Date createTime;


}
