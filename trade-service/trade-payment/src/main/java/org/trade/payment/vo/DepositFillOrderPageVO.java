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
public class DepositFillOrderPageVO extends DepositFillOrderEntity{
	private static final long serialVersionUID = 1L;


	@ApiModelProperty(value = "id")
	@JsonSerialize(using = ToStringSerializer.class)
	private Long id;
	/**
	 * 补单订单号
	 */
	@ApiModelProperty(value = "补单订单号")
	private String fillOrderNo;
	/**
	 * 用户订单号
	 */
	@ApiModelProperty(value = "用户订单号")
	private String userOrderNo;
	/**
	 * 渠道订单号
	 */
	@ApiModelProperty(value = "渠道订单号")
	private String channelOrderNo;
	/**
	 * 客户账户
	 */
	@ApiModelProperty(value = "客户账户")
	private String account;
	/**
	 * 交易账户ID
	 */
	@ApiModelProperty(value = "交易账户ID")
	@JsonSerialize(using = ToStringSerializer.class)
	private Long tradeAccountId;

	@ApiModelProperty(value = "支付渠道类型字典值")
	private String channelType;

	@ApiModelProperty(value = "支付渠道名称")
	private String channelName;
	/**
	 * 订单金额
	 */
	@ApiModelProperty(value = "原订单金额基准货币")
	private BigDecimal baseOrderAmount;

	@ApiModelProperty(value = "到账支付金额法币")
	private BigDecimal receiptAmount;

	@ApiModelProperty(value = "订单法币金额")
	private BigDecimal orderAmount;

	/**
	 * 实际转入金额
	 */
	@ApiModelProperty(value = "实际转入法币金额")
	private BigDecimal actualAmount;


	@ApiModelProperty(value = "实际转入基准货币")
	private BigDecimal baseActualAmount;

	@ApiModelProperty(value = "币种")
	private String symbol;

	@ApiModelProperty(value = "基准货币单位")
	private String baseCurrency;

	@ApiModelProperty(value = "交易凭证图片")
	private String voucherPicture;
	/**
	 * 备注
	 */
	@ApiModelProperty(value = "备注")
	private String remark;


	@ApiModelProperty("补单状态")
	private DFOrdrderSatusEnum status;


	@ApiModelProperty("创建时间")
	private Date createTime;

	@ApiModelProperty("更新时间")
	private Date updateTime;


	@ApiModelProperty(value = "到账时间")
	private  Date receiptTime;



}
