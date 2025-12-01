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
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.trade.payment.enums.DOrdrderSatusEnum;
import org.trade.payment.enums.ReceiveEnum;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 入金订单表 实体类
 *
 * @author sam
 * @since 2024-12-11
 */
@Data
@TableName("payment_receive_resource")
@ApiModel(value = "ReceiveResource", description = "收款资源表")
public class ReceiveResource {

	@JsonSerialize(using = ToStringSerializer.class)
	@ApiModelProperty(value = "主键")
	@TableId(value = "id", type = IdType.ASSIGN_ID)
	private Long id;

	@ApiModelProperty(value = "类型名称")
	private String channelNo;

	@ApiModelProperty(value = "类型字典值")
	private String channelNoValue;

	@ApiModelProperty(value = "渠道ID")
	@JsonSerialize(using = ToStringSerializer.class)
	private Long channelId;

	@ApiModelProperty(value = "币种")
	private String symbol;

	@ApiModelProperty(value = "权重")
	private Integer weight;

	@ApiModelProperty(value = "收款码")
	private String paymentCode;

	@ApiModelProperty(value = "银行名称")
	private String bankName;

	@ApiModelProperty(value = "收款资源状态:IDLE/空闲,OCCUPY/占用,DISABLE/禁用,AUTOSTOP/自动停用")
	private ReceiveEnum status;

	@ApiModelProperty(value = "资源账号")
	private String account;

	@ApiModelProperty(value = "姓名")
	private String name;

	@ApiModelProperty(value = "单日限额")
	private BigDecimal dayLimitAmount;

	@ApiModelProperty(value = "总限额")
	private BigDecimal totalLimitAmount;

	@ApiModelProperty("创建时间")
	private Date createTime;

	@ApiModelProperty("更新时间")
	private Date updateTime;

	@ApiModelProperty(value = "备注")
	private String remark;

	public  ReceiveResource(){
		this.dayLimitAmount=BigDecimal.ZERO;
		this.totalLimitAmount=BigDecimal.ZERO;
	}

}
