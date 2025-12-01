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
package org.trade.follow.excel;


import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;
import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import com.alibaba.excel.annotation.write.style.ContentRowHeight;
import com.alibaba.excel.annotation.write.style.HeadRowHeight;
import java.io.Serializable;


/**
 * 跟单人订单 Excel实体类
 *
 * @author BladeX
 * @since 2024-07-15
 */
@Data
@ColumnWidth(25)
@HeadRowHeight(20)
@ContentRowHeight(18)
public class FollowerOrdersExcel implements Serializable {

	private static final long serialVersionUID = 1L;

	/**
	 * 带单人订单Id
	 */
	@ColumnWidth(20)
	@ExcelProperty("带单人订单Id")
	private Long leadOrderId;
	/**
	 * 跟单人Id
	 */
	@ColumnWidth(20)
	@ExcelProperty("跟单人Id")
	private Long followerId;
	/**
	 * 带单人Id
	 */
	@ColumnWidth(20)
	@ExcelProperty("带单人Id")
	private Long leadId;
	/**
	 * 交易订单Id
	 */
	@ColumnWidth(20)
	@ExcelProperty("交易订单Id")
	private Long tradeOrdersId;
	/**
	 * 成交记录Id
	 */
	@ColumnWidth(20)
	@ExcelProperty("成交记录Id")
	private Long tradeRecordsId;
	/**
	 * 订单方向
	 */
	@ColumnWidth(20)
	@ExcelProperty("订单方向")
	private String buySell;
	/**
	 * 成交量
	 */
	@ColumnWidth(20)
	@ExcelProperty("成交量")
	private BigDecimal tradingVolume;
	/**
	 * 持仓单id
	 */
	@ColumnWidth(20)
	@ExcelProperty("持仓单id")
	private Long bagOrderId;
	/**
	 * 分润金额
	 */
	@ColumnWidth(20)
	@ExcelProperty("分润金额")
	private String profitSharingAmount;
	/**
	 * 分润时间
	 */
	@ColumnWidth(20)
	@ExcelProperty("分润时间")
	private Date profitSharingTime;
	/**
	 * 盈亏
	 */
	@ColumnWidth(20)
	@ExcelProperty("盈亏")
	private BigDecimal profit;

}
