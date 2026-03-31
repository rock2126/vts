package org.trade.core.vo.save;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import org.trade.core.serialize.BigDecimalSerialize;

import jakarta.validation.constraints.NotNull;
import java.io.Serializable;
import java.math.BigDecimal;

@Data
@Schema(description = "修改持仓单止盈止损", description = "修改持仓单止盈止损 ")
public class StopProfitLossVO implements Serializable {

	private static final long serialVersionUID = 1L;

	/**
	 * 持仓订单号
	 */
	@NotNull(message = "{param.not_null}")
	@JsonSerialize(using = ToStringSerializer.class)
	@Schema(description = "持仓订单号")
	private Long bagOrderId;
	/**
	 * 止盈
	 */
	@Schema(description = "止盈")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal takeProfit;
	/**
	 * 止损
	 */
	@Schema(description = "止损")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal stopLoss;

}
