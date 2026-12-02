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
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;


@Data
@TableName("activity_first_deposit_order_detail")
@Schema(description = "activity_first_deposit_order_detail对象")
public class FirstDepositOrderDetailEntity {

	@JsonSerialize(using = ToStringSerializer.class)
	@Schema(description = "主键")
	@TableId(value = "id", type = IdType.ASSIGN_ID)
	private Long id;

	@Schema(description = "创建时间")
	private Date createTime;

	@Schema(description = "更新时间")
	private Date updateTime;

	@Schema(description = "品种组名称")
	private String symbolGroupName;

	@Schema(description = "品种组ID")
	@JsonSerialize(using = ToStringSerializer.class)
	private Long symbolGroupId;

	@Schema(description = "交易品种")
	private String symbol;

	@Schema(description = "状态")
	private Boolean status;

	@Schema(description = "实际交易手数")
	private BigDecimal tradeVolume;

	@Schema(description = "结算交易手数")
	private BigDecimal settleTradeVolume;

	@Schema(description = "本次领取金额")
	private BigDecimal claimedAmount;

	@Schema(description = "交易订单号")
	private String tradeOrderNo;

	@Schema(description = "平仓委托单ID")
	@JsonSerialize(using = ToStringSerializer.class)
	private Long closeOrderId;

	@Schema(description = "活动订单号")
	private String activityOrderNo;

}
