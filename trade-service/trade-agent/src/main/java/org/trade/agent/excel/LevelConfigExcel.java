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
 * 代理商等级配置表 Excel实体类
 *
 * @author BladeX
 * @since 2025-04-09
 */
@Data
@ColumnWidth(25)
@HeadRowHeight(20)
@ContentRowHeight(18)
public class LevelConfigExcel implements Serializable {

	private static final long serialVersionUID = 1L;

	/**
	 * 等级名称
	 */
	@ColumnWidth(20)
	@ExcelProperty("等级名称")
	private String levelName;
	/**
	 * 交易手数最小值 (0-100)
	 */
	@ColumnWidth(20)
	@ExcelProperty("交易手数最小值 (0-100)")
	private Integer tradeVolumeMin;
	/**
	 * 交易手数最大值 (0-100)
	 */
	@ColumnWidth(20)
	@ExcelProperty("交易手数最大值 (0-100)")
	private Integer tradeVolumeMax;
	/**
	 * 交易人数最小值 (0-10)
	 */
	@ColumnWidth(20)
	@ExcelProperty("交易人数最小值 (0-10)")
	private Integer userCountMin;
	/**
	 * 交易人数最大值 (0-10)
	 */
	@ColumnWidth(20)
	@ExcelProperty("交易人数最大值 (0-10)")
	private Integer userCountMax;
	/**
	 * 净入金最小值 (0-100 USD)
	 */
	@ColumnWidth(20)
	@ExcelProperty("净入金最小值 (0-100 USD)")
	private BigDecimal netDepositMin;
	/**
	 * 净入金最大值 (0-100 USD)
	 */
	@ColumnWidth(20)
	@ExcelProperty("净入金最大值 (0-100 USD)")
	private BigDecimal netDepositMax;
	/**
	 * 净值最小值 (0-1000 USD)
	 */
	@ColumnWidth(20)
	@ExcelProperty("净值最小值 (0-1000 USD)")
	private BigDecimal netValueMin;
	/**
	 * 净值最大值 (0-1000 USD)
	 */
	@ColumnWidth(20)
	@ExcelProperty("净值最大值 (0-1000 USD)")
	private BigDecimal netValueMax;
	/**
	 * 等级评估周期（0-每月；1-每半年；2-每季度；3-累计）
	 */
	@ColumnWidth(20)
	@ExcelProperty("等级评估周期（0-每月；1-每半年；2-每季度；3-累计）")
	private Integer evaluationPeriod;
	/**
	 * 是否删除（0-正常；1-已删除）
	 */
	@ColumnWidth(20)
	@ExcelProperty("是否删除（0-正常；1-已删除）")
	private Integer isDeleted;

}
