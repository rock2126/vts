package org.trade.activity.vo;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class SymbolGroupVO {

	@Schema(description = "交易品种组ID")
	@JsonSerialize(using = ToStringSerializer.class)
	private Long symbolGroupId;

	@Schema(description = "交易品种组名称")
	private String symbolGroupName;

	@Schema(description = "赠金")
	private BigDecimal rewardAmount;

}
