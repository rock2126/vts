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
 * 用户交易统计表 Excel实体类
 *
 * @author BladeX
 * @since 2025-04-09
 */
@Data
@ColumnWidth(25)
@HeadRowHeight(20)
@ContentRowHeight(18)
public class UserStatisticsExcel implements Serializable {

	private static final long serialVersionUID = 1L;

	/**
	 * 代理商用户ID
	 */
	@ColumnWidth(20)
	@ExcelProperty("代理商用户ID")
	private Long agentId;
	/**
	 * 交易手数
	 */
	@ColumnWidth(20)
	@ExcelProperty("交易手数")
	private Integer tradeVolume;
	/**
	 * 总入金
	 */
	@ColumnWidth(20)
	@ExcelProperty("总入金")
	private BigDecimal totalDeposit;
	/**
	 * 总出金
	 */
	@ColumnWidth(20)
	@ExcelProperty("总出金")
	private BigDecimal totalWithdrawal;
	/**
	 * 净入金
	 */
	@ColumnWidth(20)
	@ExcelProperty("净入金")
	private BigDecimal netDeposit;
	/**
	 * 0-正常；1-删除
	 */
	@ColumnWidth(20)
	@ExcelProperty("0-正常；1-删除")
	private Integer isDeleted;

}
