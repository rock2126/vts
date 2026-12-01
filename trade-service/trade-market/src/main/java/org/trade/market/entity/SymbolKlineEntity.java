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
package org.trade.market.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import io.swagger.v3.oas.annotations.media.Schema;
import java.math.BigDecimal;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import java.io.Serializable;

/**
 * 产品K线数据 实体类
 *
 * @author wynn
 * @since 2025-05-15
 */
@Data
@TableName("market_symbol_kline")
@Schema(description = "SymbolKline对象")
public class SymbolKlineEntity implements Serializable {

	private static final long serialVersionUID = 1L;

    @com.baomidou.mybatisplus.annotation.TableField(exist = false)
    @com.fasterxml.jackson.annotation.JsonIgnore
    private Long validMinutes;
	/**
	 * 主键
	 */
	@JsonSerialize(using = ToStringSerializer.class)
	@Schema(description = "主键")
	@TableId(value = "id", type = IdType.AUTO)
	private Long id;

	/**
	 * 交易品种
	 */
	@Schema(description = "交易品种")
	private String symbol;
	/**
	 * K线时间
	 */
	@Schema(description = "K线时间")
	private Long klineTime;
	/**
	 * K线类型
	 */
	@Schema(description = "K线类型")
	private String klineType;
	/**
	 * 本阶段开盘价
	 */
	@Schema(description = "本阶段开盘价")
	private BigDecimal open;
	/**
	 * 本阶段最高价
	 */
	@Schema(description = "本阶段最高价")
	private BigDecimal high;
	/**
	 * 本阶段最低价
	 */
	@Schema(description = "本阶段最低价")
	private BigDecimal low;
	/**
	 * 本阶段收盘价
	 */
	@Schema(description = "本阶段收盘价")
	private BigDecimal close;

}
