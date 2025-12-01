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
package org.trade.payment.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;
import java.math.BigDecimal;

/**
 * 入金订单表 实体类
 *
 * @author sam
 * @since 2024-12-11
 */
@Data
@ApiModel(value = "DepositOrder对象", description = "入金订单表")
public class DepositOrderAddDTO {

	@NotNull(message = "{param.not_null}")
	@ApiModelProperty(value = "交易账户ID")
	private Long tradeAccountId;

	@NotNull(message = "{param.not_null}")
	@ApiModelProperty(value = "支付渠道ID")
	private Long channelId;

	@ApiModelProperty(value = "订单金额（转入金额）=客户入金金额+客户入金手续费")
	private BigDecimal baseOrderAmount;

	@ApiModelProperty(value = "用户ID",hidden = true)
	private Long userId;

}
