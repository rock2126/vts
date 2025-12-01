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
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 渠道入金结算报表 视图实体类
 *
 * @author sam
 * @since 2024-12-13
 */
@Data
public class UserReportCountVO{

	private static final long serialVersionUID = 1L;

	@ApiModelProperty(value = "交易账户号")
	private String account;

	@ApiModelProperty(value = "交易账户ID")
	@JsonSerialize(using = ToStringSerializer.class)
	private String tradeAccountId;

	@ApiModelProperty(value = "货币类型")
	private String baseCurrency;

	@ApiModelProperty(value = "订单数量")
	private Long orderQuantity;

	@ApiModelProperty(value = "入金订单数量")
	private Long depositOrderQuantity;

	@ApiModelProperty(value = "出金订单数量")
	private Long withdrawOrderQuantity;

	@ApiModelProperty(value = "入金成功数量")
	private Long depositSuccessQuantity;

	@ApiModelProperty(value = "出金成功数量")
	private Long withdrawSuccessQuantity;

	@ApiModelProperty(value = "入金金额")
	private BigDecimal customerDepositAmount;

	@ApiModelProperty(value = "入金手续费")
	private BigDecimal depositHandlingFee;

	@ApiModelProperty(value = "出金金额")
	private BigDecimal customerWithdrawAmount;

	@ApiModelProperty(value = "出金手续费")
	private BigDecimal withdrawHandlingFee;

	@ApiModelProperty(value = "出金到账金额")
	private BigDecimal withdrawalReceiptAmount;

	@ApiModelProperty(value = "手续费合计")
	private BigDecimal totalHandlingFee;

	@ApiModelProperty(value = "出入金合计")
	private BigDecimal totalDwAmount;


}
