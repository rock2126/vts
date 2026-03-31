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

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;


@Data
@Schema(description = "DepositOrderDetailCPageVO", description = "DepositOrderDetailCPageVO")
public class DepositOrderDetailCPageVO implements Serializable {

	private static final long serialVersionUID = 1L;
	@Schema(description = "用户渠道")
	private Long channelId;

	@Schema(description = "姓")
	private String lastName;

	@Schema(description = "名字")
	private String firstName;

	@Schema(description = "用户UID")
	private String account;


	@Schema(description = "手机号")
	private String phone;

	@Schema(description = "邮箱")
	private String email;


	@Schema(description = "订单金额")
	private BigDecimal money;

	@Schema(description = "基准货币单位")
	private String baseCurrency;

	@Schema(description = "累计订单数")
	private Long orderQuantity;

	@Schema(description = "成功订单数")
	private Long successOrderQuantity;


	@Schema(description = "用户注册时间")
	@JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
	private Date regTime;

	@Schema(description = "首充金额")
	private BigDecimal firstAMoney;

	@Schema(description = "入金方式")
	private String incomingType;


	@Schema(description = "用户ID")
	@JsonSerialize(using = ToStringSerializer.class)
	private Long userId;

	@Schema(description = "订单时间")
	private String orderTime;

	@Schema(description = "交易账号ID")
	@JsonSerialize(using = ToStringSerializer.class)
	private Long tradeAccountId;

	@Schema(description = "支付渠道")
	private String channelName;


}
