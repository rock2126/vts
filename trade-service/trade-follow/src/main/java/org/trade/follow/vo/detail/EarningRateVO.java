package org.trade.follow.vo.detail;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springblade.common.serialize.BigDecimalSerialize;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class EarningRateVO {

	/**
	 * 日期
	 */
	@Schema(description = "日期")
	public LocalDate date;
	/**
	 * 收益率
	 */
	@Schema(description = "收益率")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal earningRate;
}
