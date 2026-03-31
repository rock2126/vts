package org.trade.core.vo;


import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import jakarta.validation.constraints.NotNull;
import java.io.Serializable;
import java.math.BigDecimal;

@Data
@Schema(description = "交易账户启用跟单", description = "交易账户启用跟单 ")
public class AccountUnsealFollowVO implements Serializable {

	private static final long serialVersionUID = 1L;

	/**
	 * 交易账户ID
	 */
	@NotNull
	@JsonSerialize(using = ToStringSerializer.class)
	@Schema(description = "交易账户ID", requiredMode = Schema.RequiredMode.REQUIRED)
	private Long accountId;

	/**
	 * 止盈
	 */
	@NotNull
	@Schema(description = "止盈", requiredMode = Schema.RequiredMode.REQUIRED)
	private BigDecimal takeProfit;

	/**
	 * 止损
	 */
	@NotNull
	@Schema(description = "止损", requiredMode = Schema.RequiredMode.REQUIRED)
	private BigDecimal stopLoss;

	/**
	 * 盈亏
	 */
	@NotNull
	@Schema(description = "盈亏", requiredMode = Schema.RequiredMode.REQUIRED)
	private BigDecimal profit;

}
