package org.trade.follow.vo.detail;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.springblade.common.serialize.BigDecimalSerialize;

import java.io.Serializable;
import java.math.BigDecimal;

@Data
public class SymbolStatisticsVO implements Serializable {


	@ApiModelProperty(value = "品种名称")
	private String symbol;

	@ApiModelProperty(value = "比例")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal rate;
	@ApiModelProperty(value = "交易次数")
	private Integer tradeCount;

	@ApiModelProperty(value = "跟单盈亏")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal profit;



}
