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
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.springblade.common.serialize.BigDecimalSerialize;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;

/**
 * 汇率管理表 视图实体类
 *
 * @author sam
 * @since 2024-12-12
 */
@Data
public class ExchangeRateAddDTO {

	private static final long serialVersionUID = 1L;

	/**
	 * 货币名称
	 */
	@NotBlank(message = "{param.not_null}")
	@ApiModelProperty(value = "货币名称")
	private String currencyName;
	/**
	 * 货币简称
	 */
	@NotBlank(message = "{param.not_null}")
	@ApiModelProperty(value = "货币编号")
	private String currencyCode;
	/**
	 * 基准货币
	 */
	@NotBlank(message = "{param.not_null}")
	@ApiModelProperty(value = "基准货币")
	private String baseCurrency;
	/**
	 * 兑换比例
	 */
	@NotNull(message = "{param.not_null}")
	@ApiModelProperty(value = "兑换比例")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal exchangeRatio;
	/**
	 * 货币符号
	 */
	@NotBlank(message = "{param.not_null}")
	@ApiModelProperty(value = "货币符号")
	private String currencySymbol;

	@ApiModelProperty(value = "用户ID",hidden = true)
	private Long userId;
}
