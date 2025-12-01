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
package org.springblade.plugin.license.excel;


import lombok.Data;

import java.util.Date;
import java.math.BigDecimal;
import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import com.alibaba.excel.annotation.write.style.ContentRowHeight;
import com.alibaba.excel.annotation.write.style.HeadRowHeight;
import java.io.Serializable;


/**
 * 平台交易额记录 Excel实体类
 *
 * @author BladeX
 * @since 2025-02-28
 */
@Data
@ColumnWidth(25)
@HeadRowHeight(20)
@ContentRowHeight(18)
public class PlatformTradeAmountExcel implements Serializable {

	private static final long serialVersionUID = 1L;

	/**
	 * 开始时间
	 */
	@ColumnWidth(20)
	@ExcelProperty("开始时间")
	private Date startTime;
	/**
	 * 结束时间
	 */
	@ColumnWidth(20)
	@ExcelProperty("结束时间")
	private Date endTime;
	/**
	 * 交易次数
	 */
	@ColumnWidth(20)
	@ExcelProperty("交易次数")
	private Integer tradeCount;
	/**
	 * 交易额
	 */
	@ColumnWidth(20)
	@ExcelProperty("交易额")
	private BigDecimal tradeAmount;
	/**
	 * Hash签名
	 */
	@ColumnWidth(20)
	@ExcelProperty("Hash签名")
	private String sign;
	/**
	 * licenseID
	 */
	@ColumnWidth(20)
	@ExcelProperty("licenseID")
	private String licenseId;

}
