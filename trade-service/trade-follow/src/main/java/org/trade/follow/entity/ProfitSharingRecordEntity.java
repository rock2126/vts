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
import org.trade.follow.constants.ProfitSharingRecordStatusEnum;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 分润表 实体类
 *
 * @author BladeX
 * @since 2024-07-15
 */
@Data
@TableName("follow_profit_sharing_record")
@ApiModel(value = "ProfitSharingRecord对象", description = "分润表")
public class ProfitSharingRecordEntity implements Serializable {

	private static final long serialVersionUID = 1L;
	/**
	 * 主键
	 */
	@JsonSerialize(using = ToStringSerializer.class)
	@ApiModelProperty(value = "主键")
	@TableId(value = "id", type = IdType.ASSIGN_ID)
	private Long id;

	/**
	 * 跟单人订单Id
	 */
	@ApiModelProperty(value = "跟单人订单Id")
	private Long followerOrderId;
	/**
	 * 跟单人Id
	 */
	@ApiModelProperty(value = "跟单人Id")
	private Long followerId;
	/**
	 * 带单人订单Id
	 */
	@ApiModelProperty(value = "带单人订单Id")
	private Long leadOrderId;
	/**
	 * 带单人
	 */
	@ApiModelProperty(value = "带单人")
	private Long leadId;
	@ApiModelProperty(value = "分润金额")
	private BigDecimal profitSharingAmount;

	@ApiModelProperty(value = "状态：1=成功 2=失败")
	private Integer status;
	@ApiModelProperty(value = "创建时间")
	private LocalDateTime createTime;


	public static ProfitSharingRecordEntity init(FollowerOrdersEntity followerOrdersEntity, ProfitSharingRecordStatusEnum sharingRecordStatusEnum) {
		if (followerOrdersEntity == null) {
			return null;
		}
		ProfitSharingRecordEntity profitSharingRecordEntity = new ProfitSharingRecordEntity();
		profitSharingRecordEntity.setId(followerOrdersEntity.getId());
		profitSharingRecordEntity.setLeadOrderId(followerOrdersEntity.getLeadOrderId());
		profitSharingRecordEntity.setFollowerId(followerOrdersEntity.getFollowerId());
		profitSharingRecordEntity.setLeadId(followerOrdersEntity.getLeadId());
		profitSharingRecordEntity.setProfitSharingAmount(followerOrdersEntity.getProfitSharingAmount());
		profitSharingRecordEntity.setCreateTime(followerOrdersEntity.getCreateTime());
		profitSharingRecordEntity.setStatus(sharingRecordStatusEnum.getValue());
		return profitSharingRecordEntity;
	}


}
