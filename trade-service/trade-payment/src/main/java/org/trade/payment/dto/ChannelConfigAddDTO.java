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

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import org.trade.payment.enums.ChannelStatusEnum;
import org.trade.payment.enums.CollectionTypeEnum;
import org.trade.payment.enums.FundsTypeTypeEnum;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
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
@Schema(description = "ChannelConfig对象")
public class ChannelConfigAddDTO implements Serializable {

	@NotNull(message = "{param.not_null}")
	@Schema(description = "汇率ID",requiredMode = Schema.RequiredMode.REQUIRED)
	private Long exchangeRateId;

	@NotNull(message = "{param.not_null}")
	@Schema(description = "资金类型",requiredMode = Schema.RequiredMode.REQUIRED)
	private FundsTypeTypeEnum fundsType;

	@Schema(description = "渠道结算汇率")
	private BigDecimal channelExchangeRate;


	@NotNull(message = "{param.not_null}")
	@Schema(description = "通道名称",requiredMode = Schema.RequiredMode.REQUIRED)
	private String channelRevealName;

	/**
	 * 渠道配置类型（字典表获取数据)Apay Cpay
	 */
	@NotBlank(message = "{param.not_null}")
	@Schema(description = "渠道配置类型(请求接口/trade-crm/crmClient/public/dictionaryTree/payment_channel_type)dictKey给后端，dictValue显示)")
	private String channelType;

	@NotBlank(message = "{param.not_null}")
	@Schema(description = "渠道结算货币",requiredMode = Schema.RequiredMode.REQUIRED)
	private String channelSettlementCurrency;



//	@NotBlank(message = "{param.not_null}")
//	@Schema(description = "渠道展示名称")
//	private String channelRevealName;


	/**
	 * 支付通道编号
	 */
	@Schema(description = "支付通道编号（字典二级联动，在接口/trade-crm/crmClient/public/dictionaryTree/payment_channel_type里面的children数组取dictKey给后端，dictValue显示)",required = true)
	@NotBlank(message = "{param.not_null}")
	private String channelNoValue;


	/**
	 * 渠道交易类型（1表示储值模式，2表示订单模式）
	 */
	//@NotNull(message = "{param.not_null}")
	@Schema(description = "渠道交易类型）",requiredMode = Schema.RequiredMode.REQUIRED)
	private CollectionTypeEnum collectionType;


	@Schema(description = "汇差收取百分比")
	private BigDecimal userExchangeDifferencePercentage;

	/**
	 * 渠道排序
	 */
	@NotNull(message = "{param.not_null}")
	@Schema(description = "渠道排序",requiredMode = Schema.RequiredMode.REQUIRED)
	private Short channelSort;
	/**
	 * 渠道单笔固定手续费
	 */
	@Schema(description = "渠道单笔固定手续费")
	private BigDecimal channelSingleFixedFee;
	/**
	 * 渠道交易百分比手续费
	 */
	@Schema(description = "渠道交易百分比手续费")
	private BigDecimal channelTradePercentageFee;
	/**
	 * 客户单笔最低手续费
	 */
	@Schema(description = "客户单笔最低手续费")
	private BigDecimal userSingleLeastFee;
	/**
	 *
	 */
	@Schema(description = "客户单笔固定手续费")
	private BigDecimal userSingleFixedFee;
	/**
	 * 客户交易百分比手续费
	 */
	@Schema(description = "客户交易百分比手续费")
	private BigDecimal userTradePercentageFee;
	/**
	 * 交易单笔最低手续费
	 */
	@Schema(description = "交易单笔最低手续费")
	private BigDecimal channelSingleLeastFee;

	/**
	 * 单笔入金限制起始金额
	 */
	@Schema(description = "单笔入金限制起始金额 ")
	private BigDecimal singleAmountMin;
	/**
	 * 单笔入金限制最大金额
	 */
	@Schema(description = "单笔入金限制最大金额")
	private BigDecimal singleAmountMax;
	/**
	 * 备注
	 */
	@Schema(description = "备注")
	private String remark;

//	@NotBlank(message = "{param.not_null}")
//	@Schema(description = "出入金须知")
//	private String notice;
//
//	@NotBlank(message = "{param.not_null}")
//	@Schema(description = "出入金说明")
//	private String explanation;


	@NotNull(message = "{param.not_null}")
	@Schema(description = "开关状态",requiredMode = Schema.RequiredMode.REQUIRED)
	private ChannelStatusEnum status;


	@NotBlank(message = "{param.not_null}")
	@Schema(description = "渠道图标URL地址",requiredMode = Schema.RequiredMode.REQUIRED)
	private String channelIcon;


	@NotBlank(message = "{param.not_null}")
	@Schema(description = "渠道商户号",requiredMode = Schema.RequiredMode.REQUIRED)
	private String channelMenchantNo;

	@NotBlank(message = "{param.not_null}")
	@Schema(description = "渠道秘钥",requiredMode = Schema.RequiredMode.REQUIRED)
	private String  channelApiKey;

	@NotBlank(message = "{param.not_null}")
	@Schema(description = "渠道网关",requiredMode = Schema.RequiredMode.REQUIRED)
	private String channelApiUrl;

	@Schema(description = "Cregis Token ID（从项目支持币种接口获取）")
	private String channelTokenId;

	@Schema(description = "用户ID",hidden = true)
	private Long userId;

	@NotNull(message = "{param.not_null}")
	@Schema(description = "渠道多语言列表",requiredMode = Schema.RequiredMode.REQUIRED)
	private List<ChannelLanguageAddDTO> channelLanguageAddDTOList;

}
