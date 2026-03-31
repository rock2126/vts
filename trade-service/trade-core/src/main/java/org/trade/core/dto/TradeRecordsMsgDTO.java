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
package org.trade.core.dto;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import org.trade.core.enums.MarginType;
import org.trade.core.enums.OrderMode;
import org.trade.core.enums.OrderType;
import org.trade.core.enums.TradeDirection;
import org.trade.core.serialize.BigDecimalSerialize;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 成交记录 数据传输对象实体类
 *
 * @author trade
 * @since 2024-04-24
 */
@Data
public class TradeRecordsMsgDTO implements Serializable {
	private static final long serialVersionUID = 1L;

	/**
	 * 交易账户ID
	 */
	@JsonSerialize(using = ToStringSerializer.class)
	@Schema(description = "交易账户ID")
	private Long tradeAccountId;
	/**
	 * 交易账户组ID
	 */
	@JsonSerialize(using = ToStringSerializer.class)
	@Schema(description = "交易账户组ID")
	private Long tradeAccountGroupId;
	/**
	 * 委托单ID
	 */
	@JsonSerialize(using = ToStringSerializer.class)
	@Schema(description = "委托单ID")
	private Long orderId;

	@JsonSerialize(using = ToStringSerializer.class)
	@Schema(description = "用户ID")
	private Long userId;
	/**
	 * 持仓单ID
	 */
	@Schema(description = "持仓单ID")
	private Long bagOrderId;
	/**
	 * 执行订单ID
	 */
	@JsonSerialize(using = ToStringSerializer.class)
	@Schema(description = "执行订单ID")
	private Long executeOrderId;

	@JsonSerialize(using = ToStringSerializer.class)
	@Schema(description = "品种组ID")
	private Long symbolGroupId;

	@Schema(description = "品种组名称")
	private String symbolGroupName;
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
	 * 汇率
	 */
	@Schema(description = "汇率")
	private String exchangeRate;
	/**
	 * 订单数量
	 */
	@Schema(description = "订单数量")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal orderVolume;
	/**
	 * 成交数量
	 */
	@Schema(description = "成交数量")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal tradeVolume;
	/**
	 * 交易额
	 */
	@Schema(description = "交易额")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal tradeAmount;
	/**
	 * 杠杆倍数
	 */
	@Schema(description = "杠杆倍数")
	private Integer leverageMultiple;
	/**
	 * 手续费
	 */
	@Schema(description = "手续费")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal handlingFees;
	/**
	 * 限价价格
	 */
	@Schema(description = "限价价格")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal limitPrice;
	/**
	 * 配置
	 */
	@Schema(description = "配置")
	private String conf;
}
