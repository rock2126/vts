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
@Schema(description = "WithdrawalSearchVO对象")
public class WithdrawalOrderSearchDTO {


	@Schema(description = "账户组编码")
	private String groupCode;

	@Schema(description = "账户号")
	private String account;

	@Schema(description = "支付渠道ID")
	private String channelId;

	@Schema(description = "订单金额")
	private BigDecimal orderAmount;

	@Schema(description = "提币地址")
	private String address;

	@Schema(description = "订单状态")
	private WOrdrderSatusEnum status;

	@Schema(description = "交易账户ID")
	private Long tradeAccountId;

	@Schema(description = "订单编号")
	private String orderNo;

	@Schema(description = "用户ID",hidden = true)
	@JsonSerialize(using = ToStringSerializer.class)
	private Long userId;

	@Schema(description = "创建开始时间")
	private String createStartTime;

	@Schema(description = "创建结束时间")
	private String createEndTime;

	@Schema(description = "到账开始时间")
	private String receiptStartTime;

	@Schema(description = "到账结束时间")
	private String receiptEndTime;

	@Schema(description = "开始时间")
	private String startTime;

	@Schema(description = "结束时间")
	private String endTime;


}
