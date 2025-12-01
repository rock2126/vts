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
import org.trade.agent.entity.AgentTradeSymbolGroupEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.trade.agent.entity.AgentTradeSymbolsEntity;

import java.util.ArrayList;
import java.util.List;

/**
 * 交易品种组 视图实体类
 *
 * @author BladeX
 * @since 2025-04-09
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class AgentTradeSymbolGroupVO extends AgentTradeSymbolGroupEntity {

	@JsonSerialize(using = ToStringSerializer.class)
	@ApiModelProperty(value = "主键")
	@TableId(value = "id", type = IdType.ASSIGN_ID)
	private Long id;

	/**
	 * 父级ID
	 */
	@ApiModelProperty(value = "父级ID")
	@JsonSerialize(using = ToStringSerializer.class)
	private Long parentId;
	/**
	 * 组名称
	 */
	@ApiModelProperty(value = "组名称")
	private String groupName;
	/**
	 * 备注
	 */
	@ApiModelProperty(value = "备注")
	private String remark;

	private static final long serialVersionUID = 1L;

	@ApiModelProperty(value = "交易品种列表")
	private List<AgentTradeSymbolsEntity> symbolList;

	@ApiModelProperty(value = "子级交易品种组列表")
	private List<AgentTradeSymbolGroupVO> children=new ArrayList<>();
}
