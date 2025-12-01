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
import org.trade.payment.enums.UserReportEnum;

import java.io.Serializable;


@Data
@ApiModel(value = "DwReportReqDTO", description = "DwReportReqDTO")
public class DwReportReqDTO implements Serializable {

	private static final long serialVersionUID = 1L;

	@ApiModelProperty(value = "开始月份")
	private String startTime;

	@ApiModelProperty(value = "结束月份")
	private String endTime;

	@ApiModelProperty(value = "统计项目类型")
	private UserReportEnum countType;

	@ApiModelProperty(value = "渠道ID,全部渠道为空")
	private Long channelId;



}
