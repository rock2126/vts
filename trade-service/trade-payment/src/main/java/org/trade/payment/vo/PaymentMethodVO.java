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
import org.trade.payment.enums.ChanelPaymentTypeEnum;

import java.math.BigDecimal;

/**
 * 渠道管理配置表 视图实体类
 *
 * @author sam
 * @since 2024-12-10
 */
@Data
@Schema(description = "出入金方式列表VO", description = "出入金方式列表VO")
public class   PaymentMethodVO {
	private static final long serialVersionUID = 1L;

	@Schema(description = "id",hidden = true)
	@JsonSerialize(using = ToStringSerializer.class)
	private Long id;

	@Schema(description = "渠道ID")
	@JsonSerialize(using = ToStringSerializer.class)
	private Long channelId;

	@Schema(description = "币种")
	private String symbol;

	@Schema(description = "渠道展示名称")
	private String channelRevealName;

	@Schema(description = "支付通道编号")
	private String channelNo;

	@Schema(description = "支付通道编号value")
	private String channelNoValue;


	@Schema(description = "出入金须知")
	private String notice;

	@Schema(description = "出入金说明")
	private String explanation;

	@Schema(description = "基准货币")
	private String baseCurrency;

	@Schema(description = "汇率ID")
	@JsonSerialize(using = ToStringSerializer.class)
	private Long exchangeRateId;

	@Schema(description = "平台汇率")
	private  BigDecimal exchangeRate;

	/**
	 * 客户单笔最低手续费
	 */
	@Schema(description = "客户单笔最低手续费")
	private BigDecimal userSingleLeastFee;
	/**
	 *
	 */
	@Schema(description = "客户单笔固定手续费")
	private BigDecimal userSingleFixedFee;
	/**
	 * 客户交易百分比手续费
	 */
	@Schema(description = "客户交易百分比手续费")
	private BigDecimal userTradePercentageFee;

	@Schema(description = "渠道图标")
	private String channelIcon;

	@Schema(description = "汇差百分比")
	private BigDecimal userExchangeDifferencePercentage;

	@Schema(description = "支付类型,OTC，CHAIN(链)")
	private ChanelPaymentTypeEnum paymentType;

	@Schema(description = "单笔入金限制最小金额")
	private BigDecimal singleAmountMin;

	@Schema(description = "单笔入金限制最大金额")
	private BigDecimal singleAmountMax;


}
