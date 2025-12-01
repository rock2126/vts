package org.trade.follow.vo.detail;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.springblade.common.serialize.BigDecimalSerialize;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Data
public class LeadProfitStatisticsVO implements Serializable {

	/**
	 * 收益率
	 */
	public List<EarningRateVO> earningRates;
	/**
	 * 盈亏额
	 */
	private List<ProfitAmount> profitAmounts;

	@Data
	public static class ProfitAmount {

		/**
		 * 日期
		 */
		@ApiModelProperty(value = "日期")
		public LocalDate date;
		/**
		 * 盈亏额
		 */
		@ApiModelProperty(value = "盈亏额")
		@JsonSerialize(using = BigDecimalSerialize.class)
		private BigDecimal profitAmount;

		public ProfitAmount(LocalDate date, BigDecimal profitAmount) {
			this.date = date;
			this.profitAmount = profitAmount;
		}
	}


}
