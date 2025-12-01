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
@EqualsAndHashCode(callSuper = true)
public class SubUserListVO extends UsersEntity {
	private static final long serialVersionUID = 1L;
	/**
	 * 交易手数
	 */
	@ApiModelProperty(value = "交易手数")
	private Integer tradeVolume;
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

	@ApiModelProperty(value = "产生佣金")
	private BigDecimal generateCommission;

	@ApiModelProperty(value = "名下客户累计产生佣金")
	private BigDecimal accumulatedCommission;

	@ApiModelProperty(value = "交易手续费")
	private BigDecimal handlingFee;

	@ApiModelProperty(value = "钱包余额")
	private BigDecimal walletBalance;

	@ApiModelProperty(value = "未返佣余额")
	private BigDecimal unsettledRebateBalance;

	@ApiModelProperty(value = "客户数量")
	private Long numberOfCustomers;

	@ApiModelProperty(value = "是否有子级,true有,false没有")
	private Boolean hasChildren;

}
