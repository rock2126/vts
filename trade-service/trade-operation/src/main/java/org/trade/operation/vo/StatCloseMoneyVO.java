package org.trade.operation.vo;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import org.springblade.common.serialize.BigDecimalSerialize;

import java.math.BigDecimal;

/**
 * Created by lwb on 2024/9/5.
 */
@Data
@Schema(description = "平台结算金额", description = "平台结算金额")
public class StatCloseMoneyVO {

	@Schema(description = "日期时间")
	private String showDateStr;

	@Schema(description = "手续费")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal handlingFees;

	@Schema(description = "隔夜费")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal interestFees;

	@Schema(description = "盈亏")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal profit;

}
