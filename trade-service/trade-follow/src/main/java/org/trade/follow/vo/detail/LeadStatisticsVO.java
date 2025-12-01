package org.trade.follow.vo.detail;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.springblade.common.serialize.BigDecimalSerialize;

import java.io.Serializable;
import java.math.BigDecimal;

@Data
public class LeadStatisticsVO implements Serializable {


	@ApiModelProperty(value = "胜率")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal winRate;

	@ApiModelProperty(value = "总收益率")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal earningRateTotal;
	@ApiModelProperty(value = "带单盈亏")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal leadProfit;

	@ApiModelProperty(value = "跟单盈亏")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal followerProfit;

	@ApiModelProperty(value = "回撤率")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal retracementRate;

	@ApiModelProperty(value = "平均每笔收益率")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal averageProfitRate;

}
