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

import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import com.alibaba.excel.annotation.write.style.ContentRowHeight;
import com.alibaba.excel.annotation.write.style.HeadRowHeight;
import java.io.Serializable;
import java.time.LocalDate;


/**
 * 交易账户收益率 Excel实体类
 *
 * @author BladeX
 * @since 2024-07-22
 */
@Data
@ColumnWidth(25)
@HeadRowHeight(20)
@ContentRowHeight(18)
public class TradeAccountEarningExcel implements Serializable {

	private static final long serialVersionUID = 1L;

	/**
	 * 交易账户Id
	 */
	@ColumnWidth(20)
	@ExcelProperty("交易账户Id")
	private Long accountId;
	/**
	 * 日期
	 */
	@ColumnWidth(20)
	@ExcelProperty("日期")
	private LocalDate date;
	/**
	 * 收益率
	 */
	@ColumnWidth(20)
	@ExcelProperty("收益率")
	private BigDecimal earningRate;

}
