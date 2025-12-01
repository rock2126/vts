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
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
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
@ApiModel(value = "WithdrawalOrderPageVO对象", description = "入金订单表")
public class WithdrawalOrderPageVO extends WithdrawalOrderEntity {


	@ApiModelProperty(value = "ID")
	@JsonSerialize(using = ToStringSerializer.class)
	private Long id;

	@ApiModelProperty(value = "userId",hidden = true)
	@JsonSerialize(using = ToStringSerializer.class)
	private Long userId;

	/**
	 * 订单编号
	 */
	@ApiModelProperty(value = "订单编号")
	private String orderNo;
	/**
	 * 渠道订单编号
	 */
	@ApiModelProperty(value = "渠道订单编号")
	private String channelOrderNo;

	@ApiModelProperty(value = "交易账户ID")
	@JsonSerialize(using = ToStringSerializer.class)
	private Long tradeAccountId;
	/**
	 * 客户账户
	 */
	@ApiModelProperty(value = "客户账户")
	private String account;


	@ApiModelProperty(value = "订单状态")
	private WOrdrderSatusEnum status;
	/**
	 * 基准货币单位
	 */
	@ApiModelProperty(value = "基准货币单位")
	private String baseCurrency;


	@ApiModelProperty(value = "交易品种")
	private String symbol;



	@ApiModelProperty(value = "出金渠道字工典值")
	private String channelType;

	@ApiModelProperty(value = "出金渠道名称")
	private String channelName;
	/**
	 * 平台手续费
	 */
	@ApiModelProperty(value = "手续费")
	private BigDecimal handlingFee;
	/**
	 * 订单金额
	 */
	@ApiModelProperty(value = "订单金额")
	private BigDecimal orderAmount;
	/**
	 * 支付（到账）金额
	 */
	@ApiModelProperty(value = "支付（到账）金额")
	private BigDecimal receiptAmount;
	/**
	 * 渠道收取金额
	 */
	@ApiModelProperty(value = "渠道收取金额")
	private BigDecimal channelFee;

	@ApiModelProperty(value = "渠道汇率")
	private BigDecimal channelExchangeReate;

	/**
	 * 兑换汇率
	 */
	@ApiModelProperty(value = "兑换汇率")
	private BigDecimal exchangeRate;
	/**
	 * 转账地址
	 */
	@ApiModelProperty(value = "收款账户")
	private String address;
	/**
	 * 审批人
	 */
	@ApiModelProperty(value = "审批人")
	private String approver;


	/**
	 * 创建时间
	 */
	@ApiModelProperty(value = "创建时间")
	private Date createTime;


	/**
	 * 更新时间
	 */
	@ApiModelProperty(value = "更新时间")
	private Date updateTime;


	@ApiModelProperty(value = "到账时间")
	private  Date receiptTime;


}
