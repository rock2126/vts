package org.trade.core.dto;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.trade.core.serialize.BigDecimalSerialize;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 监听完成
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(value = "限价单监听完成DTO", description = "限价单监听完成DTO")
public class ListenerFinshDTO implements Serializable {
	private static final long serialVersionUID = 1L;

	/**
	 * 订单ID
	 */
	@JsonSerialize(using = ToStringSerializer.class)
	@ApiModelProperty(value = "订单ID")
	private Long orderId;

	/**
	 * 价格
	 */
//	@ApiModelProperty(value = "价格")
//	@JsonSerialize(using = BigDecimalSerialize.class)
//	private BigDecimal price;

	/**
	 * 价格ID
	 */
//	@ApiModelProperty(value = "价格ID")
//	private String priceId;
}
