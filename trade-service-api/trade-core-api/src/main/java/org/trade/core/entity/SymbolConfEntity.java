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
import lombok.Data;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import java.math.BigDecimal;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import org.trade.core.enums.*;
import org.trade.core.serialize.BigDecimalSerialize;

import java.io.Serializable;

/**
 * 交易品种配置 实体类
 *
 * @author trade
 * @since 2024-04-26
 */
@Data
@TableName("trade_symbol_conf")
@ApiModel(value = "SymbolConf对象", description = "交易品种配置")
public class SymbolConfEntity implements Serializable {

	private static final long serialVersionUID = 1L;
	/**
	 * 主键
	 */
	@JsonSerialize(using = ToStringSerializer.class)
	@ApiModelProperty(value = "主键")
	@TableId(value = "id", type = IdType.ASSIGN_ID)
	private Long id;

	/**
	 * 常规-市场深度
	 */
	@ApiModelProperty(value = "常规-市场深度")
	private Integer depthOfMarket;
	/**
	 * 常规-点差配置（JSON） {"type":"fixed"，"fixed":{"buy":10,"sell":10},"float":{"buy":11,"sell":12}}
	 */
	@ApiModelProperty(value = "常规-点差配置（JSON）{\"type\":\"fixed\"，\"fixed\":{\"buy\":10,\"sell\":10},\"float\":{\"buy\":11,\"sell\":12}}")
	private String spreadConf;
	/**
	 * 货币-基础货币
	 */
	@ApiModelProperty(value = "货币-基础货币")
	private String baseCurrency;
	/**
	 * 货币-基础货币小数位
	 */
	@ApiModelProperty(value = "货币-基础货币小数位")
	private Integer baseCurrencyDecimal;
	/**
	 * 货币-盈利货币
	 */
	@ApiModelProperty(value = "货币-盈利货币")
	private String profitCurrency;
	/**
	 * 货币-盈利货币小数位
	 */
	@ApiModelProperty(value = "货币-盈利货币小数位")
	private Integer profitCurrencyDecimal;
	/**
	 * 货币-预付款货币
	 */
	@ApiModelProperty(value = "货币-预付款货币")
	private String prepaymentCurrency;
	/**
	 * 货币-预付款货币小数位
	 */
	@ApiModelProperty(value = "货币-预付款货币小数位")
	private Integer prepaymentCurrencyDecimal;
	/**
	 * 交易-合约大小
	 */
	@ApiModelProperty(value = "交易-合约大小")
	private Integer contractSize;
	/**
	 * 交易-计算类型
	 */
	@ApiModelProperty(value = "交易-计算类型")
	private SymbolCalculationType calculationType;
	/**
	 * 交易-交易许可
	 */
	@ApiModelProperty(value = "交易-交易许可")
	private TradeLicense tradeLicense;
	/**
	 * 交易-订单类型
	 */
	@ApiModelProperty(value = "交易-订单类型")
	private String orderType;
	/**
	 * 交易-报价大小
	 */
	@ApiModelProperty(value = "交易-报价大小")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal quotationSize;
	/**
	 * 交易-GTC
	 */
	@ApiModelProperty(value = "交易-GTC")
	private SymbolGTC gtc;
	/**
	 * 交易-限价和停损级别
	 */
	@ApiModelProperty(value = "交易-限价和停损级别")
	private Integer limitStopLevel;
	/**
	 * 交易-最高报价延迟
	 */
	@ApiModelProperty(value = "交易-最高报价延迟")
	private Integer quotationDelay;
	/**
	 * 交易量-最小单量
	 */
	@ApiModelProperty(value = "交易量-最小单量")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal minTrade;
	/**
	 * 交易量-最大单量
	 */
	@ApiModelProperty(value = "交易量-最大单量")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal maxTrade;
	/**
	 * 交易量-步长
	 */
	@ApiModelProperty(value = "交易量-步长")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal tradeStep;
	/**
	 * 交易量-限制
	 */
	@ApiModelProperty(value = "交易量-限制")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal tradeLimit;
	/**
	 * 交易量-最大名义价值
	 */
	@ApiModelProperty(value = "交易量-最大名义价值")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal nominalValue;
	/**
	 * 预付款配置（JSON） {"mode":"fixed_margin","fixed_margin":{"initial_margin":1000,"locked_position_margin":2000,"is_unilateral":true},"fixed_leverage":{"leverage_multiple":100,"is_unilateral":true},"float_leverage":{"type":"volume/nominal","min_lever":1,"max_lever":100,"is_unilateral":true,"lever_grade":[{"lever_start_value":1,"lever_end_value":50,"bag_nominal_value":10000},{"lever_start_value":51,"lever_end_value":80,"bag_nominal_value":20000},{"lever_start_value":81,"lever_end_value":100,"bag_nominal_value":30000}]}}
	 */
	@ApiModelProperty(value = "预付款配置（JSON）{\"mode\":\"fixed_margin\",\"fixed_margin\":{\"initial_margin\":1000,\"locked_position_margin\":2000,\"is_unilateral\":true},\"fixed_leverage\":{\"leverage_multiple\":100,\"is_unilateral\":true},\"float_leverage\":{\"type\":\"volume/nominal\",\"min_lever\":1,\"max_lever\":100,\"is_unilateral\":true,\"lever_grade\":[{\"lever_start_value\":1,\"lever_end_value\":50,\"bag_nominal_value\":10000},{\"lever_start_value\":51,\"lever_end_value\":80,\"bag_nominal_value\":20000},{\"lever_start_value\":81,\"lever_end_value\":100,\"bag_nominal_value\":30000}]}}")
	private String prepaymentConf;
	/**
	 * 启用库存费
	 */
	@ApiModelProperty(value = "启用库存费")
	private Boolean enableHoldingCost;
	/**
	 * 库存费配置（JSON） {"isEnable":true,"isHoliday":true,"type":"percentage","buyBag":100,"sellBag":100,"days":10,"multiplier":{"MONDAY":1,"TUESDAY":1,"WEDNESDAY":1,"THURSDAY":1,"FRIDAY":1,"SATURDAY":1,"SUNDAY":1}}
	 */
	@ApiModelProperty(value = "库存费配置（JSON）{\"isEnable\":true,\"isHoliday\":true,\"type\":\"percentage\",\"buyBag\":100,\"sellBag\":100,\"days\":10,\"multiplier\":{\"MONDAY\":1,\"TUESDAY\":1,\"WEDNESDAY\":1,\"THURSDAY\":1,\"FRIDAY\":1,\"SATURDAY\":1,\"SUNDAY\":1}}")
	private String holdingCostConf;

