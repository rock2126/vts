package org.trade.core.vo.save;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.trade.core.enums.MarginType;
import org.trade.core.enums.OrderCreateReason;
import org.trade.core.enums.OrderType;
import org.trade.core.enums.TradeDirection;
import org.trade.core.serialize.BigDecimalSerialize;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.math.BigDecimal;

@Data
@ApiModel(value = "根据保证金创建订单", description = "根据保证金创建订单 ")
public class OrderMarginCreateVO implements Serializable {

	private static final long serialVersionUID = 1L;

	/**
	 * 持仓订单号
	 */
	@JsonSerialize(using = ToStringSerializer.class)
	@ApiModelProperty(value = "携带持仓订单号则为平仓单，只需要传递持仓单号、交易账户ID、订单数量、订单类型和反向订单方向，其他参数无效")
	private Long executeOrderId;

	/**
	 * 交易账户ID
	 */
	@NotNull
	@JsonSerialize(using = ToStringSerializer.class)
	@ApiModelProperty(value = "交易账户ID", required = true)
	private Long tradeAccountId;
	/**
	 * 交易品种
	 */
	@NotBlank
	@ApiModelProperty(value = "交易品种", required = true)
	private String symbol;
	/**
	 * 订单方向
	 */
	@NotNull
	@ApiModelProperty(value = "订单方向", required = true)
	private TradeDirection buySell;
	/**
	 * 订单类型
	 */
	@NotNull
	@ApiModelProperty(value = "订单类型", required = true)
	private OrderType type;
	/**
	 * 保证金类型
	 */
	@ApiModelProperty(value = "保证金类型", required = true)
	private MarginType marginType;
	/**
	 * 限价价格
	 */
	@ApiModelProperty(value = "限价价格")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal limitPrice;
	/**
	 * 订单保证金
	 */
	@NotNull
	@ApiModelProperty(value = "订单保证金", required = true)
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal baseMargin;
	/**
	 * 止盈
	 */
	@ApiModelProperty(value = "止盈")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal takeProfit;
	/**
	 * 止损
	 */
	@ApiModelProperty(value = "止损")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal stopLoss;
	/**
	 * 杠杆倍数
	 */
	@ApiModelProperty(value = "杠杆倍数")
	private Integer leverageMultiple;
	/**
	 * 创建原因
	 */
	@ApiModelProperty(value = "创建原因")
	private OrderCreateReason createReason;

}
