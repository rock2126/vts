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

import java.math.BigDecimal;
import java.util.Date;

/**
 * 渠道出金结算报表 视图实体类
 *
 * @author sam
 * @since 2024-12-13
 */
@Data
@EqualsAndHashCode(callSuper = false)
public class ResourceReportPageVO extends DepositOrderEntity {

	private static final long serialVersionUID = 1L;
	@Schema(description = "渠道类型")
	private String channelNo;

	@Schema(description = "客户账号")
	private String account;

	@Schema(description = "交易账户ID")
	@JsonSerialize(using = ToStringSerializer.class)
	private Long tradeAccountId;

	@Schema(description = "基准货币单位")
	private String baseCurrency;

	@Schema(description = "资源账号")
	private String resouceAccount;

	@Schema(description = "地址",hidden = true)
	private String address;

	@Schema(description = "订单金额")
	private BigDecimal baseOrderAmount;

	@Schema(description = "支付金额")
	private BigDecimal receiptAmount;

	@Schema(description = "汇率")
	private BigDecimal exchangeRate;

	@Schema(description = "订单编号")
	private String orderNo;

	@Schema(description = "法币")
	private String symbol;

	@Schema(description = "到账时间")
	private Date receiptTime;

	@Schema(description = "创建时间")
	private Date createTime;


}
