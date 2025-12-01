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
package org.trade.follow.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Date;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import org.trade.core.entity.OrdersEntity;
import org.trade.follow.util.DateUtils;

import java.io.Serializable;

/**
 * 带单人订单 实体类
 *
 * @author BladeX
 * @since 2024-07-15
 */
@Data
@TableName("follow_lead_orders")
@ApiModel(value = "LeadOrders对象", description = "带单人订单")
public class LeadOrdersEntity implements Serializable {

	private static final long serialVersionUID = 1L;
	/**
	 * 主键
	 */
	@JsonSerialize(using = ToStringSerializer.class)
	@ApiModelProperty(value = "主键")
	@TableId(value = "id", type = IdType.ASSIGN_ID)
	private Long id;

	/**
	 * 带单人Id
	 */
	@ApiModelProperty(value = "带单人Id")
	private Long leadId;
	/**
	 * 交易订单Id
	 */
	@ApiModelProperty(value = "交易订单Id")
	private Long tradeOrdersId;
	@ApiModelProperty(value = "交易账户Id")
	private Long tradeAccountId;
	/**
	 * 订单方向
	 */
	@ApiModelProperty(value = "订单方向")
	private String buySell;
	/**
	 * 成交量
	 */
	@ApiModelProperty(value = "成交量")
	private BigDecimal tradingVolume;
	/**
	 * 分润总金额
	 */
	@ApiModelProperty(value = "分润总金额")
	private BigDecimal profitSharingSumAmount;
	/**
	 * 盈亏
	 */
	@ApiModelProperty(value = "盈亏")
	private BigDecimal profit;

	@ApiModelProperty(value = "创建时间")
	private LocalDateTime createTime;

	@ApiModelProperty(value = "订单保证金")
	private BigDecimal orderMargin;

	@ApiModelProperty(value = "成交方向")
	private String inOut;
	@ApiModelProperty(value = "是否完结")
	private Integer completedFlag;
	@ApiModelProperty(value = "完结时间")
	private LocalDateTime completedTime;
	@ApiModelProperty(value = "持仓Id")
	private Long bagOrderId;


	public static LeadOrdersEntity initBagOrder(Long leadId, OrdersEntity ordersEntity) {
		LeadOrdersEntity leadOrdersEntity = new LeadOrdersEntity();
		leadOrdersEntity.setLeadId(leadId);
		leadOrdersEntity.setTradeAccountId(ordersEntity.getTradeAccountId());
		leadOrdersEntity.setTradeOrdersId(ordersEntity.getId());
		leadOrdersEntity.setTradingVolume(ordersEntity.getTradingVolume());
		leadOrdersEntity.setOrderMargin(ordersEntity.getOrderMargin());
		leadOrdersEntity.setInOut(ordersEntity.getInOut().getCode());
		leadOrdersEntity.setCreateTime(LocalDateTime.now());
		leadOrdersEntity.setBagOrderId(Long.decode(ordersEntity.getBagOrderIds()));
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
		leadOrdersEntity.setBuySell(ordersEntity.getBuySell().getCode());
		return leadOrdersEntity;
	}
}
