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

import java.math.BigDecimal;

/**
 * 代理商用户 视图实体类
 *
 * @author BladeX
 * @since 2025-04-09
 */
@Data
public class AgentCountDataVO {
	private static final long serialVersionUID = 1L;

	/**
	 * 总入金
	 */
	@ApiModelProperty(value = "总入金")
	private BigDecimal totalDeposit;
	/**
	 * 总出金
	 */
	@ApiModelProperty(value = "总出金")
	private BigDecimal totalWithdrawal;
	/**
	 * 净入金
	 */
	@ApiModelProperty(value = "净入金")
	private BigDecimal netDeposit;


	@ApiModelProperty(value = "名下用户产生佣金")
	private BigDecimal accumulatedCommission;


	@ApiModelProperty(value = "名下下客户数")
	private Integer numberOfCustomers;

	@ApiModelProperty(value = "邀请客户数")
	private Integer numberOfInvited ;

	@ApiModelProperty(value = "交易量")
    private BigDecimal tradeVolume;



	public AgentCountDataVO(){
		this.totalDeposit = BigDecimal.ZERO;
		this.totalWithdrawal = BigDecimal.ZERO;
		this.netDeposit = BigDecimal.ZERO;
		this.tradeVolume = BigDecimal.ZERO;
		this.accumulatedCommission = BigDecimal.ZERO;
		this.tradeVolume = BigDecimal.ZERO;
		this.numberOfInvited = 0;
		this.numberOfCustomers=0;
	}

}
