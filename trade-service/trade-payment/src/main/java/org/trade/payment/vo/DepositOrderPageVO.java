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
import org.trade.payment.enums.DOrdrderSatusEnum;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 入金订单表 实体类
 *
 * @author sam
 * @since 2024-12-11
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Schema(description = "DepositOrderPageVO对象")
public class DepositOrderPageVO extends DepositOrderEntity {

	@Schema(description = "userId")
	@JsonSerialize(using = ToStringSerializer.class)
	private Long userId;

	@Schema(description = "创建时间")
	private Date createTime;

	@Schema(description = "渠道订单编号")
	private String channelOrderNo;

	@Schema(description = "账号")
	private String account;

	@Schema(description = "交易账户ID")
	@JsonSerialize(using = ToStringSerializer.class)
	private Long tradeAccountId;

	@Schema(description = "账户组CODE")
	private String groupCode;

	@Schema(description = "渠道展示名称")
	private String channelRevealName;

	@Schema(description = "订单状态")
	private DOrdrderSatusEnum status;

	@Schema(description = "基准货币单位")
	private String baseCurrency;

	@Schema(description = "支付渠道字典值")
	private String channelType;

	@Schema(description = "支付渠道名称")
	private String channelName;

	@Schema(description = "订单编号")
	private String orderNo;

	@Schema(description = "基准货币订单金额")
	private BigDecimal baseOrderAmount;

	@Schema(description = "渠道图标")
	private String channelIcon;

	@Schema(description = "渠道结算汇率")
	private BigDecimal channelExchangeRate;

	@Schema(description = "更新时间")
	private Date updateTime;

	@Schema(description = "到账时间")
	private  Date receiptTime;

	@Schema(description = "备注")
	private String remark;



}
