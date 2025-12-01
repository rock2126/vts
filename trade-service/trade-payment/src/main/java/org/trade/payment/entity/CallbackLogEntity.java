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
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.springblade.core.tenant.mp.TenantEntity;
import org.springframework.format.annotation.DateTimeFormat;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 充提提币订单回调日志表 实体类
 *
 * @author sam
 * @since 2024-12-12
 */
@Data
@TableName("payment_callback_log")
@ApiModel(value = "CallbackLog对象", description = "充提提币订单回调日志表")
public class CallbackLogEntity{


	@JsonSerialize(using = ToStringSerializer.class)
	@ApiModelProperty(value = "主键")
	@TableId(value = "id", type = IdType.ASSIGN_ID)
	private Long id;

	@ApiModelProperty("创建时间")
	private Date createTime;

	@ApiModelProperty("更新时间")
	private Date updateTime;

	@ApiModelProperty("业务状态1初始化状态2已处理，3处理失败")
	private Integer status;

	/**
	 * 1为充值回调，2为提币回调,3为订单回调
	 */
	@ApiModelProperty(value = "1为充值回调，2为提币回调,3为订单回调")
	private Integer callbackType;
	/**
	 * 渠道编号
	 */
	@ApiModelProperty(value = "渠道编号")
	private String channelNo;
	/**
	 * 订单号标识
	 */
	@ApiModelProperty(value = "订单号标识")
	private String orderNo;
	/**
	 * 币种标识
	 */
	@ApiModelProperty(value = "币种标识")
	private String symbol;
	/**
	 * 充值地址
	 */
	@ApiModelProperty(value = "充值地址")
	private String address;
	/**
	 * 充值金额
	 */
	@ApiModelProperty(value = "充值金额")
	private BigDecimal amount;
	/**
	 * 交易哈希值
	 */
	@ApiModelProperty(value = "交易哈希值")
	private String txid;
	/**
	 *
	 */
	@ApiModelProperty(value = "")
	private String memo;
	/**
	 * 区块高度
	 */
	@ApiModelProperty(value = "区块高度")
	private String blockHeight;
	/**
	 *
	 */
	@ApiModelProperty(value = "")
	private Integer blockTime;
	/**
	 * 原始数据报文体
	 */
	@ApiModelProperty(value = "原始数据报文体")
	private String dataBody;

	/**
	 * 是否删除
	 */
	@JsonIgnore
	@ApiModelProperty(value = "是否删除")
	private Boolean isDeleted;

}
