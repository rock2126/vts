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
package org.trade.activity.dto;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.trade.activity.vo.SymbolGroupVO;

import java.math.BigDecimal;
import java.util.List;


@Data
public class FirstDepositConfigDTO {
	private static final long serialVersionUID = 1L;


	@JsonSerialize(using = ToStringSerializer.class)
	@ApiModelProperty(value = "主键")
	@TableId(value = "id", type = IdType.ASSIGN_ID)
	private Long id;

	@ApiModelProperty(value = "活动开关")
	private Boolean activitySwitch;

	@ApiModelProperty(value = "活动名称")
	private String activityName;

	@ApiModelProperty(value = "活动时长(天)")
	private Integer activityDuration;

	@ApiModelProperty(value = "充值最低触发金额")
	private BigDecimal minRechargeAmount;

	@ApiModelProperty(value = "赠送奖励额度百分比")
	private BigDecimal rewardPercentage;

	@ApiModelProperty(value = "包含品种类别及每手赠送金额的JSON数据")
	private List<SymbolGroupVO> varietyRewards;

}
