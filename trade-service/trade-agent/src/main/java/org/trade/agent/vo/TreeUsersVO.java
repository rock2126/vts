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

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.trade.agent.entity.UsersEntity;
import org.trade.agent.enums.UserTypeEnum;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * 代理商用户 视图实体类
 *
 * @author BladeX
 * @since 2025-04-09
 */
@Data
public class TreeUsersVO{

	@JsonSerialize(using = ToStringSerializer.class)
	@Schema(description = "主键")
	@TableId(value = "id", type = IdType.ASSIGN_ID)
	private Long id;
	/**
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

	@Schema(description = "名下客户累计产生佣金")
	private BigDecimal accumulatedCommission;

	@Schema(description = "交易手续费")
	private BigDecimal handlingFee;

	@Schema(description = "钱包余额")
	private BigDecimal walletBalance;

	@Schema(description = "未返佣余额")
	private BigDecimal unsettledRebateBalance;

	@Schema(description = "客户数量")
	private Long numberOfCustomers;


	/**
	 * 用户类型(1普通用户，2代理商)
	 */
	@Schema(description = "用户类型(1普通用户，2代理商)")
	private UserTypeEnum userType;
	/**
	 * 所属代理商ID
	 */
	@Schema(description = "所属代理商ID")
	@JsonSerialize(using = ToStringSerializer.class)
	private Long agentId;
	/**
	 * 账号
	 */
	@Schema(description = "账号")
	private String userUid;
	/**
	 * 密码
	 */
	@Schema(description = "密码")
	private String password;
	/**
	 * 姓名
	 */
	@Schema(description = "姓名")
	private String userName;

	@Schema(description = "上级代理")
	private String topAgentName;

	@Schema(description = "已实现盈亏")
	private BigDecimal realizedProfitLoss;
	/**
	 * 邮箱
	 */
	@Schema(description = "邮箱")
	private String email;
	/**
	 * 手机号码区域代码
	 */
	@Schema(description = "手机号码区域代码")
	private String phoneAreaCode;
	/**
	 * 手机
	 */
	@Schema(description = "手机")
	private String phone;
	/**
	 * 钱包余额
	 */
	@Schema(description = "钱包余额")
	private Long money;

	@Schema(description = "备注")
	private String remark;

	@Schema(description = "搜索的用户列表")
	private List<TreeUsersVO> children;


}
