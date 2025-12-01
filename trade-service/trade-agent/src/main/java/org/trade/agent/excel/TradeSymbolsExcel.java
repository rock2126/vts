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

import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import com.alibaba.excel.annotation.write.style.ContentRowHeight;
import com.alibaba.excel.annotation.write.style.HeadRowHeight;
import java.io.Serializable;


/**
 * 交易品种 Excel实体类
 *
 * @author BladeX
 * @since 2025-04-09
 */
@Data
@ColumnWidth(25)
@HeadRowHeight(20)
@ContentRowHeight(18)
public class TradeSymbolsExcel implements Serializable {

	private static final long serialVersionUID = 1L;

	/**
	 * 品种名称
	 */
	@ColumnWidth(20)
	@ExcelProperty("品种名称")
	private String symbol;
	/**
	 * 别名
	 */
	@ColumnWidth(20)
	@ExcelProperty("别名")
	private String alias;
	/**
	 * 品种组ID
	 */
	@ColumnWidth(20)
	@ExcelProperty("品种组ID")
	private Long symbolGroupId;
	/**
	 * 品种小数位
	 */
	@ColumnWidth(20)
	@ExcelProperty("品种小数位")
	private Integer symbolDecimal;
	/**
	 * 分类
	 */
	@ColumnWidth(20)
	@ExcelProperty("分类")
	private String classify;
	/**
	 * 图标
	 */
	@ColumnWidth(20)
	@ExcelProperty("图标")
	private String imgUrl;
	/**
	 * 备注
	 */
	@ColumnWidth(20)
	@ExcelProperty("备注")
	private String remark;
	/**
	 * 是否删除
	 */
	@ColumnWidth(20)
	@ExcelProperty("是否删除")
	private Integer isDeleted;

}
