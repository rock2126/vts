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

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import org.springblade.common.serialize.BigDecimalSerialize;

import java.io.Serializable;

/**
 * 带单人 实体类
 *
 * @author BladeX
 * @since 2024-07-15
 */
@Data
@TableName("follow_lead")
@ApiModel(value = "Lead对象", description = "带单人")
public class LeadEntity implements Serializable {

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
	@JsonSerialize(using = ToStringSerializer.class)
	private Long clientId;
	/**
	 * 交易账户组Id
	 */
	@ApiModelProperty(value = "交易账户组Id")
	@JsonSerialize(using = ToStringSerializer.class)
	private Long accountGroupId;
	/**
	 * 交易账户组名称
	 */
	@ApiModelProperty(value = "交易账户组名称")
	private String accountGroupName;

	/**
	 * 交易账户Id
	 */
	@ApiModelProperty(value = "交易账户Id")
	@JsonSerialize(using = ToStringSerializer.class)
	private Long tradeAccountId;
	/**
	 * 项目名称
	 */
	@ApiModelProperty(value = "项目名称")
	private String projectName;
	/**
	 * 描述
	 */
	@ApiModelProperty(value = "描述")
	private String projectDesc;
	/**
	 * 合约证明
	 */
	@ApiModelProperty(value = "合约证明")
	private String contractProof;
	/**
	 * 头像
	 */
	@ApiModelProperty(value = "头像")
	private String imageUrl;
	/**
	 * 审核状态：0待审核  1=已审核 2=审核拒绝
	 */
	@ApiModelProperty(value = "审核状态：0待审核  1=已审核 2=审核拒绝")
	private Integer auditStatus;
	@ApiModelProperty(value = "审核原因")
	private String auditReason;
	/**
	 * 利润分成比例
	 */
	@ApiModelProperty(value = "利润分成比例")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal profitSharingRatio;
	/**
	 * 标签
	 */
	@ApiModelProperty(value = "标签")
	private String tags;
	/**
	 * 资产要求
	 */
	@ApiModelProperty(value = "资产要求")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal assetRequirement;
	/**
	 * 最大支持人数
	 */
	@ApiModelProperty(value = "最大支持人数")
	private Integer maxSupportCount;
	/**
	 * 资产规模
	 */
	@ApiModelProperty(value = "资产规模")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal assetScale;
	/**
	 * 是否开启带单：1=开启 0=关闭
	 */
	@ApiModelProperty(value = "是否开启带单：1=开启 0=关闭")
	private Integer openFlag;
	/**
	 * 利润分成比例限制
	 */
	@ApiModelProperty(value = "利润分成比例限制")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal profitSharingRatioLimit;
	/**
	 * 最大支持人数限制
	 */
	@ApiModelProperty(value = "最大支持人数限制")
	private Integer maxSupportCountLimit;
	/**
	 * 资产要求限制
	 */
	@ApiModelProperty(value = "资产要求限制")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal assetRequirementLimit;
	/**
	 * 资产规模限制
	 */
	@ApiModelProperty(value = "资产规模限制")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal assetScaleLimit;


	@ApiModelProperty(value = "是否被禁用")
	private Integer enabledFlag;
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

}
