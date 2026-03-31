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
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import org.trade.payment.enums.DOrdrderSatusEnum;
import org.trade.payment.enums.ReceiveEnum;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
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
@Schema(description = "ReceiveResource")
public class ReceiveResource {

	@JsonSerialize(using = ToStringSerializer.class)
	@Schema(description = "主键")
	@TableId(value = "id", type = IdType.ASSIGN_ID)
	private Long id;

	@Schema(description = "类型名称")
	private String channelNo;

	@Schema(description = "类型字典值")
	private String channelNoValue;

	@Schema(description = "渠道ID")
	@JsonSerialize(using = ToStringSerializer.class)
	private Long channelId;

	@Schema(description = "币种")
	private String symbol;

	@Schema(description = "权重")
	private Integer weight;

	@Schema(description = "收款码")
	private String paymentCode;

	@Schema(description = "银行名称")
	private String bankName;

	@Schema(description = "收款资源状态:IDLE/空闲,OCCUPY/占用,DISABLE/禁用,AUTOSTOP/自动停用")
	private ReceiveEnum status;

	@Schema(description = "资源账号")
	private String account;

	@Schema(description = "姓名")
	private String name;

	@Schema(description = "单日限额")
	private BigDecimal dayLimitAmount;

	@Schema(description = "总限额")
	private BigDecimal totalLimitAmount;

	@Schema(description = "创建时间")
	private Date createTime;

	@Schema(description = "更新时间")
	private Date updateTime;

	@Schema(description = "备注")
	private String remark;

	public  ReceiveResource(){
		this.dayLimitAmount=BigDecimal.ZERO;
		this.totalLimitAmount=BigDecimal.ZERO;
	}

}
