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

/**
 * 汇率日志表 实体类
 *
 * @author BladeX
 * @since 2024-12-12
 */
@Data
@TableName("payment_exchange_rate_log")
@ApiModel(value = "ExchangeRateLog对象", description = "汇率日志表")
public class ExchangeRateLogEntity {

	@JsonSerialize(using = ToStringSerializer.class)
	@ApiModelProperty(value = "主键")
	@TableId(value = "id", type = IdType.ASSIGN_ID)
	private Long id;


	/**
	 * 汇率表主键ID
	 */
	@ApiModelProperty(value = "汇率表主键ID")
	@JsonSerialize(using = ToStringSerializer.class)
	private Long exchangeRateId;
	/**
	 * 货币名称
	 */
	@ApiModelProperty(value = "货币名称")
	private String currencyName;

	/**
	 * 货币简称
	 */
	@ApiModelProperty(value = "货币简称")
	private String currencyCode;
	/**
	 * 基准货币
	 */
	@ApiModelProperty(value = "基准货币")
	private String baseCurrency;
	/**
	 * 兑换比例
	 */
	@ApiModelProperty(value = "兑换比例")
	private BigDecimal exchangeRatio;
	/**
	 * 货币符号
	 */
	@ApiModelProperty(value = "货币符号")
	private String currencySymbol;
	/**
	 * 备注
	 */
	@ApiModelProperty(value = "备注")
	private String remark;

	/**
	 * 更新时间
	 */
	@ApiModelProperty(value = "更新时间")
	private Date updateTime;

	/**
	 * 是否删除
	 */
	@JsonIgnore
	@ApiModelProperty(value = "是否删除", hidden = true)
	private Boolean isDeleted;


	@ApiModelProperty(value = "修改人")
	private String modifier;

}
