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

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.trade.payment.enums.FundsTypeTypeEnum;

import javax.validation.constraints.NotNull;

/**
 * 渠道管理配置表 视图实体类
 *
 * @author sam
 * @since 2024-12-10
 */
@Data
public class ChannelConfigSearchDTO {
	private static final long serialVersionUID = 1L;

	/**
	 * 渠道名称
	 */
	@ApiModelProperty(value = "渠道名称")
	private String channelName;


	/**
	 * 出入金币种
	 */
	@ApiModelProperty(value = "出入金币种,通道币种")
	private String symbol;


	@ApiModelProperty(value = "资金类型（DEPOSIT入金，WITHDRAWAL出金)")
	@NotNull(message = "{param.not_null}")
	private FundsTypeTypeEnum fundsType;


}
