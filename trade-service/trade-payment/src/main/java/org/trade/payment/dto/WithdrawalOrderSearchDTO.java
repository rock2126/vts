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
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.apache.ibatis.annotations.Param;
import org.trade.payment.enums.WOrdrderSatusEnum;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 入金订单表 实体类
 *
 * @author sam
 * @since 2024-12-11
 */
@Data
@ApiModel(value = "WithdrawalSearchVO对象", description = "出金订单查询")
public class WithdrawalOrderSearchDTO {


	@ApiModelProperty(value = "账户组编码")
	private String groupCode;

	@ApiModelProperty(value = "账户号")
	private String account;

	@ApiModelProperty(value = "支付渠道ID")
	private String channelId;

	@ApiModelProperty(value = "订单金额")
	private BigDecimal orderAmount;

	@ApiModelProperty(value = "提币地址")
	private String address;

	@ApiModelProperty(value = "订单状态")
	private WOrdrderSatusEnum status;

	@ApiModelProperty(value = "交易账户ID")
	private Long tradeAccountId;

	@ApiModelProperty(value = "订单编号")
	private String orderNo;

	@ApiModelProperty(value = "用户ID",hidden = true)
	@JsonSerialize(using = ToStringSerializer.class)
	private Long userId;

	@ApiModelProperty("创建开始时间")
	private String createStartTime;

	@ApiModelProperty("创建结束时间")
	private String createEndTime;

	@ApiModelProperty("到账开始时间")
	private String receiptStartTime;

	@ApiModelProperty("到账结束时间")
	private String receiptEndTime;

	@ApiModelProperty(value = "开始时间")
	private String startTime;

	@ApiModelProperty(value = "结束时间")
	private String endTime;


}
