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
import org.trade.payment.enums.DFOrdrderSatusEnum;

/**
 * 入金补单表 实体类
 *
 * @author sam
 * @since 2024-12-12
 */
@Data
@TableName("payment_deposit_fill_order")
@ApiModel(value = "DepositFillOrder对象", description = "入金补单表")
public class DepositFillOrderEntity {
	@JsonSerialize(using = ToStringSerializer.class)
	@ApiModelProperty(value = "主键")
	@TableId(value = "id", type = IdType.ASSIGN_ID)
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


	private BigDecimal exchangeRate;


	@ApiModelProperty(value = "基准货币单位")
	private String baseCurrency;


	@ApiModelProperty(value = "币种")
	private String symbol;

	/**
	 * 支付渠道
	 */
	@ApiModelProperty(value = "支付渠道名称")
	private String channelName;

	@ApiModelProperty(value = "支付渠道类型")
	private String channelType;
	/**
	 * 订单金额
	 */
	@ApiModelProperty(value = "原订单金额基准货币")
	private BigDecimal baseOrderAmount;

	@ApiModelProperty(value = "到账金额")
	private BigDecimal baseReceiptAmount;


	@ApiModelProperty(value = "支付金额法币")
	private BigDecimal orderAmount;
	/**
	 * 实际转入金额
	 */
	@ApiModelProperty(value = "实际转入金额")
	private BigDecimal actualAmount;

	@ApiModelProperty(value = "入金交易账号")
	private String tradingAccount;


	@ApiModelProperty(value = "交易凭证图片")
	private String voucherPicture;

	@ApiModelProperty(value = "支付通道名称")
	private String channelRevealName;
	/**
	 * 备注
	 */
	@ApiModelProperty(value = "备注")
	private String remark;


	@ApiModelProperty("补单状态")
	private DFOrdrderSatusEnum status;


	@ApiModelProperty("创建时间")
	private Date createTime;

	@ApiModelProperty(value = "到账时间")
	private  Date receiptTime;

	@ApiModelProperty("更新时间")
	private Date updateTime;

	/**
	 * 是否删除
	 */
	@JsonIgnore
	@ApiModelProperty(value = "是否删除")
	private Boolean isDeleted;


}
