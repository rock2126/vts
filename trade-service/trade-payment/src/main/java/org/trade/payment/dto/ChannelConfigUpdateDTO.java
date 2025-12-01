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
package org.trade.payment.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.trade.payment.enums.ChannelStatusEnum;
import org.trade.payment.enums.CollectionTypeEnum;
import org.trade.payment.enums.FundsTypeTypeEnum;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;

/**
 * 渠道管理配置表 实体类
 *
 * @author sam
 * @since 2024-12-10
 */
@Data
@ApiModel(value = "ChannelConfig对象", description = "渠道管理配置表")
public class ChannelConfigUpdateDTO implements Serializable {

	@NotNull(message = "{param.not_null}")
	@ApiModelProperty(value = "渠道ID")
	private Long id;

	@NotNull(message = "{param.not_null}")
	@ApiModelProperty(value = "汇率ID")
	private Long exchangeRateId;

	@NotNull(message = "{param.not_null}")
	@ApiModelProperty(value = "资金类型")
	private FundsTypeTypeEnum fundsType;


//	@NotBlank(message = "{param.not_null}")
//	@ApiModelProperty(value = "渠道展示名称")
//	private String channelRevealName;


	/**
	 * 渠道配置类型（字典表获取数据)Apay Cpay
	 */
	@NotBlank(message = "{param.not_null}")
	@ApiModelProperty(value = "渠道配置类型(请求接口/trade-crm/crmClient/public/dictionaryTree/{payment_channel_type})取key")
	private String channelType;

	/**
	 * 支付通道编号
	 */
	@ApiModelProperty(value = "支付通道编号，(请求接口/trade-crm/crmClient/public/dictionaryTree/{payment_channel_code}),取key")
	@NotBlank(message = "{param.not_null}")
	private String channelNoValue;

	/**
	 * 渠道交易类型（1表示储值模式，2表示订单模式）
	 */
	@ApiModelProperty(value = "渠道交易类型")
	private CollectionTypeEnum collectionType;

	@NotNull(message = "{param.not_null}")
	@ApiModelProperty(value = "渠道显示名称",required = true)
	private String channelRevealName;

	/**
	 * 渠道排序
	 */
	@NotNull(message = "{param.not_null}")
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
	@ApiModelProperty(value = "单笔入金限制最大金额")
	private BigDecimal singleAmountMax;
	/**
	 * 备注
	 */
	@ApiModelProperty(value = "备注")
	private String remark;

//	@NotBlank(message = "{param.not_null}")
//	@ApiModelProperty(value = "出入金须知")
//	private String notice;
//
//	@NotBlank(message = "{param.not_null}")
//	@ApiModelProperty(value = "出入金说明")
//	private String explanation;


	@NotNull(message = "{param.not_null}")
	@ApiModelProperty(value = "开关状态，1打开，0关闭")
	private ChannelStatusEnum status;


	@NotBlank(message = "{param.not_null}")
	@ApiModelProperty(value = "渠道图标URL地址")
	private String channelIcon;

	@ApiModelProperty(value = "渠道结算汇率")
	private BigDecimal channelExchangeRate;

	@NotBlank(message = "{param.not_null}")
	@ApiModelProperty(value = "渠道结算货币")
	private String channelSettlementCurrency;

	@ApiModelProperty(value = "汇差收取百分比）")
	private BigDecimal userExchangeDifferencePercentage;


	@NotBlank(message = "{param.not_null}")
	@ApiModelProperty(value = "渠道商户号")
	private String channelMenchantNo;

	@NotBlank(message = "{param.not_null}")
	@ApiModelProperty(value = "渠道秘钥")
	private String  channelApiKey;

	@NotBlank(message = "{param.not_null}")
	@ApiModelProperty(value = "渠道网关")
	private String channelApiUrl;


	@ApiModelProperty(value = "渠道多语言列表")
	@NotNull(message = "{param.not_null}")
	private List<ChannelLanguageAddDTO> channelLanguageAddDTOList;

}
