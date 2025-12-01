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
import org.trade.payment.entity.DepositOrderEntity;
import org.trade.payment.enums.DOrdrderSatusEnum;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 入金订单表 实体类
 *
 * @author sam
 * @since 2024-12-11
 */
@Data
@ApiModel(value = "DepositOrder对象", description = "入金订单表")
public class DepositOrderDetailVO extends DepositOrderEntity {

	/**
	 * 订单编号
	 */
	@ApiModelProperty(value = "订单编号")
	private String orderNo;

	@ApiModelProperty(value = "币种")
	private String symbol;
	/**
	 * 渠头订单编号
	 */
	@ApiModelProperty(value = "渠道回调订单编号")
	private String channelOrderNo;
	/**
	 * 客户账户
	 */
	@ApiModelProperty(value = "客户账户")
	private String account;

	@ApiModelProperty(value = "用户ID")
	@JsonSerialize(using = ToStringSerializer.class)
	private Long userId;

	@ApiModelProperty(value = "手续费")
	private BigDecimal handlingFee;

	@ApiModelProperty(value = "基准货币手续费")
	private BigDecimal baseHandlingFee;
	/**
	 * 交易账户ID
	 */
	@ApiModelProperty(value = "交易账户ID")
	@JsonSerialize(using = ToStringSerializer.class)
	private Long tradeAccountId;
	/**
	 * 账户组ID
	 */
	@ApiModelProperty(value = "账户组组CODE")
	private String groupCode;

	@ApiModelProperty(value = "账户组名称")
	private String groupName;


	@ApiModelProperty(value = "支付渠道类型")
	private String channelType;

	@ApiModelProperty(value = "支付渠道名称")
	private String channelName;
	/**
	 * 订单金额
	 */
	@ApiModelProperty(value = "订单金额")
	private BigDecimal orderAmount;

	@ApiModelProperty(value = "基准货币订单金额")
	private BigDecimal baseOrderAmount;

	@ApiModelProperty(value = "渠道ID")
	private Long channelId;

	@ApiModelProperty(value = "支付（到账）金额")
	private BigDecimal receiptAmount;

	@ApiModelProperty(value = "到账时间")
	private Date receiptTime;
	/**
	 * 汇率
	 */
	@ApiModelProperty(value = "汇率")
	private BigDecimal exchangeRate;

	@ApiModelProperty(value = "汇差收取百分比")
	private BigDecimal exchangeDifferencePercentage;
	/**
	 *
	 */
	@ApiModelProperty(value = "渠道入账金额")
	private BigDecimal channelAccountAmount;
	/**
	 *
	 */
	@ApiModelProperty(value = "渠道结算汇率")
	private BigDecimal channelExchangeRate;

	@ApiModelProperty(value = "渠道结算货币基准")
	private String channelSettlementCurrency;

	@ApiModelProperty(value = "充值地址")
	private String address;


	@ApiModelProperty(value = "订单状态")
	private DOrdrderSatusEnum status;


	@ApiModelProperty("创建时间")
	private Date createTime;

	@ApiModelProperty("更新时间")
	private Date updateTime;
	/**
	 * 备注
	 */
	@ApiModelProperty(value = "备注")
	private String remark;


}
