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

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

@Data
@ApiModel(value = "活跃用户表", description = "活跃用户表")
public class DwReportVO implements Serializable {

	private static final long serialVersionUID = 1L;

	@ApiModelProperty(value = "总入金额")
	private BigDecimal totalDepositAmount;

	@ApiModelProperty(value = "总出金额")
	private BigDecimal totalWithdrawalAmount;

	@ApiModelProperty(value = "入金人数")
	private Long depositUserCount;

	@ApiModelProperty(value = "出金人数")
	private Long withdrawalUserCount;


}
