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
 * 充提提币订单回调日志表 Excel实体类
 *
 * @author sam
 * @since 2024-12-12
 */
@Data
@ColumnWidth(25)
@HeadRowHeight(20)
@ContentRowHeight(18)
public class CallbackLogExcel implements Serializable {

	private static final long serialVersionUID = 1L;

	/**
	 * 1为充值回调，2为提币回调,3为订单回调
	 */
	@ColumnWidth(20)
	@ExcelProperty("1为充值回调，2为提币回调,3为订单回调")
	private Byte callbackType;
	/**
	 * 渠道编号
	 */
	@ColumnWidth(20)
	@ExcelProperty("渠道编号")
	private String channelNo;
	/**
	 * 订单号标识
	 */
	@ColumnWidth(20)
	@ExcelProperty("订单号标识")
	private String orderNo;
	/**
	 * 币种标识
	 */
	@ColumnWidth(20)
	@ExcelProperty("币种标识")
	private String symbol;
	/**
	 * 充值地址
	 */
	@ColumnWidth(20)
	@ExcelProperty("充值地址")
	private String address;
	/**
	 * 充值金额
	 */
	@ColumnWidth(20)
	@ExcelProperty("充值金额")
	private BigDecimal amount;
	/**
	 * 交易哈希值
	 */
	@ColumnWidth(20)
	@ExcelProperty("交易哈希值")
	private String txid;
	/**
	 *
	 */
	@ColumnWidth(20)
	@ExcelProperty("")
	private String memo;
	/**
	 * 区块高度
	 */
	@ColumnWidth(20)
	@ExcelProperty("区块高度")
	private String blockHeight;
	/**
	 *
	 */
	@ColumnWidth(20)
	@ExcelProperty("")
	private Integer blockTime;
	/**
	 * 原始数据报文体
	 */
	@ColumnWidth(20)
	@ExcelProperty("原始数据报文体")
	private String dataBody;
	/**
	 * 是否删除
	 */
	@ColumnWidth(20)
	@ExcelProperty("是否删除")
	private Integer isDeleted;

}
