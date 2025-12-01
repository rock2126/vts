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
import java.util.Date;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import java.io.Serializable;

/**
 * 跟单用户配置 实体类
 *
 * @author BladeX
 * @since 2024-07-15
 */
@Data
@TableName("follow_follower_config")
@ApiModel(value = "FollowerConfig对象", description = "跟单用户配置")
public class FollowerConfigEntity implements Serializable {

	private static final long serialVersionUID = 1L;
	/**
	 * 主键
	 */
	@JsonSerialize(using = ToStringSerializer.class)
	@ApiModelProperty(value = "主键")
	@TableId(value = "id", type = IdType.ASSIGN_ID)
	private Long id;

	/**
	 * 跟单人Id
	 */
	@ApiModelProperty(value = "跟单人Id")
	private Long followerId;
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
	 * 跟单金额
	 */
	@ApiModelProperty(value = "跟单金额")
	private BigDecimal followAmount;
	/**
	 * 止盈比例
	 */
	@ApiModelProperty(value = "止盈比例")
	private BigDecimal profitRatio;
	/**
	 *  止损比例
	 */
	@ApiModelProperty(value = " 止损比例")
	private BigDecimal stopLossRatio;
	/**
	 * 类型：1 表示固定金额，2 表示固定比例
	 */
	@ApiModelProperty(value = "类型：1 表示固定金额，2 表示固定比例")
	private Integer type;

}
