package org.trade.core.vo;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.trade.core.enums.TradeType;
import org.trade.core.serialize.BigDecimalSerialize;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 成交记录 out 统计
 *
 * @author trade
 * @since 2024-04-24
 */
@Data
public class TradeRecordCountVO implements Serializable {
	private static final long serialVersionUID = 1L;

	/**
	 * 委托订单ID
	 */
	@ApiModelProperty(value = "委托订单ID")
//	@JsonSerialize(using = ToStringSerializer.class)
	private Long orderId;
	/**
	 * 持仓订单ID
	 */
	@ApiModelProperty(value = "持仓订单ID")
//	@JsonSerialize(using = ToStringSerializer.class)
	private Long bagOrderId;
	/**
	 * 成交量
	 */
	@ApiModelProperty(value = "成交量")
//	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal tradingVolume;
	/**
	 * 盈亏
	 */
	@ApiModelProperty(value = "盈亏")
//	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal profit;
	/**
	 * 手续费
	 */
	@ApiModelProperty(value = "手续费")
//	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal handlingFees;
	/**
	 * 库存费
	 */
	@ApiModelProperty(value = "库存费")
//	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal interestFees;
	/**
	 * 开仓均价
	 */
	@ApiModelProperty(value = "开仓均价")
//	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal startPrice;
	/**
	 * 成交均价
	 */
	@ApiModelProperty(value = "成交均价")
//	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal tradePrice;

}
