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
import io.swagger.v3.oas.annotations.media.Schema;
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
@Schema(description = "WithdrawalOrderCPageVO", description = "WithdrawalOrderCPageVO")
public class WithdrawalOrderCPageVO implements Serializable {

	private static final long serialVersionUID = 1L;

	@Schema(description = "用户ID",hidden = true)
	@JsonSerialize(using = ToStringSerializer.class)
	private Long userId;

	@Schema(description = "用户渠道")
	private Long channelId;

	@Schema(description = "姓")
	private String lastName;

	@Schema(description = "名字")
	private String firstName;

	@Schema(description = "账号")
	private String account;


	@Schema(description = "订单号")
	private String orderNo;

	@JsonSerialize(using = ToStringSerializer.class)
	@Schema(description = "交易账号ID")
	private Long tradeAccountId;

	@Schema(description = "提币订单时间")
	private Date createTime;

	@Schema(description = "出金金额基准单位")
	private BigDecimal baseOrderAmount;

	@Schema(description = "基准货币单位")
	private String baseCurrency;

	@Schema(description = "出金手续费（基准单位）")
	private BigDecimal baseHandlingFee;

	@Schema(description = "渠道汇率")
	private BigDecimal channelExchangeRate;

	@Schema(description = "渠道收取手续费")
	private BigDecimal channelBaseFandlingFee;

	@Schema(description = "到账金额")
	private BigDecimal baseReceiptAmount;


	@Schema(description = "渠道订单号")
	private String channelOrderNo;

	@Schema(description = "平台汇率")
	private BigDecimal exchangeRate;

	@Schema(description = "（0待审核，1转账中 2拒绝 3已到账 4拒绝 5失败）")
	private WOrdrderSatusEnum status;


	@Schema(description = "支付渠道")
	private String channelName;

	@Schema(description = "钱包地址")
	private String address;

	@Schema(description = "到账时间")
	private Date receiptTime;


	@Schema(description = "出金方式")
	private String channelNo;




}
