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
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.trade.payment.entity.DepositFillOrderEntity;
import org.trade.payment.enums.DFOrdrderSatusEnum;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 入金补单表 视图实体类
 *
 * @author sam
 * @since 2024-12-12
 */
@Data
@EqualsAndHashCode(callSuper = false)
public class DepositFillOrderPageVO extends DepositFillOrderEntity{
	private static final long serialVersionUID = 1L;


	@Schema(description = "id")
	@JsonSerialize(using = ToStringSerializer.class)
	private Long id;
	/**
	 * 补单订单号
	 */
	@Schema(description = "补单订单号")
	private String fillOrderNo;
	/**
	 * 用户订单号
	 */
	@Schema(description = "用户订单号")
	private String userOrderNo;
	/**
	 * 渠道订单号
	 */
	@Schema(description = "渠道订单号")
	private String channelOrderNo;
	/**
	 * 客户账户
	 */
	@Schema(description = "客户账户")
	private String account;
	/**
	 * 交易账户ID
	 */
	@Schema(description = "交易账户ID")
	@JsonSerialize(using = ToStringSerializer.class)
	private Long tradeAccountId;

	@Schema(description = "支付渠道类型字典值")
	private String channelType;

	@Schema(description = "支付渠道名称")
	private String channelName;
	/**
	 * 订单金额
	 */
	@Schema(description = "原订单金额基准货币")
	private BigDecimal baseOrderAmount;

	@Schema(description = "到账支付金额法币")
	private BigDecimal receiptAmount;

	@Schema(description = "订单法币金额")
	private BigDecimal orderAmount;

	/**
	 * 实际转入金额
	 */
	@Schema(description = "实际转入法币金额")
	private BigDecimal actualAmount;


	@Schema(description = "实际转入基准货币")
	private BigDecimal baseActualAmount;

	@Schema(description = "币种")
	private String symbol;

	@Schema(description = "基准货币单位")
	private String baseCurrency;

	@Schema(description = "交易凭证图片")
	private String voucherPicture;
	/**
	 * 备注
	 */
	@Schema(description = "备注")
	private String remark;


	@Schema(description = "补单状态")
	private DFOrdrderSatusEnum status;


	@Schema(description = "创建时间")
	private Date createTime;

	@Schema(description = "更新时间")
	private Date updateTime;


	@Schema(description = "到账时间")
	private  Date receiptTime;



}
