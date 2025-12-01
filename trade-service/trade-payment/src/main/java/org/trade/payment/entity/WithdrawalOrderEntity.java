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
import java.math.BigDecimal;
import java.util.Date;
import lombok.EqualsAndHashCode;
import org.springblade.core.tenant.mp.TenantEntity;
import org.trade.payment.enums.ChanelPaymentTypeEnum;
import org.trade.payment.enums.WOrdrderSatusEnum;

/**
 * 出金订单管理表 实体类
 *
 * @author sam
 * @since 2024-12-11
 */
@Data
@TableName("payment_withdrawal_order")
@ApiModel(value = "WithdrawalOrder对象", description = "出金订单管理表")
public class WithdrawalOrderEntity {

	@JsonSerialize(using = ToStringSerializer.class)
	@ApiModelProperty(value = "主键")
	@TableId(value = "id", type = IdType.ASSIGN_ID)
	private Long id;

	/**
	 * 订单编号
	 */
	@ApiModelProperty(value = "订单编号")
	private String orderNo;
	/**
	 * 渠道订单编号
	 */
	@ApiModelProperty(value = "渠道订单编号")
	private String channelOrderNo;

	@ApiModelProperty(value = "渠道订ID")
	@JsonSerialize(using = ToStringSerializer.class)
	private String channelId;
	/**
	 * 客户账户
	 */
	@ApiModelProperty(value = "客户账户")
	private String account;
	/**
	 * 账户组ID
	 */
	@ApiModelProperty(value = "账户组CODE")
	private String groupCode;

	@ApiModelProperty(value = "通道名称")
	private String channelRevealName;


	@ApiModelProperty(value = "交易账户ID")
	@JsonSerialize(using = ToStringSerializer.class)
	private Long tradeAccountId;


	@ApiModelProperty(value = "用户ID")
	@JsonSerialize(using = ToStringSerializer.class)
	private Long userId;


	/**
	 * 账号组编号
	 */
	@ApiModelProperty(value = "账号组名称")
	private String groupName;

	@ApiModelProperty(value = "支付类型（OTC，CHAIN）")
	private ChanelPaymentTypeEnum paymentType;

	@ApiModelProperty(value = "汇差收取百分比")
	private BigDecimal exchangeDifferencePercentage;


	@ApiModelProperty(value = "银行卡名称")
	private String bankName;

	@ApiModelProperty(value = "客户姓名")
	private String userName;
	/**
	 * 交易品种
	 */
	@ApiModelProperty(value = "交易品种")
	private String symbol;

	@ApiModelProperty(value = "出金订单状态")
	private WOrdrderSatusEnum status;

	@ApiModelProperty(value = "通道编号字典值")
	private String channelNoValue;

	@ApiModelProperty(value = "通道编号")
	private String channelNo;
	/**
	 * 基准货币单位
	 */
	@ApiModelProperty(value = "基准货币单位")
	private String baseCurrency;


	@ApiModelProperty(value = "支付渠道名称")
	private String channelName;

	@ApiModelProperty(value = "支付渠道类型")
	private String channelType;
	/**
	 * 平台手续费
	 */
	@ApiModelProperty(value = "平台手续费")
	private BigDecimal handlingFee;
	/**
	 * 订单金额
	 */
	@ApiModelProperty(value = "订单金额")
	private BigDecimal orderAmount;

	@ApiModelProperty(value = "订单金额")
	private BigDecimal baseOrderAmount;

	@ApiModelProperty(value = "平台手续费")
	private BigDecimal baseHandlingFee;
	/**
	 * 支付（到账）金额
	 */
	@ApiModelProperty(value = "支付（到账）金额")
	private BigDecimal receiptAmount;


	@ApiModelProperty(value = "支付（到账）金额")
	private BigDecimal baseReceiptAmount;
	/**
	 * 渠道收取金额
	 */
	@ApiModelProperty(value = "渠道手续费基准")
	private BigDecimal channelHandlingFee;

	/**
	 * 渠道汇率
	 */
	@ApiModelProperty(value = "渠道汇率")
	private BigDecimal channelExchangeRate;

	@ApiModelProperty(value = "汇差收费")
	private BigDecimal exchangeDifferenceFee;

	@ApiModelProperty("交易hash")
	private String txid;
	/**
	 * 兑换汇率
	 */
	@ApiModelProperty(value = "兑换汇率")
	private BigDecimal exchangeRate;
	/**
	 * 转账地址
	 */
	@ApiModelProperty(value = "收款账号")
	private String address;
	/**
	 * 审批人
	 */
	@ApiModelProperty(value = "审批人")
	private String approver;

	@ApiModelProperty(value = "出金后余额")
	private BigDecimal balance;

	/**
	 * 创建时间
	 */
	@ApiModelProperty(value = "创建时间")
	private Date createTime;


	@ApiModelProperty(value = "到账时间")
	private Date receiptTime;


	/**
	 * 更新时间
	 */
	@ApiModelProperty(value = "更新时间")
	private Date updateTime;

	/**
	 * 审批时间
	 */
	@ApiModelProperty(value = "审批时间")
	private Date approverTime;
	/**
	 * 备注
	 */
	@ApiModelProperty(value = "备注")
	private String remark;

	/**
	 * 是否删除
	 */
	@JsonIgnore
	@ApiModelProperty(value = "是否删除", hidden = true)
	private Boolean isDeleted;
}
