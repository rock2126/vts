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

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.io.Serializable;

/**
 * 产品K线数据 视图实体类
 *
 * @author trade
 * @since 2024-05-11
 */
@Data
@ApiModel(value = "产品K线数据搜索对象", description = "产品K线数据搜索对象")
public class  SymbolKlineSearchVO implements Serializable {
	private static final long serialVersionUID = 1L;

	/**
	 * 是否首次请求
	 */
	@ApiModelProperty(value = "是否首次请求")
	private Boolean first;

	/**
	 * symbol
	 */
	@NotBlank(message = "{param.not_null}")
	@ApiModelProperty(value = "symbol")
	private String symbol;

	/**
	 * K线类型
	 */
	@NotBlank(message = "{param.not_null}")
	@ApiModelProperty(value = "K线类型")
	private String klineType;

	/**
	 * K线时间
	 */
	@ApiModelProperty(value = "K线时间")
	private Long klineTime;

	/**
	 * K线数量
	 */
	@ApiModelProperty(value = "K线数量")
	private Integer size = Integer.MAX_VALUE;

	/**
	 * K线开始时间
	 */
	@ApiModelProperty(value = "K线开始时间")
	private Long startKlineTime;

	/**
	 * K线结束时间
	 */
	@ApiModelProperty(value = "K线结束时间")
	private Long endKlineTime;
}
