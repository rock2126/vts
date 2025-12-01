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
package org.trade.follow.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

import java.math.BigDecimal;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 交易账户收益率 实体类
 *
 * @author BladeX
 * @since 2024-07-22
 */
@Data
@TableName("follow_trade_account_earning")
@ApiModel(value = "TradeAccountEarning对象", description = "交易账户收益率")
public class TradeAccountEarningEntity implements Serializable {

	private static final long serialVersionUID = 1L;
	/**
	 * 主键
	 */
	@JsonSerialize(using = ToStringSerializer.class)
	@ApiModelProperty(value = "主键")
	@TableId(value = "id", type = IdType.ASSIGN_ID)
	private Long id;
	/**
	 * 交易账户Id
	 */
	@ApiModelProperty(value = "交易账户Id")
	private Long tradeAccountId;
	/**
	 * 日期
	 */
	@ApiModelProperty(value = "日期")
	private LocalDate date;
	/**
	 * 收益率
	 */
	@ApiModelProperty(value = "收益率")
	private BigDecimal earningRate;

	@ApiModelProperty(value = "账户余额")
	private BigDecimal money;
	@ApiModelProperty(value = "净值")
	private BigDecimal netValue;

	private LocalDateTime createTime;

}
