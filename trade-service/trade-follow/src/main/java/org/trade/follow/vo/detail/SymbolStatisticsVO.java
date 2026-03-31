package org.trade.follow.vo.detail;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import org.springblade.common.serialize.BigDecimalSerialize;

import java.io.Serializable;
import java.math.BigDecimal;

@Data
public class SymbolStatisticsVO implements Serializable {


	@Schema(description = "品种名称")
	private String symbol;

	@Schema(description = "比例")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal rate;
	@Schema(description = "交易次数")
	private Integer tradeCount;

	@Schema(description = "跟单盈亏")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal profit;



}
