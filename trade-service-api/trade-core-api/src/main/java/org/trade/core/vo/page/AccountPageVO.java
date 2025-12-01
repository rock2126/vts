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
package org.trade.core.vo.page;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.trade.core.entity.AccountEntity;
import org.trade.core.enums.AccountFundTransfer;
import org.trade.core.enums.OrderMode;
import org.trade.core.enums.UsableAdvanceCharge;
import org.trade.core.enums.UsableStatus;
import org.trade.core.serialize.BigDecimalSerialize;

import java.math.BigDecimal;


/**
 * 交易账户 page
 *
 * @author trade
 * @since 2024-04-24
 */
@Data
@EqualsAndHashCode(callSuper = true)
@ApiModel(value = "AccountPage对象", description = "交易账户")
public class AccountPageVO extends AccountEntity {
	private static final long serialVersionUID = 1L;

	// ---------------------- 账户组信息 ----------------------
	/**
	 * 组别
	 */
	@ApiModelProperty(value = "组别")
	private String groupCode;
	/**
	 * 组名称
	 */
	@ApiModelProperty(value = "组名称")
	private String groupName;
	/**
	 * 资金划转
	 */
	@ApiModelProperty(value = "资金划转")
	private AccountFundTransfer fundTransfer;
	/**
	 * 订单模式【下单】
	 */
	@ApiModelProperty(value = "订单模式")
	private OrderMode orderMode;
	/**
	 * 启用逐仓【下单、保证金】
	 */
	@ApiModelProperty(value = "启用逐仓")
	private Boolean enableIsolated;
	/**
	 * 是否模拟
	 */
	@ApiModelProperty(value = "是否模拟")
	private Boolean isSimulate;
	/**
	 * 启用链接【账户是否可以登录】
	 */
	@ApiModelProperty(value = "启用链接")
	private Boolean enableConnect;
	/**
	 * 启用交易【下单】
	 */
	@ApiModelProperty(value = "启用交易")
	private Boolean enableTrade;
	/**
	 * 追加预付款比例
	 */
	@ApiModelProperty(value = "追加预付款比例")
	private Integer addAdvanceCharge;
	/**
	 * 强制平仓比例【平仓】
	 */
	@ApiModelProperty(value = "强制平仓比例")
	private Integer compelCloseRatio;

	// ---------------------- 用户信息 ----------------------
	/**
	 * 用户登录账户
	 */
	@ApiModelProperty(value = "用户登录账户")
	private String userAccount;
	/**
	 * 用户名称
	 */
	@ApiModelProperty(value = "用户名称")
	private String userName;
	/**
	 * 用户手机国际区号
	 */
	@ApiModelProperty(value = "用户手机国际区号")
	private String userPhoneAreaCode;
	/**
	 * 用户手机号
	 */
	@ApiModelProperty(value = "用户手机号")
	private String userPhone;
	/**
	 * 用户邮箱
	 */
	@ApiModelProperty(value = "用户邮箱")
	private String userEmail;

	// ---------------------- 统计 ----------------------

	/**
	 * 总盈亏
	 */
	@ApiModelProperty(value = "总盈亏")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal totalProfit;


	@ApiModelProperty(value = "强平后补偿后结余")
	private Boolean enableQphbcfjy;

}
