package org.trade.operation.vo;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.springblade.common.serialize.BigDecimalSerialize;

import java.math.BigDecimal;


@Data
@ApiModel(value = "活跃用户数统计", description = "活跃用户数统计")
public class ActiveUserCountVO {

	@ApiModelProperty(value = "活跃百分比")
	private Long activePercentage;

	@ApiModelProperty(value = "月份")
	private String month;

	@ApiModelProperty(value = "平仓交易量")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private Long activeUsers;

	@ApiModelProperty(value = "交易量")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal volume;

}
