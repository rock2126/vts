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
import org.trade.agent.enums.UserTypeEnum;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 * 代理商用户 视图实体类
 *
 * @author BladeX
 * @since 2025-04-09
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class UsersVO extends UsersEntity {
	private static final long serialVersionUID = 1L;


	/**
	 * 交易手数
	 */
	@ApiModelProperty(value = "交易手数")
	private BigDecimal tradeVolume;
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

	@ApiModelProperty(value = "入金")
	private BigDecimal deposit;

	@ApiModelProperty(value = "出金")
	private BigDecimal withdrawal;

	@ApiModelProperty(value = "产生佣金")
	private BigDecimal generateCommission;

	@ApiModelProperty(value = "获得佣金")
	private BigDecimal earnCommission;

	@ApiModelProperty(value = "名下客户累计产生佣金")
	private BigDecimal accumulatedCommission;

	@ApiModelProperty(value = "交易手续费")
	private BigDecimal handlingFee;

	@ApiModelProperty(value = "返佣钱包余额")
	private BigDecimal walletBalance;

	@ApiModelProperty(value = "未结算返佣余额")
	private BigDecimal unsettledRebateBalance;

	@ApiModelProperty(value = "客户数量")
	private Integer numberOfCustomers;

	@ApiModelProperty(value = "搜索的用户列表（无用)",hidden = true)
	private List<UsersVO> children;

	@ApiModelProperty(value = "是否有子级,true有,false没有")
	private Boolean hasChildren;

	@ApiModelProperty(value = "代理等级")
	private String levelName;


	@ApiModelProperty(value = "邮箱")
	private String email;

	@ApiModelProperty(value = "手机")
	private String phone;

	@ApiModelProperty(value = "已实现盈亏")
	private BigDecimal realizedProfitLoss;

	@ApiModelProperty(value = "绑定时间")
	private Date bindTime;

	@ApiModelProperty(value = "上级代理")
	private String topAgentName;

	@ApiModelProperty(value = "用户类型")
	private UserTypeEnum userTypeEnum;




}
