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
 * 跟单人 Excel实体类
 *
 * @author BladeX
 * @since 2024-07-15
 */
@Data
@ColumnWidth(25)
@HeadRowHeight(20)
@ContentRowHeight(18)
public class FollowerExcel implements Serializable {

	private static final long serialVersionUID = 1L;

	/**
	 * 客户端id
	 */
	@ColumnWidth(20)
	@ExcelProperty("客户端id")
	private Long clientId;
	/**
	 * 带单人Id
	 */
	@ColumnWidth(20)
	@ExcelProperty("带单人Id")
	private Long leadId;
	/**
	 * 跟单人账户Id
	 */
	@ColumnWidth(20)
	@ExcelProperty("跟单人账户Id")
	private Long accountId;
	/**
	 * 交易分组Id
	 */
	@ColumnWidth(20)
	@ExcelProperty("交易分组Id")
	private Long accountGroupId;
	/**
	 * 账户金额
	 */
	@ColumnWidth(20)
	@ExcelProperty("账户金额")
	private BigDecimal accountAmount;
	/**
	 * 开始跟单时间
	 */
	@ColumnWidth(20)
	@ExcelProperty("开始跟单时间")
	private Date startTime;
	/**
	 * 保证金额
	 */
	@ColumnWidth(20)
	@ExcelProperty("保证金额")
	private BigDecimal guaranteedAmount;
	/**
	 * 保证金比例
	 */
	@ColumnWidth(20)
	@ExcelProperty("保证金比例")
	private BigDecimal guaranteedAmountRatio;
	/**
	 * 跟单金额
	 */
	@ColumnWidth(20)
	@ExcelProperty("跟单金额")
	private BigDecimal followAmount;
	/**
	 * 止盈比例
	 */
	@ColumnWidth(20)
	@ExcelProperty("止盈比例")
	private BigDecimal profitRatio;
	/**
	 *  止损比例
	 */
	@ColumnWidth(20)
	@ExcelProperty(" 止损比例")
	private BigDecimal stopLossRatio;
	/**
	 * 类型：1 表示固定金额，2 表示固定比例
	 */
	@ColumnWidth(20)
	@ExcelProperty("类型：1 表示固定金额，2 表示固定比例")
	private Integer type;
	/**
	 * 结束跟单时间
	 */
	@ColumnWidth(20)
	@ExcelProperty("结束跟单时间")
	private Date endTime;

}
