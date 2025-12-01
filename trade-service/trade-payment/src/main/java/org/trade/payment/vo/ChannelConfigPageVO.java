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
package org.trade.payment.vo;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.trade.payment.entity.ChannelConfigEntity;
import org.trade.payment.enums.ChannelStatusEnum;
import org.trade.payment.enums.CollectionTypeEnum;

import javax.validation.constraints.NotBlank;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 渠道管理配置表 视图实体类
 *
 * @author sam
 * @since 2024-12-10
 */
@Data
public class ChannelConfigPageVO{
	@ApiModelProperty(value = "主键")
	@JsonSerialize(using = ToStringSerializer.class)
	private Long id;

	@ApiModelProperty(value = "资金类型（1入金2出金)")
	private Integer fundsType;


	@ApiModelProperty(value = "渠道汇率")
	private BigDecimal channelExchangeRate;


	@ApiModelProperty(value = "汇率ID")
	@JsonSerialize(using = ToStringSerializer.class)
	private Long exchangeRateId;

	/**
	 * 支付通道编号
	 */
	@ApiModelProperty(value = "支付通道编号")
	private String channelNo;

	@ApiModelProperty(value = "支付通道编号值")
	private String channelNoValue;
	/**
	 * 渠道名称
	 */
	@ApiModelProperty(value = "支付渠道名称")
	private String channelName;

	@ApiModelProperty(value = "渠道类型")
	private String channelType;
	/**
	 * 渠道交易类型（1表示充提币模式，2表示订单模式）
	 */
	@ApiModelProperty(value = "渠道交易类型")
	private CollectionTypeEnum collectionType;


	@ApiModelProperty(value = "渠道名称展示字段")
	private String channelRevealName;
	/**
	 * 出入金币种
	 */
	@ApiModelProperty(value = "出入金币种")
	private String symbol;
	/**
	 * 基准货币
	 */
	@ApiModelProperty(value = "平台基准货币")
	private String baseCurrency;

	@ApiModelProperty(value = "渠道结算结准货币")
	private String channelSettlementCurrency;
	/**
	 * 渠道排序
	 */
	@ApiModelProperty(value = "渠道排序")
	private Short channelSort;
	/**
	 * 渠道单笔固定手续费
	 */
	@ApiModelProperty(value = "渠道单笔固定手续费")
	private BigDecimal channelSingleFixedFee;
	/**
	 * 渠道交易百分比手续费
	 */
	@ApiModelProperty(value = "渠道交易百分比手续费")
	private BigDecimal channelTradePercentageFee;



	@NotBlank(message = "{param.not_null}")
	@ApiModelProperty(value = "渠道图标URL地址", required = true)
	private String channelIcon;


	/**
	 * 客户单笔最低手续费
	 */
	@ApiModelProperty(value = "客户单笔最低手续费")
	private BigDecimal userSingleLeastFee;
	/**
	 *
	 */
	@ApiModelProperty(value = "客户单笔固定手续费")
	private BigDecimal userSingleFixedFee;
	/**
	 * 客户交易百分比手续费
	 */
	@ApiModelProperty(value = "客户交易百分比手续费")
	private BigDecimal userTradePercentageFee;

	@ApiModelProperty(value = "汇率收取百分比")
	private BigDecimal userExchangeDifferencePercentage;


	/**
	 * 交易单笔最低手续费
	 */
	@ApiModelProperty(value = "交易单笔最低手续费")
	private BigDecimal channelSingleLeastFee;

	/**
	 * 单笔入金限制起始金额
	 */
	@ApiModelProperty(value = "单笔入金限制起始金额 ")
	private BigDecimal singleAmountMin;
	/**
	 * 单笔入金限制最大金额
	 */
	@ApiModelProperty(value = "单笔入金限制最大金额 ")
	private BigDecimal singleAmountMax;
	/**
	 * 备注
	 */
	@ApiModelProperty(value = "备注")
	private String remark;

	@ApiModelProperty(value = "须知")
	private String notice;

	@ApiModelProperty(value = "说明")
	private String explanation;

	/**
	 * 创建时间
	 */
	@ApiModelProperty(value = "创建时间")
	private Date createTime;


	/**
	 * 更新时间
	 */
	@ApiModelProperty(value = "更新时间")
	private Date updateTime;


	@ApiModelProperty(value = "渠道商户号")
	private String channelMenchantNo;

	@ApiModelProperty(value = "渠道秘钥")
	private String  channelApiKey;

	@ApiModelProperty(value = "渠道网关")
	private String channelApiUrl;

	@ApiModelProperty(value = "开关状态")
	private ChannelStatusEnum status;


}
