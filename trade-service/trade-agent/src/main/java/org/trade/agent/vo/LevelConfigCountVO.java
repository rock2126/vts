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
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.trade.agent.entity.LevelConfigEntity;
import org.trade.agent.enums.EvaluationPeriodEnum;
import org.trade.agent.enums.UserTypeEnum;

import java.math.BigDecimal;
import java.util.List;

/**
 * 代理商等级配置表 视图实体类
 *
 * @author BladeX
 * @since 2025-04-09
 */
@Data
public class LevelConfigCountVO {
	private static final long serialVersionUID = 1L;


	@ApiModelProperty(value = "等级名称")
	private String levelName;

	@ApiModelProperty(value = "交易手数")
	private BigDecimal tradeVolume;

	@ApiModelProperty(value = "交易人数")
	private Integer userCount;

	@ApiModelProperty(value = "净入金")
	private BigDecimal netDeposit;

	@ApiModelProperty(value = "净值")
	private BigDecimal netValue;

	@ApiModelProperty(value = "已实现交易手数")
	private BigDecimal achievedTradeVolume;

	@ApiModelProperty(value = "已实现交易人数")
	private Integer achievedUserCount;

	@ApiModelProperty(value = "已实现净入金")
	private BigDecimal achievedNetDeposit;

	@ApiModelProperty(value = "已实现净值")
	private BigDecimal achievedNetValue;

	@ApiModelProperty(value = "统计周期剩余天数")
	private Long remainingDays;

	@ApiModelProperty(value = "总数")
	private Integer totalAchievements;

	@ApiModelProperty(value = "已实现总数")
	private Integer achievedAchievements;

	// 构造函数
	public LevelConfigCountVO() {
		this.tradeVolume = BigDecimal.ZERO;;
		this.userCount = 0;
		this.netDeposit = BigDecimal.ZERO;
		this.netValue = BigDecimal.ZERO;
		this.achievedTradeVolume = BigDecimal.ZERO;;
		this.achievedUserCount = 0;
		this.achievedNetDeposit = BigDecimal.ZERO;
		this.achievedNetValue = BigDecimal.ZERO;
		this.remainingDays = 0l;
		this.totalAchievements = 0;
		this.achievedAchievements = 0;
	}

}
