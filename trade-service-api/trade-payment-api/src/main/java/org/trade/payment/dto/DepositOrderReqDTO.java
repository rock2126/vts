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

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.springblade.core.mp.support.Query;
import org.trade.payment.enums.DOrdrderSatusEnum;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.Date;


@Data
@EqualsAndHashCode(callSuper = false)
@Schema(description = "DepositOrderReqDTO")
public class DepositOrderReqDTO extends Query implements Serializable {

	private static final long serialVersionUID = 1L;

	@Schema(description = "开始时间")
	private Date startTime;

	@Schema(description = "结束时间")
	private Date endTime;

	@Schema(description = "是否首入订单1是，0否")
	private Integer isFirst;

	@Schema(description = "支付通道")
	private String channelType;

	@Schema(description = "订单状态")
	private DOrdrderSatusEnum status;

	@Schema(description = "订单号")
	private String orderNo;

	@Schema(description = "账号")
	private String account;

	@Schema(description = "入金方式")
	private String channelNoValue;

	@Schema(description = "用户ID")
	@JsonSerialize(using = ToStringSerializer.class)
	private Long userId;

	@Schema(description = "订单时间")
	private String orderTime;

	private String channelName;
}
