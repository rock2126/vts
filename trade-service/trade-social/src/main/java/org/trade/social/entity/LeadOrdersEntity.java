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
package org.trade.social.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Date;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import org.trade.core.entity.OrdersEntity;
import org.trade.social.util.DateUtils;

import java.io.Serializable;

/**
 * 带单人订单 实体类
 *
 * @author BladeX
 * @since 2024-07-15
 */
@Data
@TableName("follow_lead_orders")
@Schema(description = "LeadOrders对象")
public class LeadOrdersEntity implements Serializable {

	private static final long serialVersionUID = 1L;
	/**
	 * 主键
	 */
	@JsonSerialize(using = ToStringSerializer.class)
	@Schema(description = "主键")
	@TableId(value = "id", type = IdType.ASSIGN_ID)
	private Long id;

	/**
	 * 带单人Id
	 */
	@Schema(description = "带单人Id")
	private Long leadId;
	/**
	 * 交易订单Id
	 */
	@Schema(description = "交易订单Id")
	private Long tradeOrdersId;
	@Schema(description = "交易账户Id")
	private Long tradeAccountId;
	/**
	 * 订单方向
	 */
	@Schema(description = "订单方向")
	private String buySell;
	/**
	 * 成交量
	 */
	@Schema(description = "成交量")
	private BigDecimal tradingVolume;
	/**
	 * 分润总金额
	 */
	@Schema(description = "分润总金额")
	private BigDecimal profitSharingSumAmount;
	/**
	 * 盈亏
	 */
	@Schema(description = "盈亏")
	private BigDecimal profit;

	@Schema(description = "创建时间")
	private LocalDateTime createTime;

	@Schema(description = "订单保证金")
	private BigDecimal orderMargin;

	@Schema(description = "成交方向")
	private String inOut;
	@Schema(description = "是否完结")
	private Integer completedFlag;
	@Schema(description = "完结时间")
	private LocalDateTime completedTime;
	@Schema(description = "持仓Id")
	private Long bagOrderId;


	public static Long parseBagOrderId(String bagOrderIds) {
		if (bagOrderIds == null || bagOrderIds.trim().isEmpty()) {
			return null;
		}
		String first = bagOrderIds.split(",")[0].trim();
		return first.isEmpty() ? null : Long.parseLong(first);
	}

	public static LeadOrdersEntity initBagOrder(Long leadId, OrdersEntity ordersEntity) {
		LeadOrdersEntity leadOrdersEntity = new LeadOrdersEntity();
		leadOrdersEntity.setLeadId(leadId);
		leadOrdersEntity.setTradeAccountId(ordersEntity.getTradeAccountId());
		leadOrdersEntity.setTradeOrdersId(ordersEntity.getId());
		leadOrdersEntity.setTradingVolume(ordersEntity.getTradingVolume());
		leadOrdersEntity.setOrderMargin(ordersEntity.getOrderMargin());
		leadOrdersEntity.setInOut(ordersEntity.getInOut().getCode());
		leadOrdersEntity.setCreateTime(LocalDateTime.now());
		leadOrdersEntity.setBagOrderId(parseBagOrderId(ordersEntity.getBagOrderIds()));
		leadOrdersEntity.setBuySell(ordersEntity.getBuySell().getCode());
		return leadOrdersEntity;
	}

	public static LeadOrdersEntity initOutOrder(LeadEntity leadEntity, OrdersEntity ordersEntity) {
		LeadOrdersEntity leadOrdersEntity = new LeadOrdersEntity();
		leadOrdersEntity.setLeadId(leadEntity.getId());
		leadOrdersEntity.setTradeAccountId(ordersEntity.getTradeAccountId());
		leadOrdersEntity.setTradeOrdersId(ordersEntity.getId());
		leadOrdersEntity.setTradingVolume(ordersEntity.getTradingVolume());
		leadOrdersEntity.setOrderMargin(ordersEntity.getOrderMargin());
		leadOrdersEntity.setInOut(ordersEntity.getInOut().getCode());
		leadOrdersEntity.setProfit(ordersEntity.getProfit());
		leadOrdersEntity.setCreateTime(LocalDateTime.now());
		leadOrdersEntity.setBagOrderId(parseBagOrderId(ordersEntity.getBagOrderIds()));
		leadOrdersEntity.setBuySell(ordersEntity.getBuySell().getCode());
		return leadOrdersEntity;
	}
}
