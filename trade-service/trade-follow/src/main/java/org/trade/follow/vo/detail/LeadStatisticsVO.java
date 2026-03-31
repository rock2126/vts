package org.trade.follow.vo.detail;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import org.springblade.common.serialize.BigDecimalSerialize;

import java.io.Serializable;
import java.math.BigDecimal;

@Data
public class LeadStatisticsVO implements Serializable {


	@Schema(description = "胜率")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal winRate;

	@Schema(description = "总收益率")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal earningRateTotal;
	@Schema(description = "带单盈亏")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal leadProfit;

	@Schema(description = "跟单盈亏")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal followerProfit;

	@Schema(description = "回撤率")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal retracementRate;

	@Schema(description = "平均每笔收益率")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal averageProfitRate;

}
