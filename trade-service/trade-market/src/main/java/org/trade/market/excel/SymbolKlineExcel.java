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
package org.trade.market.excel;


import lombok.Data;

import java.math.BigDecimal;
import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import com.alibaba.excel.annotation.write.style.ContentRowHeight;
import com.alibaba.excel.annotation.write.style.HeadRowHeight;
import java.io.Serializable;


/**
 * 产品K线数据 Excel实体类
 *
 * @author wynn
 * @since 2025-05-15
 */
@Data
@ColumnWidth(25)
@HeadRowHeight(20)
@ContentRowHeight(18)
public class SymbolKlineExcel implements Serializable {

	private static final long serialVersionUID = 1L;

	/**
	 * 交易品种
	 */
	@ColumnWidth(20)
	@ExcelProperty("交易品种")
	private String symbol;
	/**
	 * K线时间
	 */
	@ColumnWidth(20)
	@ExcelProperty("K线时间")
	private Long klineTime;
	/**
	 * K线类型
	 */
	@ColumnWidth(20)
	@ExcelProperty("K线类型")
	private String klineType;
	/**
	 * 本阶段开盘价
	 */
	@ColumnWidth(20)
	@ExcelProperty("本阶段开盘价")
	private BigDecimal open;
	/**
	 * 本阶段最高价
	 */
	@ColumnWidth(20)
	@ExcelProperty("本阶段最高价")
	private BigDecimal high;
	/**
	 * 本阶段最低价
	 */
	@ColumnWidth(20)
	@ExcelProperty("本阶段最低价")
	private BigDecimal low;
	/**
	 * 本阶段收盘价
	 */
	@ColumnWidth(20)
	@ExcelProperty("本阶段收盘价")
	private BigDecimal close;

}
