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
package org.trade.agent.excel;


import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;
import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import com.alibaba.excel.annotation.write.style.ContentRowHeight;
import com.alibaba.excel.annotation.write.style.HeadRowHeight;
import java.io.Serializable;


/**
 * 资金出入金记录表 Excel实体类
 *
 * @author BladeX
 * @since 2025-04-09
 */
@Data
@ColumnWidth(25)
@HeadRowHeight(20)
@ContentRowHeight(18)
public class FundRecordsExcel implements Serializable {

	private static final long serialVersionUID = 1L;

	/**
	 * 代理商ID
	 */
	@ColumnWidth(20)
	@ExcelProperty("代理商ID")
	private Long agentId;
	/**
	 * 交易类型（0-入金，1-出金）
	 */
	@ColumnWidth(20)
	@ExcelProperty("交易类型（0-入金，1-出金）")
	private Integer transactionType;
	/**
	 * 交易账户ID
	 */
	@ColumnWidth(20)
	@ExcelProperty("交易账户ID")
	private Long tradeAccountId;
	/**
	 * 交易金额
	 */
	@ColumnWidth(20)
	@ExcelProperty("交易金额")
	private BigDecimal amount;
	/**
	 * 到账时间
	 */
	@ColumnWidth(20)
	@ExcelProperty("到账时间")
	private Date receiptTime;
	/**
	 * 备注
	 */
	@ColumnWidth(20)
	@ExcelProperty("备注")
	private String remark;

}
