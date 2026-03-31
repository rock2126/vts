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

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;

/**
 * 入金订单表 实体类
 *
 * @author sam
 * @since 2024-12-11
 */
@Data
@Schema(description = "WithdrawalOrderAddVO对象", description = "出金订单表")
public class WithdrawalOrderAddDTO {


	@Schema(description = "支付渠道ID")
	@NotBlank(message = "{param.not_null}")
	private String channelId;

	@Schema(description = "订单金额(基准单位)")
	@NotNull(message = "{param.not_null}")
	private BigDecimal baseOrderAmount;

	@Schema(description = "提币地址")
	private String address;

	@Schema(description = "银行卡")
	private String bankCard;

	@Schema(description = "银行名称")
	private String bankName;

	@Schema(description = "交易账户ID")
	@NotNull(message = "{param.not_null}")
	private Long tradeAccountId;

	@Schema(description = "账户密码")
	@NotBlank(message = "{param.not_null}")
	private String password;

	@Schema(description = "手机验证码")
	@NotNull(message = "{param.not_null}")
	@Pattern(regexp = "^[0-9]+$", message = "验证码必须是数字")
	@JsonSerialize(using = ToStringSerializer.class)
	private String phoneCode;


	@Schema(description = "用户ID",hidden = true)
	@JsonSerialize(using = ToStringSerializer.class)
	private Long userId;
}
