package org.trade.core.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 采集交易额参数
 *
 * @author trade
 * @since 2024-04-24
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class CollectTradeAmountParamVO implements Serializable {
	private static final long serialVersionUID = 1L;

	/**
	 * 开始时间
	 */
	@ApiModelProperty(value = "开始时间")
	private LocalDateTime startTime;

	/**
	 * 结束时间
	 */
	@ApiModelProperty(value = "结束时间")
	private LocalDateTime endTime;

}
