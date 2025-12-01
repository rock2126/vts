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
 * 代理商多层级配置表 Excel实体类
 *
 * @author BladeX
 * @since 2025-04-09
 */
@Data
@ColumnWidth(25)
@HeadRowHeight(20)
@ContentRowHeight(18)
public class MultiLevelConfigExcel implements Serializable {

	private static final long serialVersionUID = 1L;

	/**
	 * 代理商ID
	 */
	@ColumnWidth(20)
	@ExcelProperty("代理商ID")
	private Long agentId;
	/**
	 * 账户组
	 */
	@ColumnWidth(20)
	@ExcelProperty("账户组")
	private String accountGroup;
	/**
	 * 交易品种
	 */
	@ColumnWidth(20)
	@ExcelProperty("交易品种")
	private String symbol;
	/**
	 * 类型（0-固定金额；1-净入金百分比；2-手续费百分比；3-盈亏百分比）
	 */
	@ColumnWidth(20)
	@ExcelProperty("类型（0-固定金额；1-净入金百分比；2-手续费百分比；3-盈亏百分比）")
	private Integer rebateType;
	/**
	 * 统计周期（0-天；1-周；2-月；3-季度）
	 */
	@ColumnWidth(20)
	@ExcelProperty("统计周期（0-天；1-周；2-月；3-季度）")
	private Integer statisticPeriod;
	/**
	 * 值
	 */
	@ColumnWidth(20)
	@ExcelProperty("值")
	private BigDecimal rebateValue;
	/**
	 * 0-正常；1-删除
	 */
	@ColumnWidth(20)
	@ExcelProperty("0-正常；1-删除")
	private Byte isDeleted;
	/**
	 * 备注
	 */
	@ColumnWidth(20)
	@ExcelProperty("备注")
	private String remark;

}
