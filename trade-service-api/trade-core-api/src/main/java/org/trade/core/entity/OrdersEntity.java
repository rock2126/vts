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

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.models.auth.In;
import lombok.Data;
import io.swagger.v3.oas.annotations.media.Schema;
import java.math.BigDecimal;
import java.util.Date;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import org.trade.core.enums.*;
import org.trade.core.serialize.BigDecimalSerialize;
import java.io.Serializable;

/**
 * 订单 实体类
 *
 * @author trade
 * @since 2024-04-24
 */
@Data
@TableName("trade_orders")
@Schema(description = "Orders对象")
public class OrdersEntity implements Serializable {

	private static final long serialVersionUID = 1L;
	/**
	 * 主键
	 */
	@JsonSerialize(using = ToStringSerializer.class)
	@Schema(description = "主键")
	@TableId(value = "id", type = IdType.ASSIGN_ID)
	private Long id;

	/**
	 * 交易账户ID
	 */
	@JsonSerialize(using = ToStringSerializer.class)
	@Schema(description = "交易账户ID")
	private Long tradeAccountId;

	/**
	 * 用户ID
	 */
	@JsonSerialize(using = ToStringSerializer.class)
	@Schema(description = "用户ID")
	private Long userId;


	/**
	 * 持仓ID
	 */
	@Schema(description = "持仓ID")
	private String bagOrderIds;
	/**
	 * 执行订单ID
	 */
	@JsonSerialize(using = ToStringSerializer.class)
	@Schema(description = "执行订单ID")
	private Long executeOrderId;
	/**
	 * 交易品种
	 */
	@Schema(description = "交易品种")
	private String symbol;
	/**
	 * 订单模式
	 */
	@Schema(description = "订单模式")
	private OrderMode mode;
	/**
	 * 订单方向
	 */
	@Schema(description = "订单方向")
	private TradeDirection buySell;
	/**
	 * 订单类型
	 */
	@Schema(description = "订单类型")
	private OrderType type;
	/**
	 * 保证金类型
	 */
	@Schema(description = "保证金类型")
	private MarginType marginType;
	/**
	 * 订单保证金
	 */
	@Schema(description = "订单保证金")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal orderMargin;
	/**
	 * 订单数量
	 */
	@Schema(description = "订单数量")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal orderVolume;
	/**
	 * 成交量
	 */
	@Schema(description = "成交量")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal tradingVolume;
	/**
	 * 交易额
	 */
	@Schema(description = "交易额")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal tradeAmount;
	/**
	 * 成交价格
	 */
	@Schema(description = "成交价格")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal tradePrice;
	/**
	 * 限价价格
	 */
	@Schema(description = "限价价格")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal limitPrice;
	/**
	 * 手续费
	 */
	@Schema(description = "手续费")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal handlingFees;
	/**
	 * 盈亏
	 */
	@Schema(description = "盈亏")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal profit;
	/**
	 * 成交方向
	 */
	@Schema(description = "成交方向")
	private TradeType inOut;
	/**
	 * 过期时间
	 */
	@Schema(description = "过期时间")
	private Date expirationTime;
	/**
	 * 止盈
	 */
	@TableField(fill = FieldFill.INSERT_UPDATE)
	@Schema(description = "止盈")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal takeProfit;
	/**
	 * 止损
	 */
	@TableField(fill = FieldFill.INSERT_UPDATE)
	@Schema(description = "止损")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal stopLoss;
	/**
	 * 杠杆倍数
	 */
	@Schema(description = "杠杆倍数")
	private Integer leverageMultiple;
	/**
	 * 状态
	 */
	@Schema(description = "状态")
	private OrderStatus status;
	/**
	 * 备注
	 */
	@Schema(description = "备注")
	private String remark;
	/**
	 * 配置
	 */
	@Schema(description = "配置")
	private String conf;
	/**
	 * 创建原因
	 */
	@Schema(description = "创建原因")
	private OrderCreateReason createReason;
	/**
	 * 操作员ID
	 */
	@JsonSerialize(using = ToStringSerializer.class)
	@Schema(description = "操作员ID")
	private Long operatorId;
	/**
	 * 创建时间
	 */
	@Schema(description = "创建时间")
	@JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
	private Date createTime;
	/**
	 * 更新时间
	 */
	@TableField(exist = false)
	@Schema(description = "更新时间")
	@JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
	private Date updateTime;
	/**
	 * 完成时间
	 */
	@Schema(description = "完成时间")
	@JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
	private Date finishTime;

