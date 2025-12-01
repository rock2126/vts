package org.trade.activity.vo;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class SymbolGroupVO {

	@ApiModelProperty(value = "交易品种组ID")
	@JsonSerialize(using = ToStringSerializer.class)
	private Long symbolGroupId;

	@ApiModelProperty(value = "交易品种组名称")
	private String symbolGroupName;

	@ApiModelProperty(value = "赠金")
	private BigDecimal rewardAmount;

}
