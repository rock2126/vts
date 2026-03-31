package org.trade.core.vo.save;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import org.trade.core.enums.MarginType;
import org.trade.core.enums.OrderCreateReason;
import org.trade.core.enums.OrderType;
import org.trade.core.enums.TradeDirection;
import org.trade.core.serialize.BigDecimalSerialize;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.io.Serializable;
import java.math.BigDecimal;

@Data
@Schema(description = "根据保证金创建订单", description = "根据保证金创建订单 ")
public class OrderMarginCreateVO implements Serializable {

	private static final long serialVersionUID = 1L;

	/**
	 * 持仓订单号
	 */
	@JsonSerialize(using = ToStringSerializer.class)
	@Schema(description = "携带持仓订单号则为平仓单，只需要传递持仓单号、交易账户ID、订单数量、订单类型和反向订单方向，其他参数无效")
	private Long executeOrderId;

	/**
	 * 交易账户ID
	 */
	@NotNull
	@JsonSerialize(using = ToStringSerializer.class)
	@Schema(description = "交易账户ID", requiredMode = Schema.RequiredMode.REQUIRED)
	private Long tradeAccountId;
	/**
	 * 交易品种
	 */
	@NotBlank
	@Schema(description = "交易品种", requiredMode = Schema.RequiredMode.REQUIRED)
	private String symbol;
	/**
	 * 订单方向
	 */
	@NotNull
	@Schema(description = "订单方向", requiredMode = Schema.RequiredMode.REQUIRED)
	private TradeDirection buySell;
	/**
	 * 订单类型
	 */
	@NotNull
	@Schema(description = "订单类型", requiredMode = Schema.RequiredMode.REQUIRED)
	private OrderType type;
	/**
	 * 保证金类型
	 */
	@Schema(description = "保证金类型", requiredMode = Schema.RequiredMode.REQUIRED)
	private MarginType marginType;
	/**
	 * 限价价格
	 */
	@Schema(description = "限价价格")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal limitPrice;
	/**
	 * 订单保证金
	 */
	@NotNull
	@Schema(description = "订单保证金", requiredMode = Schema.RequiredMode.REQUIRED)
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal baseMargin;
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
	/**
	 * 杠杆倍数
	 */
	@Schema(description = "杠杆倍数")
	private Integer leverageMultiple;
	/**
	 * 创建原因
	 */
	@Schema(description = "创建原因")
	private OrderCreateReason createReason;

}
