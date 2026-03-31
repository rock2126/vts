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

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.trade.agent.entity.UsersEntity;

import java.math.BigDecimal;
import java.util.List;

/**
 * 代理商用户 视图实体类
 *
 * @author BladeX
 * @since 2025-04-09
 */
@Data
public class AgentCountVO {
	private static final long serialVersionUID = 1L;

	/**
	 * 总入金
	 */
	@Schema(description = "总入金")
	private BigDecimal totalDeposit;
	/**
	 * 总出金
	 */
	@Schema(description = "总出金")
	private BigDecimal totalWithdrawal;
	/**
	 * 净入金
	 */
	@Schema(description = "净入金")
	private BigDecimal netDeposit;

	@Schema(description = "累计产生佣金")
	private BigDecimal accumulatedCommission;

	@Schema(description = "交易手续费")
	private BigDecimal handlingFee;

	@Schema(description = "客户数量")
	private Long numberOfCustomers;

	@Schema(description = "盈亏")
	private BigDecimal profitLoss;

	@Schema(description = "已结算佣金")
	private BigDecimal settledCommission;

	@Schema(description = "未结算佣金")
	private BigDecimal unsettledCommission;

	@Schema(description = "交易量")
	private BigDecimal tradingVolume;

	public AgentCountVO() {
		this.settledCommission = BigDecimal.ZERO;
		this.unsettledCommission = BigDecimal.ZERO;
		this.tradingVolume = BigDecimal.ZERO;
		this.totalDeposit = BigDecimal.ZERO;
		this.totalWithdrawal = BigDecimal.ZERO;
		this.netDeposit = BigDecimal.ZERO;
		this.accumulatedCommission = BigDecimal.ZERO;
		this.handlingFee = BigDecimal.ZERO;
		this.numberOfCustomers = 0L;
		this.profitLoss = BigDecimal.ZERO;
	}

}
