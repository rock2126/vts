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
package org.trade.core.vo.search;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.trade.core.enums.OrderMode;

import java.io.Serializable;

/**
 * Account搜索对象
 *
 * @author trade
 * @since 2024-04-24
 */
@Data
@ApiModel(value = "Account搜索对象", description = "Account搜索对象")
public class AccountSearchVO implements Serializable {
	private static final long serialVersionUID = 1L;

	/**
	 * 交易账号名称
	 */
	@ApiModelProperty(value = "交易账号名称")
	private String name;
	/**
	 * 交易账号ID
	 */
	@JsonSerialize(using = ToStringSerializer.class)
	@ApiModelProperty(value = "交易账号ID")
	private Long accountId;
	/**
	 * 交易账号组ID
	 */
	@JsonSerialize(using = ToStringSerializer.class)
	@ApiModelProperty(value = "交易账号组ID")
	private Long accountGroupId;
	/**
	 * 客户ID
	 */
	@JsonSerialize(using = ToStringSerializer.class)
	@ApiModelProperty(value = "客户ID")
	private Long clientId;
	/**
	 * 客户登录账号
	 */
	@ApiModelProperty(value = "客户登录账号")
	private String clientAccount;
	/**
	 * 订单模式【下单】
	 */
	@ApiModelProperty(value = "订单模式")
	private OrderMode orderMode;
	/**
	 * 是否模拟
	 */
	@ApiModelProperty(value = "是否模拟")
	private Boolean isSimulate;
}
