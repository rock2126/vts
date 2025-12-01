package org.trade.market.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 保存K线
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(value = "保存K线", description = "保存K线")
public class SaveKlineVO implements Serializable {
	private static final long serialVersionUID = 1L;

	/** 时间戳 */
	@ApiModelProperty(value = "时间戳")
	private Long timestamp;

	/** 本阶段开盘价 */
	@ApiModelProperty(value = "本阶段开盘价")
	private BigDecimal open;

	/** 本阶段最高价 */
	@ApiModelProperty(value = "本阶段最高价")
	private BigDecimal high;

	/** 本阶段最低价 */
	@ApiModelProperty(value = "本阶段最低价")
	private BigDecimal low;

	/** 本阶段收盘价 */
	@ApiModelProperty(value = "本阶段收盘价")
	private BigDecimal close;
}
