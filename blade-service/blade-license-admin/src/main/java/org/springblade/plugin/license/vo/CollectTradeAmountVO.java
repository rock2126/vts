package org.springblade.plugin.license.vo;

import io.swagger.v3.oas.annotations.media.Schema;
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
	@Schema(description = "交易次数")
	private Integer tradeCount;

	/**
	 * 交易额
	 */
	@Schema(description = "交易额")
	private BigDecimal tradeAmount;

}
