package org.trade.core.vo.save;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.trade.core.serialize.BigDecimalSerialize;

import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.math.BigDecimal;

@Data
@ApiModel(value = "订单提取保证金", description = "订单提取保证金 ")
public class OrderExtractMarginSubmitVO implements Serializable {

	private static final long serialVersionUID = 1L;

	/**
	 * 持仓订单号
	 */
	@NotNull(message = "{param.not_null}")
	@JsonSerialize(using = ToStringSerializer.class)
	@ApiModelProperty(value = "持仓订单号", required = true)
	private Long bagOrderId;

	/**
	 * 提取保证金
	 */
	@NotNull(message = "{param.not_null}")
	@JsonSerialize(using = BigDecimalSerialize.class)
	@ApiModelProperty(value = "提取保证金", required = true)
	private BigDecimal extractMargin;

}
