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
package org.trade.payment.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.springblade.core.mp.base.BaseEntity;
import org.springblade.core.tenant.mp.TenantEntity;
import org.trade.payment.enums.ChanelPaymentTypeEnum;
import org.trade.payment.enums.ChannelStatusEnum;
import org.trade.payment.enums.CollectionTypeEnum;
import org.trade.payment.enums.FundsTypeTypeEnum;

import jakarta.validation.constraints.NotBlank;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 渠道管理配置表 实体类
 *
 * @author sam
 * @since 2024-12-10
 */
@Data
@TableName("payment_channel_config")
@Schema(description = "ChannelConfig对象")
public class ChannelConfigEntity implements Serializable {

	@JsonSerialize(using = ToStringSerializer.class)
	@Schema(description = "主键")
	@TableId(value = "id", type = IdType.ASSIGN_ID)
	private Long id;

	@Schema(description = "资金类型")
	private FundsTypeTypeEnum fundsType;

	@Schema(description = "渠道通道编号")
	private String channelNo;

	@Schema(description = "渠道名称")
	private String channelName;

	@Schema(description = "渠道汇率")
	private BigDecimal channelExchangeRate;

	@Schema(description = "支付类型")
	private ChanelPaymentTypeEnum paymentType;


	@Schema(description = "汇率ID")
	@JsonSerialize(using = ToStringSerializer.class)
	private Long exchangeRateId;

	@Schema(description = "支付通道编号值")
	private String channelNoValue;


	@Schema(description = "渠道类型")
	private String channelType;


	@Schema(description = "渠道交易类型")
	private CollectionTypeEnum collectionType;


	@Schema(description = "通道名称")
	private String channelRevealName;
	/**
	 * 出入金币种
	 */
	@Schema(description = "出入金币种")
	private String symbol;
	/**
	 * 基准货币
	 */
	@Schema(description = "平台基准货币")
	private String baseCurrency;

	@Schema(description = "渠道结算结准货币")
	private String channelSettlementCurrency;
	/**
	 * 渠道排序
	 */
	@Schema(description = "渠道排序")
	private Short channelSort;
	/**
	 * 渠道单笔固定手续费
	 */
	@Schema(description = "渠道单笔固定手续费")
	@TableField(updateStrategy = FieldStrategy.ALWAYS)
	private BigDecimal channelSingleFixedFee;
	/**
	 * 渠道交易百分比手续费
	 */
	@Schema(description = "渠道交易百分比手续费")
	@TableField(updateStrategy = FieldStrategy.ALWAYS)
	private BigDecimal channelTradePercentageFee;


	@NotBlank(message = "{param.not_null}")
	@Schema(description = "渠道图标URL地址", requiredMode = Schema.RequiredMode.REQUIRED)
	private String channelIcon;

	/**
	 * 客户单笔最低手续费
	 */
	@Schema(description = "客户单笔最低手续费")
	@TableField(updateStrategy = FieldStrategy.ALWAYS)
	private BigDecimal userSingleLeastFee;
	/**
	 *
	 */
	@Schema(description = "客户单笔固定手续费")
	@TableField(updateStrategy = FieldStrategy.ALWAYS)
	private BigDecimal userSingleFixedFee;
	/**
	 * 客户交易百分比手续费
	 */
	@Schema(description = "客户交易百分比手续费")
	@TableField(updateStrategy = FieldStrategy.ALWAYS)
	private BigDecimal userTradePercentageFee;


	@Schema(description = "汇差收取百分比")
	@TableField(updateStrategy = FieldStrategy.ALWAYS)
	private BigDecimal userExchangeDifferencePercentage;


	/**
	 * 交易单笔最低手续费
	 */
	@Schema(description = "交易单笔最低手续费")
	@TableField(updateStrategy = FieldStrategy.ALWAYS)
	private BigDecimal channelSingleLeastFee;

	/**
	 * 单笔入金限制起始金额
	 */
	@Schema(description = "单笔入金限制起始金额 ")
	private BigDecimal singleAmountMin;
	/**
	 * 单笔入金限制最大金额
	 */
	@Schema(description = "单笔入金限制最大金额 ")
	private BigDecimal singleAmountMax;
	/**
	 * 备注
	 */
	@Schema(description = "备注")
	private String remark;

	@Schema(description = "须知")
	private String notice;

	@Schema(description = "说明")
	private String explanation;

	/**
	 * 创建时间
	 */
	@Schema(description = "创建时间")
	private Date createTime;


	/**
	 * 更新时间
	 */
	@Schema(description = "更新时间")
	private Date updateTime;


	/**
	 * 是否删除
	 */
	@JsonIgnore
	@Schema(description = "是否删除")
	private Boolean isDeleted;

	@Schema(description = "渠道商户号")
	private String channelMenchantNo;

	@Schema(description = "渠道秘钥")
	private String channelApiKey;

	@Schema(description = "渠道网关")
	private String channelApiUrl;

	@Schema(description = "Cregis Token ID（从项目支持币种接口获取）")
	private String channelTokenId;

	@Schema(description = "开关状态")
	private ChannelStatusEnum status;


	public ChannelConfigEntity() {
		this.userTradePercentageFee = BigDecimal.ZERO;
		this.userSingleFixedFee = BigDecimal.ZERO;
		this.userSingleLeastFee = BigDecimal.ZERO;
		this.channelSingleFixedFee = BigDecimal.ZERO;
		this.channelSingleLeastFee = BigDecimal.ZERO;
		this.channelTradePercentageFee = BigDecimal.ZERO;
		this.userExchangeDifferencePercentage=BigDecimal.ZERO;
	}

}
