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
@EqualsAndHashCode(callSuper = false)
@Schema(description = "DepositOrder对象")
public class DepositOrderDetailVO extends DepositOrderEntity {

	/**
	 * 订单编号
	 */
	@Schema(description = "订单编号")
	private String orderNo;

	@Schema(description = "币种")
	private String symbol;
	/**
	 * 渠头订单编号
	 */
	@Schema(description = "渠道回调订单编号")
	private String channelOrderNo;
	/**
	 * 客户账户
	 */
	@Schema(description = "客户账户")
	private String account;

	@Schema(description = "用户ID")
	@JsonSerialize(using = ToStringSerializer.class)
	private Long userId;

	@Schema(description = "手续费")
	private BigDecimal handlingFee;

	@Schema(description = "基准货币手续费")
	private BigDecimal baseHandlingFee;
	/**
	 * 交易账户ID
	 */
	@Schema(description = "交易账户ID")
	@JsonSerialize(using = ToStringSerializer.class)
	private Long tradeAccountId;
	/**
	 * 账户组ID
	 */
	@Schema(description = "账户组组CODE")
	private String groupCode;

	@Schema(description = "账户组名称")
	private String groupName;


	@Schema(description = "支付渠道类型")
	private String channelType;

	@Schema(description = "支付渠道名称")
	private String channelName;
	/**
	 * 订单金额
	 */
	@Schema(description = "订单金额")
	private BigDecimal orderAmount;

	@Schema(description = "基准货币订单金额")
	private BigDecimal baseOrderAmount;

	@Schema(description = "渠道ID")
	private Long channelId;

	@Schema(description = "支付（到账）金额")
	private BigDecimal receiptAmount;

	@Schema(description = "到账时间")
	private Date receiptTime;
	/**
	 * 汇率
	 */
	@Schema(description = "汇率")
	private BigDecimal exchangeRate;

	@Schema(description = "汇差收取百分比")
	private BigDecimal exchangeDifferencePercentage;
	/**
	 *
	 */
	@Schema(description = "渠道入账金额")
	private BigDecimal channelAccountAmount;
	/**
	 *
	 */
	@Schema(description = "渠道结算汇率")
	private BigDecimal channelExchangeRate;

	@Schema(description = "渠道结算货币基准")
	private String channelSettlementCurrency;

	@Schema(description = "充值地址")
	private String address;


	@Schema(description = "订单状态")
	private DOrdrderSatusEnum status;


	@Schema(description = "创建时间")
	private Date createTime;

	@Schema(description = "更新时间")
	private Date updateTime;
	/**
	 * 备注
	 */
	@Schema(description = "备注")
	private String remark;


}
