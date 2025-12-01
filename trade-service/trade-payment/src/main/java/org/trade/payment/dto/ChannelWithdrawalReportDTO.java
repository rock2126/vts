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
import org.trade.payment.enums.TimeTypeEnum;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * 渠道出金结算报表 视图实体类
 *
 * @author sam
 * @since 2024-12-13
 */
@Data
public class ChannelWithdrawalReportDTO {
	private static final long serialVersionUID = 1L;

	@ApiModelProperty(value = "渠道商")
	private String channelType;


	@NotNull(message = "{param.not_null}")
	@ApiModelProperty(value = "统计时间类型")
	private TimeTypeEnum timeType;


	@ApiModelProperty(value = "到账起始时间")
	private String startTime;

	@ApiModelProperty(value = "到账结束时间")
	private String endTime;

}
