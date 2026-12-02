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
import io.swagger.v3.oas.annotations.media.Schema;
import java.math.BigDecimal;
import java.util.Date;
import lombok.EqualsAndHashCode;
import org.springblade.core.tenant.mp.TenantEntity;
import org.trade.payment.enums.ChanelPaymentTypeEnum;
import org.trade.payment.enums.WOrdrderSatusEnum;

/**
 * 出金订单管理表 实体类
 *
 * @since 2024-12-11
 */
@Data
@TableName("payment_withdrawal_order")
@Schema(description = "WithdrawalOrder对象")
public class WithdrawalOrderEntity {

	@JsonSerialize(using = ToStringSerializer.class)
	@Schema(description = "主键")
	@TableId(value = "id", type = IdType.ASSIGN_ID)
	private Long id;

	@Schema(description = "扣款确认：0待核对，1已扣款")
	private Integer fundsStatus;

	@Schema(description = "订单编号")
	private String orderNo;
	@Schema(description = "渠道订单编号")
	private String channelOrderNo;

	@Schema(description = "渠道订ID")
	@JsonSerialize(using = ToStringSerializer.class)
	private String channelId;
	@Schema(description = "客户账户")
	private String account;
	/**
	 * 账户组ID
	 */
	@Schema(description = "账户组CODE")
	private String groupCode;

	@Schema(description = "通道名称")
	private String channelRevealName;


	@Schema(description = "交易账户ID")
	@JsonSerialize(using = ToStringSerializer.class)
	private Long tradeAccountId;


	@Schema(description = "用户ID")
	@JsonSerialize(using = ToStringSerializer.class)
	private Long userId;


	/**
	 * 账号组编号
	 */
	@Schema(description = "账号组名称")
	private String groupName;

	@Schema(description = "支付类型（OTC，CHAIN）")
	private ChanelPaymentTypeEnum paymentType;

	@Schema(description = "汇差收取百分比")
	private BigDecimal exchangeDifferencePercentage;


	@Schema(description = "银行卡名称")
	private String bankName;

	@Schema(description = "客户姓名")
	private String userName;
	@Schema(description = "交易品种")
	private String symbol;

	@Schema(description = "出金订单状态")
	private WOrdrderSatusEnum status;

	@Schema(description = "通道编号字典值")
	private String channelNoValue;

	@Schema(description = "通道编号")
	private String channelNo;
	@Schema(description = "基准货币单位")
	private String baseCurrency;


	@Schema(description = "支付渠道名称")
	private String channelName;

	@Schema(description = "支付渠道类型")
	private String channelType;
	@Schema(description = "平台手续费")
	private BigDecimal handlingFee;
	@Schema(description = "订单金额")
	private BigDecimal orderAmount;

	@Schema(description = "订单金额")
	private BigDecimal baseOrderAmount;

	@Schema(description = "平台手续费")
	private BigDecimal baseHandlingFee;
	@Schema(description = "支付（到账）金额")
	private BigDecimal receiptAmount;


	@Schema(description = "支付（到账）金额")
	private BigDecimal baseReceiptAmount;
	/**
	 * 渠道收取金额
	 */
	@Schema(description = "渠道手续费基准")
	private BigDecimal channelHandlingFee;

	@Schema(description = "渠道汇率")
	private BigDecimal channelExchangeRate;

	@Schema(description = "汇差收费")
	private BigDecimal exchangeDifferenceFee;

	@Schema(description = "交易hash")
	private String txid;
	@Schema(description = "兑换汇率")
	private BigDecimal exchangeRate;
	/**
	 * 转账地址
	 */
	@Schema(description = "收款账号")
	private String address;
	@Schema(description = "审批人")
	private String approver;

	@Schema(description = "出金后余额")
	private BigDecimal balance;

	@Schema(description = "创建时间")
	private Date createTime;


	@Schema(description = "到账时间")
	private Date receiptTime;


	@Schema(description = "更新时间")
	private Date updateTime;

	@Schema(description = "审批时间")
	private Date approverTime;
	@Schema(description = "备注")
	private String remark;

	/**
	 * 是否删除
	 */
	@JsonIgnore
	@Schema(description = "是否删除", hidden = true)
	private Boolean isDeleted;
}
