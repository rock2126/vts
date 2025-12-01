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

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.Data;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import org.trade.payment.enums.CertificateSatusEnum;
import org.trade.payment.enums.ChanelPaymentTypeEnum;
import org.trade.payment.enums.DOrdrderSatusEnum;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 入金订单表 实体类
 *
 * @author sam
 * @since 2024-12-11
 */
@Data
@TableName("payment_deposit_order")
@ApiModel(value = "DepositOrder对象", description = "入金订单表")
public class DepositOrderEntity {


	@JsonSerialize(using = ToStringSerializer.class)
	@ApiModelProperty(value = "主键")
	@TableId(value = "id", type = IdType.ASSIGN_ID)
	private Long id;

	/**
	 * 订单编号
	 */
	@ApiModelProperty(value = "订单编号")
	private String orderNo;

	@ApiModelProperty(value = "支付类型")
	private ChanelPaymentTypeEnum paymentType;


	@ApiModelProperty(value = "通道编号字典值")
	private String channelNoValue;

	@ApiModelProperty(value = "基准货币单位")
	private String baseCurrency;

	@ApiModelProperty(value = "通道名称")
	private String channelRevealName;

	@ApiModelProperty(value = "币种")
	private String symbol;

	@ApiModelProperty(value = "二维码")
	private String qrCode;

	@ApiModelProperty(value = "银行名称")
	private String bankName;

	@ApiModelProperty(value = "客户姓名")
	private String userName;
	/**
	 * 渠头订单编号
	 */
	@ApiModelProperty(value = "渠道回调订单编号")
	private String channelOrderNo;

	@ApiModelProperty(value = "渠道手续费")
	private BigDecimal channelHandlingFee;

	@ApiModelProperty(value = "释放状态1为占用，2为释放，如果是钱包地址，1就是使用中")
	private Integer releaseStatus;


	@ApiModelProperty(value = "支付通道编号")
	private String channelNo;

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


	@ApiModelProperty(value = "渠道单笔最低手续费")
	private BigDecimal channelSingleLeastFee;

	@ApiModelProperty(value = "渠道单笔固定手续费")
	private BigDecimal channelSingleFixedFee;

	@ApiModelProperty(value = "渠道交易百分比手续费")
	private BigDecimal channelTradePercentageFee;

	/**
	 * 客户账户
	 */
	@ApiModelProperty(value = "客户账户")
	private String account;

	@ApiModelProperty(value = "用户ID")
	@JsonSerialize(using = ToStringSerializer.class)
	private Long userId;

	@ApiModelProperty(value = "手续费")
	private BigDecimal handlingFee;

	@ApiModelProperty(value = "基准货币手续费")
	private BigDecimal baseHandlingFee;
	/**
	 * 交易账户ID
	 */
	@ApiModelProperty(value = "交易账户ID")
	@JsonSerialize(using = ToStringSerializer.class)
	private Long tradeAccountId;
	/**
	 * 账户组ID
	 */
	@ApiModelProperty(value = "账户组组CODE")
	private String groupCode;

	@ApiModelProperty(value = "账户组名称")
	private String groupName;

	@ApiModelProperty(value = "支付渠道名称")
	private String channelName;

	@ApiModelProperty(value = "支付渠道类型")
	private String channelType;
	/**
	 * 订单金额
	 */
	@ApiModelProperty(value = "订单金额")
	private BigDecimal orderAmount;

	@ApiModelProperty(value = "基准货币订单金额")
	private BigDecimal baseOrderAmount;

	@ApiModelProperty(value = "渠道ID")
	@JsonSerialize(using = ToStringSerializer.class)
	private Long channelId;
	/**
	 * 支付（到账）金额
	 */
	@ApiModelProperty(value = "到账金额")
	private BigDecimal baseReceiptAmount;

	@ApiModelProperty(value = "支付到账金额法币")
	private  BigDecimal receiptAmount;

	@ApiModelProperty(value = "到账时间")
	private Date receiptTime;
	/**
	 * 汇率
	 */
	@ApiModelProperty(value = "汇率")
	private BigDecimal exchangeRate;

	@ApiModelProperty(value = "汇差收取百分比")
	private BigDecimal exchangeDifferencePercentage;

	@ApiModelProperty(value = "汇差收取费用")
	private BigDecimal exchangeDifferenceFee;
	/**
	 *
	 */
	@ApiModelProperty(value = "渠道入账金额")
	private BigDecimal channelAccountAmount;
	/**
	 *
	 */
	@ApiModelProperty(value = "渠道结算汇率")
	private BigDecimal channelExchangeRate;

	@ApiModelProperty(value = "渠道结算货币基准")
	private String channelSettlementCurrency;

	@ApiModelProperty(value = "充值地址")
	private String address;



	@ApiModelProperty(value = "凭证状态")
	private CertificateSatusEnum certificateStatus;

	@ApiModelProperty(value = "凭证图片")
	private String certificateUrl;

	@ApiModelProperty(value = "订单状态")
	private DOrdrderSatusEnum status;


	@ApiModelProperty("创建时间")
	private Date createTime;

	@ApiModelProperty("更新时间")
	private Date updateTime;
	/**
	 * 备注
	 */
	@ApiModelProperty(value = "备注")
	private String remark;


	@ApiModelProperty(value = "交易哈希")
	private String txid;
	/**
	 * 是否删除
	 */
	@JsonIgnore
	@ApiModelProperty(value = "是否删除")
	private Boolean isDeleted;


	public  DepositOrderEntity(){
		this.userSingleFixedFee=BigDecimal.ZERO;
		this.userSingleLeastFee=BigDecimal.ZERO;
		this.userTradePercentageFee=BigDecimal.ZERO;
	}
}
