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
@ApiModel(value = "根据基础保证金计算手数", description = "根据基础保证金计算手数")
public class OrderMarginToVolumeVO implements Serializable {

	private static final long serialVersionUID = 1L;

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
	 * 杠杆倍数
	 */
	@ApiModelProperty(value = "杠杆倍数")
	private Integer leverageMultiple;
	/**
	 * 订单基础保证金
	 */
	@NotNull
	@ApiModelProperty(value = "订单基础保证金", required = true)
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal baseMargin;

}
