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
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import java.math.BigDecimal;
import java.util.Date;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.NoArgsConstructor;
import org.trade.core.enums.OrderMode;
import org.trade.core.enums.TradeDirection;
import org.trade.core.enums.TradeType;
import org.trade.core.serialize.BigDecimalSerialize;

import java.io.Serializable;

/**
 * 成交记录 实体类
 *
 * @author trade
 * @since 2024-04-24
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@TableName("trade_records")
@ApiModel(value = "TradeRecords对象", description = "成交记录")
public class TradeRecordsEntity implements Serializable {

	private static final long serialVersionUID = 1L;
	/**
	 * 主键
	 */
	@JsonSerialize(using = ToStringSerializer.class)
	@ApiModelProperty(value = "主键")
	@TableId(value = "id", type = IdType.ASSIGN_ID)
	private Long id;

	/**
	 * 交易账户ID
	 */
	@ApiModelProperty(value = "交易账户ID")
	@JsonSerialize(using = ToStringSerializer.class)
	private Long tradeAccountId;

	/**
	 * 用户ID
	 */
	@JsonSerialize(using = ToStringSerializer.class)
	@ApiModelProperty(value = "用户ID")
	private Long userId;
	/**
	 * 订单ID
	 */
	@ApiModelProperty(value = "订单ID")
	@JsonSerialize(using = ToStringSerializer.class)
	private Long orderId;
	/**
	 * 持仓订单ID
	 */
	@ApiModelProperty(value = "持仓订单ID")
	@JsonSerialize(using = ToStringSerializer.class)
	private Long bagOrderId;
	/**
	 * 交易品种
	 */
	@ApiModelProperty(value = "交易品种")
	private String symbol;
	/**
	 * 订单模式
	 */
	@ApiModelProperty(value = "订单模式")
	private OrderMode mode;
	/**
	 * 订单方向
	 */
	@ApiModelProperty(value = "订单方向")
	private TradeDirection buySell;
	/**
	 * 成交量
	 */
	@ApiModelProperty(value = "成交量")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal tradingVolume;
	/**
	 * 交易额
	 */
	@ApiModelProperty(value = "交易额")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal tradeAmount;
	/**
	 * 开仓价格
	 */
	@ApiModelProperty(value = "开仓价格")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal startPrice;
	/**
	 * 成交价格
	 */
	@ApiModelProperty(value = "成交价格")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal tradePrice;
	/**
	 * 价格id
	 */
	@ApiModelProperty(value = "价格id")
	private String priceValueId;
	/**
	 * 成交方向
	 */
	@ApiModelProperty(value = "成交方向")
	private TradeType inOut;
	/**
	 * 杠杆倍数
	 */
	@ApiModelProperty(value = "杠杆倍数")
	private Integer leverageMultiple;
	/**
	 * 盈亏
	 */
	@ApiModelProperty(value = "盈亏")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal profit;
	/**
	 * 汇率
	 */
	@ApiModelProperty(value = "汇率")
	private String exchangeRate;
	/**
	 * 手续费
	 */
	@ApiModelProperty(value = "手续费")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal handlingFees;
	/**
	 * 库存费
	 */
	@ApiModelProperty(value = "库存费")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal interestFees;
	/**
	 * 备注
	 */
	@ApiModelProperty(value = "备注")
	private String remark;
	/**
	 * 创建时间
	 */
	@ApiModelProperty(value = "创建时间")
	@JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
	private Date createTime;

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
		if (orderId != null) sb.append("\"orderId\":\"").append(orderId).append("\", ");
		if (bagOrderId != null) sb.append("\"bagOrderId\":\"").append(bagOrderId).append("\", ");
		if (symbol != null) sb.append("\"symbol\":\"").append(symbol).append("\", ");
		if (mode != null) sb.append("\"mode\":\"").append(mode).append("\", ");
		if (buySell != null) sb.append("\"buySell\":\"").append(buySell).append("\", ");
		if (tradingVolume != null) sb.append("\"tradingVolume\":\"").append(tradingVolume).append("\", ");
		if (startPrice != null) sb.append("\"startPrice\":\"").append(startPrice).append("\", ");
		if (tradePrice != null) sb.append("\"tradePrice\":\"").append(tradePrice).append("\", ");
		if (priceValueId != null) sb.append("\"priceValueId\":\"").append(priceValueId).append("\", ");
		if (inOut != null) sb.append("\"inOut\":\"").append(inOut).append("\", ");
		if (leverageMultiple != null) sb.append("\"leverageMultiple\":\"").append(leverageMultiple).append("\", ");
		if (profit != null) sb.append("\"profit\":\"").append(profit).append("\", ");
		if (exchangeRate != null) sb.append("\"exchangeRate\":\"").append(exchangeRate).append("\", ");
		if (handlingFees != null) sb.append("\"handlingFees\":\"").append(handlingFees).append("\", ");
		if (interestFees != null) sb.append("\"interestFees\":\"").append(interestFees).append("\", ");
		if (createTime != null) sb.append("\"createTime\":\"").append(createTime).append("\"");
		sb.append("}");
		return sb.toString();
	}
}
