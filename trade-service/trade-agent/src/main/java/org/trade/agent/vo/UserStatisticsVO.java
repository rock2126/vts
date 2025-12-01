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

import io.swagger.annotations.ApiModelProperty;
import org.trade.agent.entity.UserStatisticsEntity;
import org.springblade.core.tool.node.INode;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.util.List;

/**
 * 用户交易统计表 视图实体类
 *
 * @author BladeX
 * @since 2025-04-09
 */
@Data
public class UserStatisticsVO{
	private static final long serialVersionUID = 1L;

	@ApiModelProperty(value = "佣金折线列表")
	private List<CommissionDataVO> commissionDataVOList;

	@ApiModelProperty(value = "钱包余额")
	private BigDecimal walletBalance;

	@ApiModelProperty(value = "合作伙伴等级")
	private AgentLevelConfigVO agentLevelConfigVO;

	@ApiModelProperty(value = "合作伙伴信息统计（多层级才有)")
	private AgentMultiLevelVO agentMultiLevelVO;

	@ApiModelProperty(value = "合作伙伴等级统计")
	private LevelConfigCountVO levelConfigCountVO;

	@ApiModelProperty(value = "邀请统计")
	private InvitationCountVO invitationCountVO;
}
