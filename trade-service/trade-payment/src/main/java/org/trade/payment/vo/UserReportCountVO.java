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

	@Schema(description = "交易账户号")
	private String account;

	@Schema(description = "交易账户ID")
	@JsonSerialize(using = ToStringSerializer.class)
	private String tradeAccountId;

	@Schema(description = "货币类型")
	private String baseCurrency;

	@Schema(description = "订单数量")
	private Long orderQuantity;

	@Schema(description = "入金订单数量")
	private Long depositOrderQuantity;

	@Schema(description = "出金订单数量")
	private Long withdrawOrderQuantity;

	@Schema(description = "入金成功数量")
	private Long depositSuccessQuantity;

	@Schema(description = "出金成功数量")
	private Long withdrawSuccessQuantity;

	@Schema(description = "入金金额")
	private BigDecimal customerDepositAmount;

	@Schema(description = "入金手续费")
	private BigDecimal depositHandlingFee;

	@Schema(description = "出金金额")
	private BigDecimal customerWithdrawAmount;

	@Schema(description = "出金手续费")
	private BigDecimal withdrawHandlingFee;

	@Schema(description = "出金到账金额")
	private BigDecimal withdrawalReceiptAmount;

	@Schema(description = "手续费合计")
	private BigDecimal totalHandlingFee;

	@Schema(description = "出入金合计")
	private BigDecimal totalDwAmount;


}
