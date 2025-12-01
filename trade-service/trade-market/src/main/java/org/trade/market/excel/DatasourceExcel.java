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

import java.util.Date;
import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import com.alibaba.excel.annotation.write.style.ContentRowHeight;
import com.alibaba.excel.annotation.write.style.HeadRowHeight;
import java.io.Serializable;


/**
 * 行情源配置 Excel实体类
 *
 * @author BladeX
 * @since 2025-03-31
 */
@Data
@ColumnWidth(25)
@HeadRowHeight(20)
@ContentRowHeight(18)
public class DatasourceExcel implements Serializable {

	private static final long serialVersionUID = 1L;

	/**
	 * 数据源名称
	 */
	@ColumnWidth(20)
	@ExcelProperty("数据源名称")
	private String name;
	/**
	 * 数据源代码
	 */
	@ColumnWidth(20)
	@ExcelProperty("数据源代码")
	private String code;
	/**
	 * 连接状态
	 */
	@ColumnWidth(20)
	@ExcelProperty("连接状态")
	private String connectStatus;
	/**
	 * 应用品种
	 */
	@ColumnWidth(20)
	@ExcelProperty("应用品种")
	private String symbols;
	/**
	 * 上次连接时间
	 */
	@ColumnWidth(20)
	@ExcelProperty("上次连接时间")
	private Date lastConnectTime;
	/**
	 * 优先级排序
	 */
	@ColumnWidth(20)
	@ExcelProperty("优先级排序")
	private Integer sort;
	/**
	 * 配置信息
	 */
	@ColumnWidth(20)
	@ExcelProperty("配置信息")
	private String confInfo;
	/**
	 * 备注
	 */
	@ColumnWidth(20)
	@ExcelProperty("备注")
	private String remark;

}
