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
 * 代理商设置表 Excel实体类
 *
 * @author BladeX
 * @since 2025-04-09
 */
@Data
@ColumnWidth(25)
@HeadRowHeight(20)
@ContentRowHeight(18)
public class SettingsExcel implements Serializable {

	private static final long serialVersionUID = 1L;

	/**
	 * 代理商等级模式 (0: 单等级, 1: 多等级)
	 */
	@ColumnWidth(20)
	@ExcelProperty("代理商等级模式 (0: 单等级, 1: 多等级)")
	private Integer levelMode;
	/**
	 * 多层级模式 (0: 否, 1: 是)
	 */
	@ColumnWidth(20)
	@ExcelProperty("多层级模式 (0: 否, 1: 是)")
	private Integer multiLevelMode;
	/**
	 * 结算到账账户 (0: MT账户, 1: 平台钱包)
	 */
	@ColumnWidth(20)
	@ExcelProperty("结算到账账户 (0: MT账户, 1: 平台钱包)")
	private Integer settlementAccount;
	/**
	 * 提现频率 (0: 一天一次, 1: 一周一次, 2: 每月一次)
	 */
	@ColumnWidth(20)
	@ExcelProperty("提现频率 (0: 一天一次, 1: 一周一次, 2: 每月一次)")
	private Integer withdrawFrequency;
	/**
	 * 提现审核模式 (0: 自动审核, 1: 手动审核)
	 */
	@ColumnWidth(20)
	@ExcelProperty("提现审核模式 (0: 自动审核, 1: 手动审核)")
	private Integer withdrawAuditMode;
	/**
	 * 自动审核最大金额
	 */
	@ColumnWidth(20)
	@ExcelProperty("自动审核最大金额")
	private BigDecimal maxAutoAuditAmount;
	/**
	 * 最低提现金额
	 */
	@ColumnWidth(20)
	@ExcelProperty("最低提现金额")
	private BigDecimal minWithdrawAmount;

}
