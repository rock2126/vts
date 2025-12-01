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
public class ResourceReportPageVO extends DepositOrderEntity {

	private static final long serialVersionUID = 1L;
	@ApiModelProperty(value = "渠道类型")
	private String channelNo;

	@ApiModelProperty(value = "客户账号")
	private String account;

	@ApiModelProperty(value = "交易账户ID")
	@JsonSerialize(using = ToStringSerializer.class)
	private Long tradeAccountId;

	@ApiModelProperty(value = "基准货币单位")
	private String baseCurrency;

	@ApiModelProperty(value = "资源账号")
	private String resouceAccount;

	@ApiModelProperty(value = "地址",hidden = true)
	private String address;

	@ApiModelProperty(value = "订单金额")
	private BigDecimal baseOrderAmount;

	@ApiModelProperty(value = "支付金额")
	private BigDecimal receiptAmount;

	@ApiModelProperty(value = "汇率")
	private BigDecimal exchangeRate;

	@ApiModelProperty(value = "订单编号")
	private String orderNo;

	@ApiModelProperty(value = "法币")
	private String symbol;

	@ApiModelProperty("到账时间")
	private Date receiptTime;

	@ApiModelProperty(value = "创建时间")
	private Date createTime;


}
