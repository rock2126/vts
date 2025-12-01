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
 * 提现记录表 Excel实体类
 *
 * @author BladeX
 * @since 2025-04-09
 */
@Data
@ColumnWidth(25)
@HeadRowHeight(20)
@ContentRowHeight(18)
public class WithdrawalRecordExcel implements Serializable {

	private static final long serialVersionUID = 1L;

	/**
	 * 用户UID
	 */
	@ColumnWidth(20)
	@ExcelProperty("用户UID")
	private String userUid;
	/**
	 * 代理编号
	 */
	@ColumnWidth(20)
	@ExcelProperty("代理编号")
	private Long agentId;
	/**
	 * 姓名
	 */
	@ColumnWidth(20)
	@ExcelProperty("姓名")
	private String userName;
	/**
	 * 转入交易账户
	 */
	@ColumnWidth(20)
	@ExcelProperty("转入交易账户")
	private String tradeAccountId;
	/**
	 * 金额
	 */
	@ColumnWidth(20)
	@ExcelProperty("金额")
	private BigDecimal amount;
	/**
	 * 时间
	 */
	@ColumnWidth(20)
	@ExcelProperty("时间")
	private Date withdrawalTime;
	/**
	 * 剩余钱包余额
	 */
	@ColumnWidth(20)
	@ExcelProperty("剩余钱包余额")
	private BigDecimal remainingBalance;
	/**
	 * 审核方式（1人工审核，2自动审核）
	 */
	@ColumnWidth(20)
	@ExcelProperty("审核方式（1人工审核，2自动审核）")
	private Integer reviewMethod;
	/**
	 * 备注
	 */
	@ColumnWidth(20)
	@ExcelProperty("备注")
	private String remark;

}
