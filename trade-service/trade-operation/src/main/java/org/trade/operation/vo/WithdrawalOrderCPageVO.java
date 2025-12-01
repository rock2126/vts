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
package org.trade.operation.vo;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.trade.payment.enums.WOrdrderSatusEnum;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 经理用户 实体类
 *
 * @author trade
 * @since 2024-05-19
 */
@Data
@ApiModel(value = "WithdrawalOrderCPageVO", description = "WithdrawalOrderCPageVO")
public class WithdrawalOrderCPageVO implements Serializable {

	private static final long serialVersionUID = 1L;

	@ApiModelProperty(value = "用户ID",hidden = true)
	@JsonSerialize(using = ToStringSerializer.class)
	private Long userId;

	@ApiModelProperty(value = "用户渠道")
	private Long channelId;

	@ApiModelProperty(value = "姓")
	private String lastName;

	@ApiModelProperty(value = "名字")
	private String firstName;

	@ApiModelProperty(value = "账号")
	private String account;


	@ApiModelProperty(value = "订单号")
	private String orderNo;

	@JsonSerialize(using = ToStringSerializer.class)
	@ApiModelProperty(value = "交易账号ID")
	private Long tradeAccountId;

	@ApiModelProperty(value = "提币订单时间")
	private Date createTime;

	@ApiModelProperty(value = "出金金额基准单位")
	private BigDecimal baseOrderAmount;

	@ApiModelProperty(value = "基准货币单位")
	private String baseCurrency;

	@ApiModelProperty(value = "出金手续费（基准单位）")
	private BigDecimal baseHandlingFee;

	@ApiModelProperty(value = "渠道汇率")
	private BigDecimal channelExchangeRate;

	@ApiModelProperty(value = "渠道收取手续费")
	private BigDecimal channelBaseFandlingFee;

	@ApiModelProperty(value = "到账金额")
	private BigDecimal baseReceiptAmount;


	@ApiModelProperty(value = "渠道订单号")
	private String channelOrderNo;

	@ApiModelProperty(value = "平台汇率")
	private BigDecimal exchangeRate;

	@ApiModelProperty(value = "（0待审核，1转账中 2拒绝 3已到账 4拒绝 5失败）")
	private WOrdrderSatusEnum status;


	@ApiModelProperty(value = "支付渠道")
	private String channelName;

	@ApiModelProperty(value = "钱包地址")
	private String address;

	@ApiModelProperty(value = "到账时间")
	private Date receiptTime;


	@ApiModelProperty(value = "出金方式")
	private String channelNo;




}
