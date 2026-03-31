package org.trade.operation.vo;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import org.springblade.common.serialize.BigDecimalSerialize;

import java.math.BigDecimal;

/**
 * Created by lwb on 2024/8/25.
 */
@Data
@Schema(description = "统计头寸", description = "统计头寸")
public class StatMoneyPositionVO {

	@Schema(description = "交易品种")
	private String symbol;

	@Schema(description = "合约大小")
	private String contractSize;

	@Schema(description = "多头交易量")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal bullish;

	@Schema(description = "空头交易量")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal shortSelling;

	@Schema(description = "多头均价")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal bullishAvg;

	@Schema(description = "空头均价")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal shortSellingAvg;

	@Schema(description = "多头合约价值")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal bullishWeight;

	@Schema(description = "空头合约价值")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal shortSellingWeight;

	@Schema(description = "盈亏")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal profit;

	@Schema(description = "总交易量")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal totalVolume;

//	@Schema(description = "")
//	@JsonSerialize(using = BigDecimalSerialize.class)
//	private BigDecimal bullish_sum;
//
//	@Schema(description = "总交易量")
//	@JsonSerialize(using = BigDecimalSerialize.class)
//	private BigDecimal short_selling_sum;

}
