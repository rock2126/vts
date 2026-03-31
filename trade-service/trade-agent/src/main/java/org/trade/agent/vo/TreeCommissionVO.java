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

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import org.trade.agent.enums.RebateTypeEnum;
import org.trade.agent.enums.TradeDirectionEnum;
import org.trade.agent.enums.UserTypeEnum;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 代理商用户 视图实体类
 *
 * @author BladeX
 * @since 2025-04-09
 */
@Data
public class TreeCommissionVO {

	/**
	 *
	 */
	@Schema(description = "代理商ID")
	@JsonSerialize(using = ToStringSerializer.class)
	private Long agentId;
	/**
	 * 客户姓名
	 */
	@Schema(description = "客户姓名")
	private String userName;
	/**
	 * 客户UID
	 */
	@Schema(description = "客户UID")
	private String userUid;
	/**
	 * 订单号
	 */
	@Schema(description = "订单号")
	private String orderNo;
	/**
	 * 交易账户
	 */
	@Schema(description = "交易账户")
	@JsonSerialize(using = ToStringSerializer.class)
	private Long tradeAccountId;

	/**
	 * 交易品种
	 */
	@Schema(description = "交易品种")
	private String symbol;
	/**
	 * 交易方向（0-买入；1-卖出）
	 */
	@Schema(description = "交易方向（BUY-买入；SELL-卖出）")
	private TradeDirectionEnum tradeDirection;
	/**
	 * 交易手数
	 */
	@Schema(description = "交易手数")
	private BigDecimal tradeVolume;

	/**
	 * 交易手续费
	 */
	@Schema(description = "交易手续费")
	private BigDecimal handlingFee;
	/**
	 * 已实现盈亏
	 */
	@Schema(description = "已实现盈亏")
	private BigDecimal realizedProfitLoss;

	@Schema(description = "净入金")
	private BigDecimal netDeposit;
	/**
	 * 获得返佣客户
	 */
	@Schema(description = "获得返佣客户")
	private String rebateCustomer;
	/**
	 * 返佣佣金
	 */
	@Schema(description = "返佣佣金")
	private BigDecimal rebateCommission;
	/**
	 * 奖励方式（0-固定金额；1-点差百分比；2-盈亏百分比；3-净入金百分比）
	 */
	@Schema(description = "奖劢方式（FIXED_AMOUNT-固定金额；NET_DEPOSIT_PERCENTAGE-净入金百分比；FEE_PERCENTAGE-手续费百分比；PROFIT_LOSS_PERCENTAGE-盈亏百分比）")
	private RebateTypeEnum rebateType;
	/**
	 * 开仓时间
	 */
	@Schema(description = "开仓时间")
	private Date openTime;
	/**
	 * 平仓时间
	 */
	@Schema(description = "平仓时间")
	private Date closeTime;
	/**
	 * 结算时间
	 */
	@Schema(description = "结算时间")
	private Date settlementTime;

	@Schema(description = "返佣层级模式 (single,multiple)")
	private String levelMode;


}
