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

import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import com.alibaba.excel.annotation.write.style.ContentRowHeight;
import com.alibaba.excel.annotation.write.style.HeadRowHeight;
import java.io.Serializable;


/**
 * 行情源订阅别名 Excel实体类
 *
 * @author BladeX
 * @since 2025-04-01
 */
@Data
@ColumnWidth(25)
@HeadRowHeight(20)
@ContentRowHeight(18)
public class DatasourceSubAliasExcel implements Serializable {

	private static final long serialVersionUID = 1L;

	/**
	 * 数据源ID
	 */
	@ColumnWidth(20)
	@ExcelProperty("数据源ID")
	private Long datasourceId;
	/**
	 * 订阅symbol
	 */
	@ColumnWidth(20)
	@ExcelProperty("订阅symbol")
	private String subscribe;
	/**
	 * 别名
	 */
	@ColumnWidth(20)
	@ExcelProperty("别名")
	private String alias;

}