	/**
	 * 交易时间（JSON） {"MONDAY":{"isAlone":true,"price":[{"start":"00:00","end":"04:55"},{"start":"06:00","end":"23:59"}],"trade":[{"start":"00:00","end":"04:55"},{"start":"06:00","end":"23:59"}]},"TUESDAY":{"isAlone":true,"price":[{"start":"00:00","end":"04:55"},{"start":"06:00","end":"23:59"}],"trade":[{"start":"00:00","end":"04:55"},{"start":"06:00","end":"23:59"}]},"WEDNESDAY":{"isAlone":true,"price":[{"start":"00:00","end":"04:55"},{"start":"06:00","end":"23:59"}],"trade":[{"start":"00:00","end":"04:55"},{"start":"06:00","end":"23:59"}]},"THURSDAY":{"isAlone":true,"price":[{"start":"00:00","end":"04:55"},{"start":"06:00","end":"23:59"}],"trade":[{"start":"00:00","end":"04:55"},{"start":"06:00","end":"23:59"}]},"FRIDAY":{"isAlone":true,"price":[{"start":"00:00","end":"04:55"},{"start":"06:00","end":"23:59"}],"trade":[{"start":"00:00","end":"04:55"},{"start":"06:00","end":"23:59"}]},"SATURDAY":{"isAlone":true,"price":[{"start":"00:00","end":"04:55"},{"start":"06:00","end":"23:59"}],"trade":[{"start":"00:00","end":"04:55"},{"start":"06:00","end":"23:59"}]},"SUNDAY":{"isAlone":true,"price":[{"start":"07:00","end":"23:59"}],"trade":[{"start":"07:00","end":"23:59"}]},}
	 */
	@ApiModelProperty(value = "交易时间（JSON）{\"MONDAY\":{\"isAlone\":true,\"price\":[{\"start\":\"00:00\",\"end\":\"04:55\"},{\"start\":\"06:00\",\"end\":\"23:59\"}],\"trade\":[{\"start\":\"00:00\",\"end\":\"04:55\"},{\"start\":\"06:00\",\"end\":\"23:59\"}]},\"TUESDAY\":{\"isAlone\":true,\"price\":[{\"start\":\"00:00\",\"end\":\"04:55\"},{\"start\":\"06:00\",\"end\":\"23:59\"}],\"trade\":[{\"start\":\"00:00\",\"end\":\"04:55\"},{\"start\":\"06:00\",\"end\":\"23:59\"}]},\"WEDNESDAY\":{\"isAlone\":true,\"price\":[{\"start\":\"00:00\",\"end\":\"04:55\"},{\"start\":\"06:00\",\"end\":\"23:59\"}],\"trade\":[{\"start\":\"00:00\",\"end\":\"04:55\"},{\"start\":\"06:00\",\"end\":\"23:59\"}]},\"THURSDAY\":{\"isAlone\":true,\"price\":[{\"start\":\"00:00\",\"end\":\"04:55\"},{\"start\":\"06:00\",\"end\":\"23:59\"}],\"trade\":[{\"start\":\"00:00\",\"end\":\"04:55\"},{\"start\":\"06:00\",\"end\":\"23:59\"}]},\"FRIDAY\":{\"isAlone\":true,\"price\":[{\"start\":\"00:00\",\"end\":\"04:55\"},{\"start\":\"06:00\",\"end\":\"23:59\"}],\"trade\":[{\"start\":\"00:00\",\"end\":\"04:55\"},{\"start\":\"06:00\",\"end\":\"23:59\"}]},\"SATURDAY\":{\"isAlone\":true,\"price\":[{\"start\":\"00:00\",\"end\":\"04:55\"},{\"start\":\"06:00\",\"end\":\"23:59\"}],\"trade\":[{\"start\":\"00:00\",\"end\":\"04:55\"},{\"start\":\"06:00\",\"end\":\"23:59\"}]},\"SUNDAY\":{\"isAlone\":true,\"price\":[{\"start\":\"07:00\",\"end\":\"23:59\"}],\"trade\":[{\"start\":\"07:00\",\"end\":\"23:59\"}]},}")
	private String tradeTimeConf;
	/**
	 * 报价配置（JSON） {"ordinary":0,"filterNum":1,"discard":0,"minSpread":0,"maxSpread":0}
	 */
	@ApiModelProperty(value = "报价配置（JSON）{\"ordinary\":0,\"filterNum\":1,\"discard\":0,\"minSpread\":0,\"maxSpread\":0}")
	private String quotationConf;
	/**
	 * 手续费配置（JSON） {"type":"trade_vol""trade_vol":[{"from":0,"to":10,"compute_mode":"currency","market_fee":10,"limit_fee":10,"min_value":0,"max_value":10}],"trade_hand":[{"from":0,"to":10,"compute_mode":"percentage","market_fee":10,"limit_fee":10,"min_value":0,"max_value":10}]}
	 */
	@ApiModelProperty(value = "手续费配置（JSON）{\"type\":\"trade_vol\"\"trade_vol\":[{\"from\":0,\"to\":10,\"compute_mode\":\"currency\",\"market_fee\":10,\"limit_fee\":10,\"min_value\":0,\"max_value\":10}],\"trade_hand\":[{\"from\":0,\"to\":10,\"compute_mode\":\"percentage\",\"market_fee\":10,\"limit_fee\":10,\"min_value\":0,\"max_value\":10}]}")
	private String transactionFeeConf;

}
