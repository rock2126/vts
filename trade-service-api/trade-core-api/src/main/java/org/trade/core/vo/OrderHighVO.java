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
package org.trade.core.vo;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.trade.core.serialize.BigDecimalSerialize;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 高风险保证金订单 视图实体类
 *
 * @author trade
 * @since 2024-04-24
 */
@Data
public class OrderHighVO implements Serializable {
	private static final long serialVersionUID = 1L;

	/**
	 * 交易账户ID
	 */
	@JsonSerialize(using = ToStringSerializer.class)
	@ApiModelProperty(value = "交易账户ID")
	private Long accountId;
	/**
	 * 客户id
	 */
	@ApiModelProperty(value = "客户id")
	private String clientId;
	/**
	 * 客户
	 */
	@ApiModelProperty(value = "客户")
	private String client;
	/**
	 * 持仓单id
	 */
	@ApiModelProperty(value = "持仓单id")
	private String bagOrderId;
	/**
	 * 账户组别
	 */
	@ApiModelProperty(value = "账户组别")
	private String accountGroup;
	/**
	 * 余额
	 */
	@JsonSerialize(using = BigDecimalSerialize.class)
	@ApiModelProperty(value = "余额")
	private BigDecimal money;
	/**
	 * 保证金比例
	 */
	@JsonSerialize(using = BigDecimalSerialize.class)
	@ApiModelProperty(value = "保证金比例")
	private BigDecimal marginRatio;

}
