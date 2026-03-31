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
	@Schema(description = "交易手数")
	private BigDecimal tradeVolume;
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

	@Schema(description = "入金")
	private BigDecimal deposit;

	@Schema(description = "出金")
	private BigDecimal withdrawal;

	@Schema(description = "产生佣金")
	private BigDecimal generateCommission;

	@Schema(description = "获得佣金")
	private BigDecimal earnCommission;

	@Schema(description = "名下客户累计产生佣金")
	private BigDecimal accumulatedCommission;

	@Schema(description = "交易手续费")
	private BigDecimal handlingFee;

	@Schema(description = "返佣钱包余额")
	private BigDecimal walletBalance;

	@Schema(description = "未结算返佣余额")
	private BigDecimal unsettledRebateBalance;

	@Schema(description = "客户数量")
	private Integer numberOfCustomers;

	@Schema(description = "搜索的用户列表（无用)",hidden = true)
	private List<UsersVO> children;

	@Schema(description = "是否有子级,true有,false没有")
	private Boolean hasChildren;

	@Schema(description = "代理等级")
	private String levelName;


	@Schema(description = "邮箱")
	private String email;

	@Schema(description = "手机")
	private String phone;

	@Schema(description = "已实现盈亏")
	private BigDecimal realizedProfitLoss;

	@Schema(description = "绑定时间")
	private Date bindTime;

	@Schema(description = "上级代理")
	private String topAgentName;

	@Schema(description = "用户类型")
	private UserTypeEnum userTypeEnum;




}
