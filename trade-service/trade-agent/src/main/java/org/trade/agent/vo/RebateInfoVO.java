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
import lombok.EqualsAndHashCode;
import org.trade.agent.entity.LevelConfigEntity;
import org.trade.agent.enums.EvaluationPeriodEnum;
import org.trade.agent.enums.LevelTypeEnum;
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
public class RebateInfoVO{
	private static final long serialVersionUID = 1L;

	@Schema(description = "交易手数值")
	private BigDecimal tradeVolume;


	@Schema(description = "交易人数")
	private Integer userCount;

	@Schema(description = "净入金值")
	private BigDecimal netDeposit;


	@Schema(description = "净值")
	private BigDecimal netValue;

	@Schema(description = "序号")
	private Integer levelIndex;

	/**
	 * 等级评估周期（0-每月；1-每半年；2-每季度；3-累计）
	 */
	@Schema(description = "等级评估周期（MONTHLY-每月；SEMIANNUALLY-每半年；QUARTERLY-每季度；CUMULATIVE-累计）")
	private EvaluationPeriodEnum evaluationPeriod;

	@Schema(description = "用户类型(USER普通用户,AGENT代理商)")
	private UserTypeEnum userType;

	@Schema(description = "等级名称")
	private String levelName;

	@Schema(description = "等级ID")
	@JsonSerialize(using = ToStringSerializer.class)
	private Long levelId;

	@Schema(description = "已实现交易手数")
	private Integer achievedTradeVolume;

	@Schema(description = "已实现交易人数")
	private Integer achievedUserCount;

	@Schema(description = "已实现净入金")
	private BigDecimal achievedNetDeposit;

	@Schema(description = "已实现净值")
	private BigDecimal achievedNetValue;

	@Schema(description = "等级模式返佣配置列表")
	private List<RebateConfigVO> rebateConfigVOList;

	@Schema(description = "多层级模式列表")
	private List<MultiLevelConfigVO> multiLevelConfigVOList;

	@Schema(description = "代理商等级模式")
	private LevelTypeEnum levelMode;


}
