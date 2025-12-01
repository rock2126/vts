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
@ApiModel(value = "DepositOrderPageVO对象", description = "DepositOrderPageVO")
public class DepositOrderPageVO extends DepositOrderEntity {

	@ApiModelProperty(value = "userId")
	@JsonSerialize(using = ToStringSerializer.class)
	private Long userId;

	@ApiModelProperty(value = "创建时间")
	private Date createTime;

	@ApiModelProperty(value = "渠道订单编号")
	private String channelOrderNo;

	@ApiModelProperty(value = "账号")
	private String account;

	@ApiModelProperty(value = "交易账户ID")
	@JsonSerialize(using = ToStringSerializer.class)
	private Long tradeAccountId;

	@ApiModelProperty(value = "账户组CODE")
	private String groupCode;

	@ApiModelProperty(value = "渠道展示名称")
	private String channelRevealName;

	@ApiModelProperty(value = "订单状态")
	private DOrdrderSatusEnum status;

	@ApiModelProperty(value = "基准货币单位")
	private String baseCurrency;

	@ApiModelProperty(value = "支付渠道字典值")
	private String channelType;

	@ApiModelProperty(value = "支付渠道名称")
	private String channelName;

	@ApiModelProperty(value = "订单编号")
	private String orderNo;

	@ApiModelProperty(value = "基准货币订单金额")
	private BigDecimal baseOrderAmount;

	@ApiModelProperty(value = "渠道图标")
	private String channelIcon;

	@ApiModelProperty(value = "渠道结算汇率")
	private BigDecimal channelExchangeRate;

	@ApiModelProperty("更新时间")
	private Date updateTime;

	@ApiModelProperty(value = "到账时间")
	private  Date receiptTime;

	@ApiModelProperty(value = "备注")
	private String remark;



}
