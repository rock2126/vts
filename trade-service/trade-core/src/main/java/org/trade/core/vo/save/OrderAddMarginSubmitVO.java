package org.trade.core.vo.save;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import org.trade.core.serialize.BigDecimalSerialize;

import jakarta.validation.constraints.NotNull;
import java.io.Serializable;
import java.math.BigDecimal;

@Data
@Schema(description = "订单追加保证金", description = "订单追加保证金 ")
public class OrderAddMarginSubmitVO implements Serializable {

	private static final long serialVersionUID = 1L;

	/**
	 * 持仓订单号
	 */
	@NotNull(message = "{param.not_null}")
	@JsonSerialize(using = ToStringSerializer.class)
	@Schema(description = "持仓订单号", requiredMode = Schema.RequiredMode.REQUIRED)
	private Long bagOrderId;
	/**
	 * 追加保证金
	 */
	@NotNull(message = "{param.not_null}")
	@JsonSerialize(using = BigDecimalSerialize.class)
	@Schema(description = "追加保证金", requiredMode = Schema.RequiredMode.REQUIRED)
	private BigDecimal addMargin;

}
