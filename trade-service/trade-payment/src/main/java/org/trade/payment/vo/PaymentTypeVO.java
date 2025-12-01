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
import lombok.EqualsAndHashCode;
import org.trade.payment.entity.ChannelConfigEntity;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 渠道管理配置表 视图实体类
 *
 * @author sam
 * @since 2024-12-10
 */
@Data
@ApiModel(value = "支付方式", description = "支付方式")
public class PaymentTypeVO implements Serializable {
	private static final long serialVersionUID = 1L;

	@ApiModelProperty(value = "出入金币种")
	private String symbol;

	@ApiModelProperty(value = "渠道显示名称")
	private String channelName;

	@ApiModelProperty(value = "渠道Id")
	@JsonSerialize(using = ToStringSerializer.class)
	private Long channelId;

	@ApiModelProperty(value = "汇率")
	private BigDecimal exchangeRatio;

	@ApiModelProperty(value = "基准货币单位")
	private String baseCurrency;

	@ApiModelProperty(value = "客户单笔固定费用")
	private BigDecimal userSingleFixedFee;

	@ApiModelProperty(value = "客户交易百分比手续费")
	private BigDecimal userTradePercentageFee;

	@ApiModelProperty(value = "客户单笔最低手续费")
	private BigDecimal userSingleLeastFee;

	@ApiModelProperty(value = "汇差百分比")
	private BigDecimal userExchangeDifferencePercentage;
}
