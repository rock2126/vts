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
@Schema(description = "根据基础保证金计算手数", description = "根据基础保证金计算手数")
public class OrderMarginToVolumeVO implements Serializable {

	private static final long serialVersionUID = 1L;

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
	 * 杠杆倍数
	 */
	@Schema(description = "杠杆倍数")
	private Integer leverageMultiple;
	/**
	 * 订单基础保证金
	 */
	@NotNull
	@Schema(description = "订单基础保证金", requiredMode = Schema.RequiredMode.REQUIRED)
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal baseMargin;

}
