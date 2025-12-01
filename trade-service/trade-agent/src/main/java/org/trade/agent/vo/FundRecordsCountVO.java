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
package org.trade.agent.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.trade.agent.entity.FundRecordsEntity;

import java.math.BigDecimal;


@Data
public class FundRecordsCountVO {
	private static final long serialVersionUID = 1L;

	@ApiModelProperty(value = "总入金")
	private BigDecimal totalDeposit;

	@ApiModelProperty(value = "总出金")
	private BigDecimal totalWithdrawal;

	@ApiModelProperty(value = "净入金")
	private BigDecimal netDeposit;

	public FundRecordsCountVO() {
		this.totalDeposit = BigDecimal.ZERO;
		this.totalWithdrawal = BigDecimal.ZERO;
		this.netDeposit = BigDecimal.ZERO;
	}

}
