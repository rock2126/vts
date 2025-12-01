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
package org.trade.core.dto;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.trade.core.serialize.BigDecimalSerialize;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 行情价格 数据传输对象实体类
 *
 * @author trade
 * @since 2024-04-24
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class MarketPriceDTO implements Serializable {
	private static final long serialVersionUID = 1L;

	/**
	 * 报价
	 */
	@ApiModelProperty(value = "报价")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal price;
	/**
	 * 数量
	 */
	@ApiModelProperty(value = "数量")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal amount;
}
