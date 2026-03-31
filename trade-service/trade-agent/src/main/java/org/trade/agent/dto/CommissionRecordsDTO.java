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
package org.trade.agent.dto;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.v3.oas.annotations.media.Schema;
import org.springframework.format.annotation.DateTimeFormat;
import org.trade.agent.entity.CommissionRecordsEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.trade.agent.enums.*;

import java.util.Date;
import java.util.List;

/**
 * 代理商返佣记录表 数据传输对象实体类
 *
 * @author BladeX
 * @since 2025-04-09
 */
@Data
public class CommissionRecordsDTO{
	private static final long serialVersionUID = 1L;

	@Schema(description = "开始时间")
	private String settlementStartTime;

	@Schema(description = "结束时间")
	private String settlementEndTime;

	@Schema(description = "奖劢方式（FIXED_AMOUNT-固定金额；NET_DEPOSIT_PERCENTAGE-净入金百分比；FEE_PERCENTAGE-手续费百分比；PROFIT_LOSS_PERCENTAGE-盈亏百分比）")
	private RebateTypeEnum rebateType;

	@Schema(description = "结算状态（UNSETTLED-未结算；SETTLED-已结算）")
	private SettlementStatusEnum settlementStatus;

	@Schema(description = "开仓时间")
	private String openTime;

	@Schema(description = "订单生成时间")
	private String orderTime;

	@Schema(description = "交易品种")
	private String symbol;

	@Schema(description = "来源", hidden = true)
	private SourceEnum sourceType;

	@Schema(description = "用户ID", hidden = true)
	private List<Long> userIds;

	@Schema(description = "用户ID列表", hidden = true)
	private List<Long> userIdList;

	@Schema(description = "平仓时间")
	private String closeTime;

	@Schema(description = "代理商ID",hidden = true)
	private Long agentId;

	@Schema(description = "代理商ID",hidden = true)
	private Long userId;


	@Schema(description = "用户UID")
	private String userUid;

	@Schema(description = "姓名")
	private String userName;

	@JsonSerialize(using = ToStringSerializer.class)
	@Schema(description = "交易账户ID", requiredMode = Schema.RequiredMode.REQUIRED)
	private Long tradeAccountId;

	@Schema(description = "代理商等级模式")
	private LevelTypeEnum levelMode;

	@Schema(description = "跳传类型GC为产生佣金跳传，CR为返佣记录,CL名下客户，其它默认不填")
	private JumpEnum jumpType;

	@Schema(description = "账户组名称")
	private String accountGroupName;

}
