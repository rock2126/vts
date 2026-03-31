package org.trade.core.dto;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.trade.core.enums.MarginType;
import org.trade.core.enums.OrderCreateReason;
import org.trade.core.enums.OrderType;
import org.trade.core.enums.TradeDirection;
import org.trade.core.serialize.BigDecimalSerialize;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "持仓单爆仓", description = "持仓单爆仓 ")
public class BagOrderStopOutDTO implements Serializable {

	private static final long serialVersionUID = 1L;

	/**
	 * 执行订单号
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
	 * 订单数量
	 */
	@NotNull
	@Schema(description = "订单数量", requiredMode = Schema.RequiredMode.REQUIRED)
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal orderVolume;
	/**
	 * 创建原因
	 */
	@Schema(description = "创建原因")
	private OrderCreateReason createReason;

}
