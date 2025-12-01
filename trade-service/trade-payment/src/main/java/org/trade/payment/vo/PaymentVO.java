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

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 渠道管理配置表 视图实体类
 *
 * @author sam
 * @since 2024-12-10
 */
@Data
@ApiModel(value = "支付方式", description = "支付方式")
public class PaymentVO implements Serializable {
	private static final long serialVersionUID = 1L;

	@ApiModelProperty(value = "支付类型编号")
	private String channelNo;

	@ApiModelProperty(value = "支付类型编号值")
	private String channelNoValue;

	@JsonSerialize(using = ToStringSerializer.class)
	@ApiModelProperty(value = "渠道ID")
	private Long channelId;

}
