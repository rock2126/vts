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
 * 代理商返佣记录表 Excel实体类
 *
 * @author BladeX
 * @since 2025-04-09
 */
@Data
@ColumnWidth(25)
@HeadRowHeight(20)
@ContentRowHeight(18)
public class CommissionRecordsExcel implements Serializable {

	private static final long serialVersionUID = 1L;

	/**
	 * 
	 */
	@ColumnWidth(20)
	@ExcelProperty("")
	private Long agentId;
	/**
	 * 客户姓名
	 */
	@ColumnWidth(20)
	@ExcelProperty("客户姓名")
	private String userName;
	/**
	 * 客户UID
	 */
	@ColumnWidth(20)
	@ExcelProperty("客户UID")
	private String userUid;
	/**
	 * 订单号
	 */
	@ColumnWidth(20)
	@ExcelProperty("订单号")
	private String orderNo;
	/**
	 * 交易账户
	 */
	@ColumnWidth(20)
	@ExcelProperty("交易账户")
	private Long tradeAccountId;
	/**
	 * 交易品种
	 */
	@ColumnWidth(20)
	@ExcelProperty("交易品种")
	private String symbol;
	/**
	 * 交易方向（0-买入；1-卖出）
	 */
	@ColumnWidth(20)
	@ExcelProperty("交易方向（0-买入；1-卖出）")
	private Integer tradeDirection;
	/**
	 * 交易手数
	 */
	@ColumnWidth(20)
	@ExcelProperty("交易手数")
	private Integer tradeVolume;
	/**
	 * 交易手续费
	 */
	@ColumnWidth(20)
	@ExcelProperty("交易手续费")
	private BigDecimal handlingFee;
	/**
	 * 已实现盈亏
	 */
	@ColumnWidth(20)
	@ExcelProperty("已实现盈亏")
	private BigDecimal realizedProfitLoss;
	/**
	 * 获得返佣客户
	 */
	@ColumnWidth(20)
	@ExcelProperty("获得返佣客户")
	private String rebateCustomer;
	/**
	 * 返佣佣金
	 */
	@ColumnWidth(20)
	@ExcelProperty("返佣佣金")
	private BigDecimal rebateCommission;
	/**
	 * 奖励方式（0-固定金额；1-点差百分比；2-盈亏百分比；3-净入金百分比）
	 */
	@ColumnWidth(20)
	@ExcelProperty("奖励方式（0-固定金额；1-点差百分比；2-盈亏百分比；3-净入金百分比）")
	private Integer rewardType;
	/**
	 * 开仓时间
	 */
	@ColumnWidth(20)
	@ExcelProperty("开仓时间")
	private Date openTime;
	/**
	 * 平仓时间
	 */
	@ColumnWidth(20)
	@ExcelProperty("平仓时间")
	private Date closeTime;
	/**
	 * 结算时间
	 */
	@ColumnWidth(20)
	@ExcelProperty("结算时间")
	private Date settlementTime;
	/**
	 * 结算状态（0-未结算；1-已结算）
	 */
	@ColumnWidth(20)
	@ExcelProperty("结算状态（0-未结算；1-已结算）")
	private Integer settlementStatus;

}