	// ============================= A-Book 对冲字段 ===========================

	/**
	 * LP 分配的订单 ID（ExecutionReport Tag 37）
	 */
	@Schema(description = "LP 分配的订单 ID")
	private String lpOrderId;

	/**
	 * LP 名称（ONEZERO / PRIMEXM 等）
	 */
	@Schema(description = "LP 名称")
	private String lpName;

	/**
	 * LP 执行状态
	 */
	@Schema(description = "LP 执行状态 0=未对冲 1=已发送 2=已成交 3=拒绝 4=部分成交")
	@TableField("hedge_status")
	private LpStatus lpStatus;

	/**
	 * LP 成交价格（ExecutionReport Tag 31）
	 */
	@Schema(description = "LP 成交价格")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal lpExecPrice;

	/**
	 * LP 原始回报（JSON 存储，调试用）
	 */
	@Schema(description = "LP 原始回报内容")
	private String lpResponse;

	/**
	 * 日志输出
	 * @return
	 */
	public String inputLog() {
		StringBuilder sb = new StringBuilder();
		sb.append("{");
		if (id != null) sb.append("\"id\":\"").append(id).append("\", ");
		if (tradeAccountId != null) sb.append("\"tradeAccountId\":\"").append(tradeAccountId).append("\", ");
		if (userId != null) sb.append("\"userId\":\"").append(userId).append("\", ");
		if (bagOrderIds != null) sb.append("\"bagOrderIds\":\"").append(bagOrderIds).append("\", ");
		if (executeOrderId != null) sb.append("\"executeOrderId\":\"").append(executeOrderId).append("\", ");
		if (symbol != null) sb.append("\"symbol\":\"").append(symbol).append("\", ");
		if (mode != null) sb.append("\"mode\":\"").append(mode).append("\", ");
		if (buySell != null) sb.append("\"buySell\":\"").append(buySell).append("\", ");
		if (type != null) sb.append("\"type\":\"").append(type).append("\", ");
		if (marginType != null) sb.append("\"marginType\":\"").append(marginType).append("\", ");
		if (orderMargin != null) sb.append("\"orderMargin\":\"").append(orderMargin).append("\", ");
		if (orderVolume != null) sb.append("\"orderVolume\":\"").append(orderVolume).append("\", ");
		if (tradingVolume != null) sb.append("\"tradingVolume\":\"").append(tradingVolume).append("\", ");
		if (tradePrice != null) sb.append("\"tradePrice\":\"").append(tradePrice).append("\", ");
		if (limitPrice != null) sb.append("\"limitPrice\":\"").append(limitPrice).append("\", ");
		if (handlingFees != null) sb.append("\"handlingFees\":\"").append(handlingFees).append("\", ");
		if (profit != null) sb.append("\"profit\":\"").append(profit).append("\", ");
		if (inOut != null) sb.append("\"inOut\":\"").append(inOut).append("\", ");
		if (expirationTime != null) sb.append("\"expirationTime\":\"").append(expirationTime).append("\", ");
		if (takeProfit != null) sb.append("\"takeProfit\":\"").append(takeProfit).append("\", ");
		if (stopLoss != null) sb.append("\"stopLoss)\":\"").append(stopLoss).append("\", ");
		if (leverageMultiple != null) sb.append("\"leverageMultiple\":\"").append(leverageMultiple).append("\", ");
		if (status != null) sb.append("\"status\":\"").append(status).append("\", ");
		if (remark != null) sb.append("\"remark\":\"").append(remark).append("\", ");
		if (createReason != null) sb.append("\"createReason\":\"").append(createReason).append("\", ");
		if (operatorId != null) sb.append("\"operatorId\":\"").append(operatorId).append("\", ");
		if (createTime != null) sb.append("\"createTime\":\"").append(createTime).append("\", ");
		if (updateTime != null) sb.append("\"updateTime\":\"").append(updateTime).append("\", ");
		if (finishTime != null) sb.append("\"finishTime\":\"").append(finishTime).append("\"");
		sb.append("}");
		return sb.toString();
	}
}
