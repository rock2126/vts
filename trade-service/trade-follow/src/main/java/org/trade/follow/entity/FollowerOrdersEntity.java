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

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.trade.core.entity.OrdersEntity;
import org.trade.core.enums.TradeDirection;
import org.trade.core.enums.TradeType;
import org.trade.follow.constants.FollowerOrderStatusEnum;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 跟单人订单 实体类
 *
 * @author BladeX
 * @since 2024-07-15
 */
@Data
@TableName("follow_follower_orders")
@ApiModel(value = "FollowerOrders对象", description = "跟单人订单")
public class FollowerOrdersEntity implements Serializable {

	private static final long serialVersionUID = 1L;
	/**
	 * 主键
	 */
	@JsonSerialize(using = ToStringSerializer.class)
	@ApiModelProperty(value = "主键")
	@TableId(value = "id", type = IdType.ASSIGN_ID)
	private Long id;

	/**
	 * 带单人订单Id
	 */
	@ApiModelProperty(value = "带单人订单Id")
	private Long leadOrderId;
	/**
	 * 跟单人Id
	 */
	@ApiModelProperty(value = "跟单人Id")
	private Long followerId;

	@ApiModelProperty(value = "跟单人交易账户Id")
	private Long tradeAccountId;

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
	 * 持仓单id
	 */
	@ApiModelProperty(value = "持仓单id")
	private Long bagOrderId;
	/**
	 * 分润金额
	 */
	@ApiModelProperty(value = "分润金额")
	private BigDecimal profitSharingAmount;
	/**
	 * 分润时间
	 */
	@ApiModelProperty(value = "分润时间")
	private LocalDateTime profitSharingTime;
	/**
	 * 盈亏
	 */
	@ApiModelProperty(value = "盈亏")
	private BigDecimal profit;
	@ApiModelProperty(value = "创建时间")
	private LocalDateTime createTime;
	@ApiModelProperty(value = "更新时间")
	private LocalDateTime updateTime;
	@ApiModelProperty(value = "订单保证金")
	private BigDecimal orderMargin;
	@ApiModelProperty(value = "成交方向")
	private String inOut;
	@ApiModelProperty(value = "跟单状态")
	private String status;


	public LocalDate getProfitSharingDate() {
		return getProfitSharingTime().toLocalDate();
	}

	public static FollowerOrdersEntity initBagOrder(LeadOrdersEntity leadOrdersEntity, FollowerEntity followerEntity,  Long tradeOrdersId) {
		FollowerOrdersEntity followerOrdersEntity = new FollowerOrdersEntity();
		followerOrdersEntity.setTradeAccountId(leadOrdersEntity.getTradeAccountId());
		followerOrdersEntity.setFollowerId(followerEntity.getId());
		followerOrdersEntity.setLeadId(followerEntity.getLeadId());
		followerOrdersEntity.setInOut(leadOrdersEntity.getInOut());
		followerOrdersEntity.setTradeOrdersId(tradeOrdersId);
		followerOrdersEntity.setLeadOrderId(leadOrdersEntity.getId());

		followerOrdersEntity.setBuySell(leadOrdersEntity.getBuySell());
		followerOrdersEntity.setCreateTime(LocalDateTime.now());
		followerOrdersEntity.setUpdateTime(LocalDateTime.now());

		followerOrdersEntity.setStatus(tradeOrdersId == null ? FollowerOrderStatusEnum.FAIL.getValue() : FollowerOrderStatusEnum.IN_PROGRESS.getValue());
		return followerOrdersEntity;
	}

	public static FollowerOrdersEntity editBagOrder(OrdersEntity ordersEntity) {
		FollowerOrdersEntity followerOrdersEntity = new FollowerOrdersEntity();
		followerOrdersEntity.setTradingVolume(ordersEntity.getTradingVolume());
		followerOrdersEntity.setOrderMargin(ordersEntity.getOrderMargin());
		followerOrdersEntity.setStatus(FollowerOrderStatusEnum.COMPLETED.getValue());
		return followerOrdersEntity;
	}


	public static FollowerOrdersEntity initOutOrder(OrdersEntity leadOutOrder, FollowerOrdersEntity inFollowerOrdersEntity,  Long tradeOrdersId) {
		FollowerOrdersEntity followerOrdersEntity = new FollowerOrdersEntity();
		followerOrdersEntity.setTradeAccountId(inFollowerOrdersEntity.getTradeAccountId());
		followerOrdersEntity.setLeadOrderId(leadOutOrder.getId());
		followerOrdersEntity.setFollowerId(inFollowerOrdersEntity.getFollowerId());
		followerOrdersEntity.setLeadId(inFollowerOrdersEntity.getLeadId());
		followerOrdersEntity.setBagOrderId(inFollowerOrdersEntity.getBagOrderId());
		followerOrdersEntity.setTradeOrdersId(tradeOrdersId);
		followerOrdersEntity.setBuySell(leadOutOrder.getBuySell().getCode());
		followerOrdersEntity.setCreateTime(LocalDateTime.now());
		followerOrdersEntity.setUpdateTime(LocalDateTime.now());
		followerOrdersEntity.setInOut(leadOutOrder.getInOut().getCode());
		return followerOrdersEntity;
	}

	public static FollowerOrdersEntity initOutOrder(OrdersEntity ordersEntity, FollowerEntity followerEntity) {
		FollowerOrdersEntity followerOrdersEntity = new FollowerOrdersEntity();
		followerOrdersEntity.setTradeAccountId(followerEntity.getTradeAccountId());
		followerOrdersEntity.setFollowerId(followerEntity.getId());
		followerOrdersEntity.setLeadId(followerEntity.getLeadId());
		followerOrdersEntity.setTradeOrdersId(ordersEntity.getId());
		followerOrdersEntity.setBagOrderId(Long.decode(ordersEntity.getBagOrderIds()));
		followerOrdersEntity.setBuySell(ordersEntity.getBuySell().getCode());
		followerOrdersEntity.setCreateTime(LocalDateTime.now());
		followerOrdersEntity.setUpdateTime(LocalDateTime.now());
		followerOrdersEntity.setOrderMargin(ordersEntity.getOrderMargin());
		followerOrdersEntity.setInOut(ordersEntity.getInOut().getCode());
		followerOrdersEntity.setProfit(ordersEntity.getProfit());
		return followerOrdersEntity;
	}

	public static FollowerOrdersEntity editOutOrder(BigDecimal profitSharingSumAmount) {
		FollowerOrdersEntity followerOrdersEntity = new FollowerOrdersEntity();
		followerOrdersEntity.setProfitSharingAmount(profitSharingSumAmount);
		followerOrdersEntity.setProfitSharingTime(LocalDateTime.now());
		return followerOrdersEntity;
	}
}
