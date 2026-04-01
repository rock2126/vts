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
package org.trade.payment.vo;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.trade.payment.entity.WithdrawalOrderEntity;
import org.trade.payment.enums.WOrdrderSatusEnum;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 入金订单表 实体类
 *
 * @author sam
 * @since 2024-12-11
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Schema(description = "WithdrawalOrderPageVO对象")
public class WithdrawalOrderPageVO extends WithdrawalOrderEntity {


	@Schema(description = "ID")
	@JsonSerialize(using = ToStringSerializer.class)
	private Long id;

	@Schema(description = "userId",hidden = true)
	@JsonSerialize(using = ToStringSerializer.class)
	private Long userId;

	/**
	 * 订单编号
	 */
	@Schema(description = "订单编号")
	private String orderNo;
	/**
	 * 渠道订单编号
	 */
	@Schema(description = "渠道订单编号")
	private String channelOrderNo;

	@Schema(description = "交易账户ID")
	@JsonSerialize(using = ToStringSerializer.class)
	private Long tradeAccountId;
	/**
	 * 客户账户
	 */
	@Schema(description = "客户账户")
	private String account;


	@Schema(description = "订单状态")
	private WOrdrderSatusEnum status;
	/**
	 * 基准货币单位
	 */
	@Schema(description = "基准货币单位")
	private String baseCurrency;


	@Schema(description = "交易品种")
	private String symbol;



	@Schema(description = "出金渠道字工典值")
	private String channelType;

	@Schema(description = "出金渠道名称")
	private String channelName;
	/**
	 * 平台手续费
	 */
	@Schema(description = "手续费")
	private BigDecimal handlingFee;
	/**
	 * 订单金额
	 */
	@Schema(description = "订单金额")
	private BigDecimal orderAmount;
	/**
	 * 支付（到账）金额
	 */
	@Schema(description = "支付（到账）金额")
	private BigDecimal receiptAmount;
	/**
	 * 渠道收取金额
	 */
	@Schema(description = "渠道收取金额")
	private BigDecimal channelFee;

	@Schema(description = "渠道汇率")
	private BigDecimal channelExchangeReate;

	/**
	 * 兑换汇率
	 */
	@Schema(description = "兑换汇率")
	private BigDecimal exchangeRate;
	/**
	 * 转账地址
	 */
	@Schema(description = "收款账户")
	private String address;
	/**
	 * 审批人
	 */
	@Schema(description = "审批人")
	private String approver;


	/**
	 * 创建时间
	 */
	@Schema(description = "创建时间")
	private Date createTime;


	/**
	 * 更新时间
	 */
	@Schema(description = "更新时间")
	private Date updateTime;


	@Schema(description = "到账时间")
	private  Date receiptTime;


}
