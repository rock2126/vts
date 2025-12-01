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
import org.trade.follow.constants.FollowerStatusEnum;
import org.trade.follow.vo.detail.TradeAccountVO;
import org.trade.follow.vo.save.FollowerSaveVO;

import java.io.Serializable;

/**
 * 跟单人 实体类
 *
 * @author BladeX
 * @since 2024-07-15
 */
@Data
@TableName("follow_follower")
@ApiModel(value = "Follower对象", description = "跟单人")
public class FollowerEntity implements Serializable {

	private static final long serialVersionUID = 1L;
	/**
	 * 主键
	 */
	@JsonSerialize(using = ToStringSerializer.class)
	@ApiModelProperty(value = "主键")
	@TableId(value = "id", type = IdType.ASSIGN_ID)
	private Long id;

	/**
	 * 客户端id
	 */
	@ApiModelProperty(value = "客户端id")
	private Long clientId;
	/**
	 * 带单人Id
	 */
	@ApiModelProperty(value = "带单人Id")
	private Long leadId;
	/**
	 * 跟单人账户Id
	 */
	@ApiModelProperty(value = "跟单人账户Id")
	private Long tradeAccountId;
	/**
	 * 交易分组Id
	 */
	@ApiModelProperty(value = "交易分组Id")
	private Long accountGroupId;
	@ApiModelProperty(value = "账户金额")
	private BigDecimal accountAmount;
	/**
	 * 开始跟单时间
	 */
	@ApiModelProperty(value = "开始跟单时间")
	private LocalDateTime startTime;
	/**
	 * 保证金额
	 */
	@ApiModelProperty(value = "保证金额")
	private BigDecimal guaranteedAmount;
	/**
	 * 保证金比例
	 */
	@ApiModelProperty(value = "保证金比例")
	private BigDecimal guaranteedAmountRatio;

	/**
	 * 止盈比例
	 */
	@ApiModelProperty(value = "止盈比例")
	private BigDecimal profitRatio;
	/**
	 * 止损比例
	 */
	@ApiModelProperty(value = " 止损比例")
	private BigDecimal stopLossRatio;
	/**
	 * 类型：10 表示固定金额，20 表示固定比例
	 */
	@ApiModelProperty(value = "类型：10 表示固定金额，20 表示固定比例")
	private String type;
	/**
	 * 结束跟单时间
	 */
	@ApiModelProperty(value = "结束跟单时间")
	private LocalDateTime endTime;

	/**
	 * 状态：10=进行中  20=已结束
	 */
	@ApiModelProperty(value = "状态：10=进行中  20=已结束")
	private String status;

	/**
	 * 创建时间
	 */
	@ApiModelProperty(value = "创建时间")
	private LocalDateTime createTime;
	/**
	 * 更新时间
	 */
	@ApiModelProperty(value = "更新时间")
	private LocalDateTime updateTime;


	public static FollowerEntity init(FollowerSaveVO vo, TradeAccountVO tradeAccount) {
		FollowerEntity follower = new FollowerEntity();
		follower.setAccountGroupId(vo.getAccountGroupId());
		follower.setTradeAccountId(vo.getAccountId());
		follower.setClientId(vo.getClientId());
		follower.setGuaranteedAmount(vo.getGuaranteedAmount());
		follower.setGuaranteedAmountRatio(vo.getGuaranteedAmountRatio());
		follower.setProfitRatio(vo.getProfitRatio());
		follower.setStatus(FollowerStatusEnum.IN_PROGRESS.getValue());
		follower.setType(vo.getType());
		follower.setStopLossRatio(vo.getStopLossRatio());
		follower.setUpdateTime(LocalDateTime.now());
		follower.setCreateTime(LocalDateTime.now());
		follower.setAccountAmount(tradeAccount.getMoney());
		follower.setLeadId(vo.getLeadId());
		follower.setStartTime(LocalDateTime.now());
		return follower;
	}

	public static FollowerEntity editConfig(FollowerSaveVO vo) {
		FollowerEntity follower = new FollowerEntity();
		follower.setGuaranteedAmount(vo.getGuaranteedAmount());
		follower.setGuaranteedAmountRatio(vo.getGuaranteedAmountRatio());
		follower.setProfitRatio(vo.getProfitRatio());
		follower.setStopLossRatio(vo.getStopLossRatio());
		follower.setStatus(FollowerStatusEnum.IN_PROGRESS.getValue());
		follower.setStartTime(LocalDateTime.now());
		follower.setEndTime(null);
		follower.setType(vo.getType());
		follower.setUpdateTime(LocalDateTime.now());
		return follower;
	}

}
