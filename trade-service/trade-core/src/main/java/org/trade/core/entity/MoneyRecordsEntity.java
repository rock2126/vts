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
package org.trade.core.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Data;
import io.swagger.v3.oas.annotations.media.Schema;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Date;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.NoArgsConstructor;
import org.trade.core.enums.MoneyRecordsType;
import org.trade.core.serialize.BigDecimalSerialize;

import java.io.Serializable;

/**
 * 资金变更记录 实体类
 *
 * @author trade
 * @since 2024-04-24
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@TableName("trade_money_records")
@Schema(description = "MoneyRecords对象", description = "资金变更记录")
public class MoneyRecordsEntity implements Serializable {

	private static final long serialVersionUID = 1L;

	public MoneyRecordsEntity(Long id, Long accountId, Long userId,MoneyRecordsType type, BigDecimal money, BigDecimal newBalance, BigDecimal oldBalance, String remark, String operationUser,String orderNo) {
		this.id = id;
		this.accountId = accountId;
		this.userId=userId;
		this.type = type;
		this.money = money;
		this.newBalance = newBalance;
		this.oldBalance = oldBalance;
		this.remark = remark;
		this.operationUser = operationUser;
		this.orderNo=orderNo;
	}

	/**
	 * 主键
	 */
	@JsonSerialize(using = ToStringSerializer.class)
	@Schema(description = "主键")
	@TableId(value = "id", type = IdType.ASSIGN_ID)
	private Long id;

	/**
	 * 账户ID
	 */
	@JsonSerialize(using = ToStringSerializer.class)
	@Schema(description = "账户ID")
	private Long accountId;

	@JsonSerialize(using = ToStringSerializer.class)
	@Schema(description = "用户ID")
	private Long userId;
	/**
	 * 类型
	 */
	@Schema(description = "类型")
	private MoneyRecordsType type;
	/**
	 * 金额
	 */
	@Schema(description = "金额")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal money;
	/**
	 * 新余额
	 */
	@Schema(description = "新余额")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal newBalance;

	@Schema(description = "订单号")
	private String orderNo;
	/**
	 * 旧余额
	 */
	@Schema(description = "旧余额")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal oldBalance;
	/**
	 * 备注
	 */
	@Schema(description = "备注")
	private String remark;
	/**
	 * 操作人
	 */
	@Schema(description = "操作人")
	private String operationUser;
	/**
	 * 创建时间
	 */
	@Schema(description = "创建时间")
	@JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
//	@JsonFormat(shape = JsonFormat.Shape.NATURAL)
	private Date createTime;

	public Long getCreateTimeLong () {return createTime!=null ? createTime.getTime() : null;}
}
