package org.trade.core.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 采集交易额
 *
 * @author trade
 * @since 2024-04-24
 */
@Data
public class CollectTradeAmountVO implements Serializable {
	private static final long serialVersionUID = 1L;

	/**
	 * 交易次数
	 */
	@ApiModelProperty(value = "交易次数")
	private Integer tradeCount;

	/**
	 * 交易额
	 */
	@ApiModelProperty(value = "交易额")
	private BigDecimal tradeAmount;

}
