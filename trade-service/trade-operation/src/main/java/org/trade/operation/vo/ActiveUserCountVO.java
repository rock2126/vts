package org.trade.operation.vo;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import org.springblade.common.serialize.BigDecimalSerialize;

import java.math.BigDecimal;


@Data
@Schema(description = "活跃用户数统计", description = "活跃用户数统计")
public class ActiveUserCountVO {

	@Schema(description = "活跃百分比")
	private Long activePercentage;

	@Schema(description = "月份")
	private String month;

	@Schema(description = "平仓交易量")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private Long activeUsers;

	@Schema(description = "交易量")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal volume;

}
