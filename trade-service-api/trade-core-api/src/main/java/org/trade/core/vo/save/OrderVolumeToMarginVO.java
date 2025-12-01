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
@ApiModel(value = "根据手数计算基础保证金", description = "根据手数计算基础保证金")
public class OrderVolumeToMarginVO implements Serializable {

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
	 * 订单数量
	 */
	@NotNull
	@ApiModelProperty(value = "订单数量", required = true)
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal orderVolume;

}
