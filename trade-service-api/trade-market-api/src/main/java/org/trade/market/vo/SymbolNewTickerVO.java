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
package org.trade.market.vo;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.trade.market.serialize.BigDecimalSerialize;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 产品最新Ticker数据 实体类
 *
 * @author trade
 * @since 2024-05-11
 */
@Data
@ApiModel(value = "产品最新Ticker数据", description = "产品最新Ticker数据")
public class SymbolNewTickerVO implements Serializable {
	private static final long serialVersionUID = 1L;

	/**
	 * 交易品种
	 */
	@ApiModelProperty(value = "交易品种")
	private String symbol;

	/**
	 * 响应生成时间点
	 */
	@ApiModelProperty(value = "响应生成时间点")
	private Long time;

	/**
	 * 开盘价
	 */
	@JsonSerialize(using = BigDecimalSerialize.class)
	@ApiModelProperty(value = "开盘价")
	private BigDecimal open;
	/**
	 * 最新价
	 */
	@JsonSerialize(using = BigDecimalSerialize.class)
	@ApiModelProperty(value = "最新价")
	private BigDecimal close;
	/**
	 * 最低价
	 */
	@JsonSerialize(using = BigDecimalSerialize.class)
	@ApiModelProperty(value = "最低价")
	private BigDecimal low;
	/**
	 * 最高价
	 */
	@JsonSerialize(using = BigDecimalSerialize.class)
	@ApiModelProperty(value = "最高价")
	private BigDecimal high;

}
