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
package org.trade.payment.excel;


import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import com.alibaba.excel.annotation.write.style.ContentRowHeight;
import com.alibaba.excel.annotation.write.style.HeadRowHeight;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;


/**
 * 渠道管理配置表 Excel实体类
 *
 * @author sam
 * @since 2024-12-10
 */
@Data
@ColumnWidth(25)
@HeadRowHeight(20)
@ContentRowHeight(18)
public class ChannelConfigExcel implements Serializable {

	private static final long serialVersionUID = 1L;

	/**
	 * 渠道配置类型（字典表获取数据)Apay Cpay
	 */
	@ColumnWidth(20)
	@ExcelProperty("渠道配置类型（字典表获取数据)Apay Cpay")
	private String channelConfigType;
	/**
	 * 支付通道编号
	 */
	@ColumnWidth(20)
	@ExcelProperty("支付通道编号")
	private String channelNo;
	/**
	 * 渠道名称
	 */
	@ColumnWidth(20)
	@ExcelProperty("支付渠道名称")
	private String channelName;
	/**
	 * 渠道交易类型（1表示充提币模式，2表示订单模式）
	 */
	@ColumnWidth(20)
	@ExcelProperty("渠道交易类型（1表示充提币模式，2表示订单模式）")
	private Byte channelTradeType;
	/**
	 * 出入金币种
	 */
	@ColumnWidth(20)
	@ExcelProperty("出入金币种")
	private String symbol;
	/**
	 * 基准货币
	 */
	@ColumnWidth(20)
	@ExcelProperty("基准货币")
	private String baseCurrency;
	/**
	 * 渠道排序
	 */
	@ColumnWidth(20)
	@ExcelProperty("渠道排序")
	private Short channelSort;
	/**
	 * 渠道单笔固定手续费
	 */
	@ColumnWidth(20)
	@ExcelProperty("渠道单笔固定手续费")
	private BigDecimal channelSingleFixedFee;
	/**
	 * 渠道交易百分比手续费
	 */
	@ColumnWidth(20)
	@ExcelProperty("渠道交易百分比手续费")
	private BigDecimal channelTradePercentageFee;
	/**
	 * 客户单笔最低手续费
	 */
	@ColumnWidth(20)
	@ExcelProperty("客户单笔最低手续费")
	private BigDecimal userSingleLeastFee;
	/**
	 *
	 */
	@ColumnWidth(20)
	@ExcelProperty("")
	private BigDecimal userChannelSingleFixedFee;
	/**
	 * 客户交易百分比手续费
	 */
	@ColumnWidth(20)
	@ExcelProperty("客户交易百分比手续费")
	private BigDecimal userChannelTradePercentageFee;
	/**
	 * 交易单笔最低手续费
	 */
	@ColumnWidth(20)
	@ExcelProperty("交易单笔最低手续费")
	private BigDecimal channelSingleLeastFee;

	/**
	 * 单笔入金限制起始金额
	 */
	@ColumnWidth(20)
	@ExcelProperty("单笔入金限制起始金额 ")
	private BigDecimal singleAmountMin;
	/**
	 * 单笔入金限制最大金额
	 */
	@ColumnWidth(20)
	@ExcelProperty("单笔入金限制最大金额 ")
	private BigDecimal singleAmountMax;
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
