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
package org.trade.activity.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;


@Data
@TableName("activity_first_deposit_order")
@ApiModel(value = "FirstDepositOrderEntity", description = "FirstDepositOrderEntity")
public class FirstDepositOrderEntity {

	@JsonSerialize(using = ToStringSerializer.class)
	@ApiModelProperty(value = "主键")
	@TableId(value = "id", type = IdType.ASSIGN_ID)
	private Long id;

	@ApiModelProperty("创建时间")
	private Date createTime;

	@ApiModelProperty("更新时间")
	private Date updateTime;

	@ApiModelProperty(value = "活动订单号")
	private String activityOrderNo;

	@ApiModelProperty(value = "客户UID")
	private String customerUid;

	@ApiModelProperty(value = "客户邮箱")
	private String email;

	@ApiModelProperty(value = "客户手机号")
	private String phone;

	@ApiModelProperty(value = "用户ID")
	@JsonSerialize(using = ToStringSerializer.class)
	private Long userId;

	@ApiModelProperty(value = "交易账户ID")
	@JsonSerialize(using = ToStringSerializer.class)
	private Long tradeAccountId;

	@ApiModelProperty(value = "报名时间")
	private Date signupTime;

	@ApiModelProperty(value = "结束时间")
	private Date endTime;

	@ApiModelProperty(value = "true开，false关")
	private Boolean status;

	@ApiModelProperty(value = "累计充值金额")
	private BigDecimal totalRechargeAmount;

	@ApiModelProperty(value = "剩余赠送金额")
	private BigDecimal remainingRewardAmount;

	@ApiModelProperty(value = "累计领取金额")
	private BigDecimal totalClaimedAmount;

	@ApiModelProperty(value = "剩余未发放交易量")
	private BigDecimal remainingTradeVolume;

	@ApiModelProperty(value = "累计交易手数")
	private BigDecimal totalTradeVolume;

	@ApiModelProperty(value = "交易订单数量")
	private Long tradeOrderNum;


	public FirstDepositOrderEntity() {
		this.remainingRewardAmount = BigDecimal.ZERO;
		this.totalTradeVolume = BigDecimal.ZERO;
		this.totalClaimedAmount = BigDecimal.ZERO;
		this.totalRechargeAmount = BigDecimal.ZERO;
		this.remainingTradeVolume = BigDecimal.ZERO;
	}

}
