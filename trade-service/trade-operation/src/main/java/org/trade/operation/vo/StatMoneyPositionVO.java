package org.trade.operation.vo;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.springblade.common.serialize.BigDecimalSerialize;

import java.math.BigDecimal;

/**
 * Created by lwb on 2024/8/25.
 */
@Data
@ApiModel(value = "统计头寸", description = "统计头寸")
public class StatMoneyPositionVO {

	@ApiModelProperty(value = "交易品种")
	private String symbol;

	@ApiModelProperty(value = "合约大小")
	private String contractSize;

	@ApiModelProperty(value = "多头交易量")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal bullish;

	@ApiModelProperty(value = "空头交易量")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal shortSelling;

	@ApiModelProperty(value = "多头均价")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal bullishAvg;

	@ApiModelProperty(value = "空头均价")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal shortSellingAvg;

	@ApiModelProperty(value = "多头合约价值")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal bullishWeight;

	@ApiModelProperty(value = "空头合约价值")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal shortSellingWeight;

	@ApiModelProperty(value = "盈亏")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal profit;

	@ApiModelProperty(value = "总交易量")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal totalVolume;

//	@ApiModelProperty(value = "")
//	@JsonSerialize(using = BigDecimalSerialize.class)
//	private BigDecimal bullish_sum;
//
//	@ApiModelProperty(value = "总交易量")
//	@JsonSerialize(using = BigDecimalSerialize.class)
//	private BigDecimal short_selling_sum;

}
