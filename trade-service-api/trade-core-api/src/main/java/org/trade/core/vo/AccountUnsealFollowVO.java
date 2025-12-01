package org.trade.core.vo;


import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.math.BigDecimal;

@Data
@ApiModel(value = "交易账户启用跟单", description = "交易账户启用跟单 ")
public class AccountUnsealFollowVO implements Serializable {

	private static final long serialVersionUID = 1L;

	/**
	 * 交易账户ID
	 */
	@NotNull
	@JsonSerialize(using = ToStringSerializer.class)
	@ApiModelProperty(value = "交易账户ID", required = true)
	private Long accountId;

	/**
	 * 止盈
	 */
	@NotNull
	@ApiModelProperty(value = "止盈", required = true)
	private BigDecimal takeProfit;

	/**
	 * 止损
	 */
	@NotNull
	@ApiModelProperty(value = "止损", required = true)
	private BigDecimal stopLoss;

	/**
	 * 盈亏
	 */
	@NotNull
	@ApiModelProperty(value = "盈亏", required = true)
	private BigDecimal profit;

}
