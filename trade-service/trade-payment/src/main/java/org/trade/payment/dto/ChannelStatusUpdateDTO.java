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

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.trade.payment.enums.ChannelStatusEnum;
import org.trade.payment.enums.FundsTypeTypeEnum;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;

/**
 * 渠道管理配置表 实体类
 *
 * @author sam
 * @since 2024-12-10
 */
@Data
@ApiModel(value = "ChannelConfig对象", description = "渠道管理配置表")
public class ChannelStatusUpdateDTO implements Serializable {

	@NotNull(message = "{param.not_null}")
	@ApiModelProperty(value = "渠道ID")
	private Long id;


	@NotNull(message = "{param.not_null}")
	@ApiModelProperty(value = "资金类型")
	private FundsTypeTypeEnum fundsType;




	@NotNull(message = "{param.not_null}")
	@ApiModelProperty(value = "开关状态，1打开，0关闭")
	private ChannelStatusEnum status;



}
