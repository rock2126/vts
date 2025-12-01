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

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 渠道入金结算报表 视图实体类
 *
 * @author sam
 * @since 2024-12-13
 */
@Data
public class ChannelDepositReportPageVO {
	private static final long serialVersionUID = 1L;


	@ApiModelProperty(value = "渠道名称")
	private String channelName;
	/**
	 * 入金币种
	 */
	@ApiModelProperty(value = "入金币种")
	private String symbol;
	/**
	 *统计日期
	 */
	@ApiModelProperty(value = "统计日期")
	private String statisticsDate;

	@ApiModelProperty(value = "通道名称")
	private String channelRevealName;
	/**
	 * 入金订单数
	 */
	@ApiModelProperty(value = "入金订单数")
	private Long orderQuantity;
	/**
	 * 入金成功数
	 */
	@ApiModelProperty(value = "入金成功数")
	private Long successesQuantity;




	/**
	 * 平台入金手续费
	 */
	@ApiModelProperty(value = "平台入金手续费法币")
	private BigDecimal platformDepositFee;



	/**
	 * 渠道汇率
	 */
	@ApiModelProperty(value = "渠道汇率")
	private BigDecimal channelExchangeRate;


	/**
	 * 平台汇率
	 */
	@ApiModelProperty(value = "平台汇率")
	private BigDecimal platformExchangeRate;



	/**
	 * 平台汇收益
	 */
	@ApiModelProperty(value = "平台汇收益")
	private BigDecimal platformExchangeIncome;



	/**
	 * 渠道结算金额
	 */
	@ApiModelProperty(value = "渠道结算金额")
	private BigDecimal channelSettlementAmount;


	/**
	 * 客户入金手续费
	 */
	@ApiModelProperty(value = "客户入金手续费基准")
	private BigDecimal baseHandlingFee;

	/**
	 * 渠道到账合计
	 */
	@ApiModelProperty(value = "渠道到账合计")
	private BigDecimal channelReceiptAmount;

	/**
	 * 客户入金金额,到账的
	 */
	@ApiModelProperty(value = "客户入金金额基准")
	private BigDecimal baseOrderAmount;



	/**
	 * 客户入金手续费
	 */
	@ApiModelProperty(value = "客户入金手续费法币")
	private BigDecimal handlingFee;


	//@ApiModelProperty(value = "转入金额基准")
	//private BigDecimal customerTransferAmount;


	/**
	 * 客户转入金额
	 */
	@ApiModelProperty(value = "客户转入金额基准")
	private BigDecimal baseActualOrderAmount;


	/**
	 * 客户转入金额
	 */
	@ApiModelProperty(value = "客户转入金额法币")
	private BigDecimal orderAmount;



	/**
	 * 平台入金手续费
	 */
	@ApiModelProperty(value = "平台入金手续费基准")
	private BigDecimal platformBaseDepositFee;

	/**
	 * 平台入账合计
	 */
	@ApiModelProperty(value = "平台入账合计")
	private BigDecimal platformAccountAmount;


	// 构造函数
	public ChannelDepositReportPageVO() {
		this.channelName = "";
		this.symbol = "";
		this.statisticsDate = "";
		this.orderQuantity = 0L;
		this.successesQuantity = 0L;
		this.orderAmount = BigDecimal.ZERO;
		this.platformDepositFee = BigDecimal.ZERO;
		this.channelExchangeRate = BigDecimal.ZERO;
		this.platformExchangeRate = BigDecimal.ZERO;
		this.platformExchangeIncome = BigDecimal.ZERO;
		this.channelSettlementAmount = BigDecimal.ZERO;
		this.baseHandlingFee = BigDecimal.ZERO;
		this.channelReceiptAmount = BigDecimal.ZERO;
		this.baseOrderAmount = BigDecimal.ZERO;
		this.handlingFee = BigDecimal.ZERO;
		//this.customerTransferAmount = BigDecimal.ZERO;
		this.baseActualOrderAmount = BigDecimal.ZERO;
		this.platformBaseDepositFee = BigDecimal.ZERO;
		this.platformAccountAmount = BigDecimal.ZERO;
	}





}
