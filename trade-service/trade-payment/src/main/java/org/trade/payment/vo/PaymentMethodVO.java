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
import org.trade.payment.enums.ChanelPaymentTypeEnum;

import java.math.BigDecimal;

/**
 * 渠道管理配置表 视图实体类
 *
 * @author sam
 * @since 2024-12-10
 */
@Data
@ApiModel(value = "出入金方式列表VO", description = "出入金方式列表VO")
public class   PaymentMethodVO {
	private static final long serialVersionUID = 1L;

	@ApiModelProperty(value = "id",hidden = true)
	@JsonSerialize(using = ToStringSerializer.class)
	private Long id;

	@ApiModelProperty(value = "渠道ID")
	@JsonSerialize(using = ToStringSerializer.class)
	private Long channelId;

	@ApiModelProperty(value = "币种")
	private String symbol;

	@ApiModelProperty(value = "渠道展示名称")
	private String channelRevealName;

	@ApiModelProperty(value = "支付通道编号")
	private String channelNo;

	@ApiModelProperty(value = "支付通道编号value")
	private String channelNoValue;


	@ApiModelProperty(value = "出入金须知")
	private String notice;

	@ApiModelProperty(value = "出入金说明")
	private String explanation;

	@ApiModelProperty(value = "基准货币")
	private String baseCurrency;

	@ApiModelProperty(value = "汇率ID")
	@JsonSerialize(using = ToStringSerializer.class)
	private Long exchangeRateId;

	@ApiModelProperty(value = "平台汇率")
	private  BigDecimal exchangeRate;

	/**
	 * 客户单笔最低手续费
	 */
	@ApiModelProperty(value = "客户单笔最低手续费")
	private BigDecimal userSingleLeastFee;
	/**
	 *
	 */
	@ApiModelProperty(value = "客户单笔固定手续费")
	private BigDecimal userSingleFixedFee;
	/**
	 * 客户交易百分比手续费
	 */
	@ApiModelProperty(value = "客户交易百分比手续费")
	private BigDecimal userTradePercentageFee;

	@ApiModelProperty(value = "渠道图标")
	private String channelIcon;

	@ApiModelProperty(value = "汇差百分比")
	private BigDecimal userExchangeDifferencePercentage;

	@ApiModelProperty(value = "支付类型,OTC，CHAIN(链)")
	private ChanelPaymentTypeEnum paymentType;

	@ApiModelProperty(value = "单笔入金限制最小金额")
	private BigDecimal singleAmountMin;

	@ApiModelProperty(value = "单笔入金限制最大金额")
	private BigDecimal singleAmountMax;


}
