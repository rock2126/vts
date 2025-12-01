package org.trade.operation.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.trade.core.entity.TradeRecordsEntity;

import java.math.BigDecimal;

/**
 * Created by lwb on 2024/11/19.
 */
@Data
@ApiModel(value = "成交量", description = "成交量VO")
public class RradingVolumeVO {

	@ApiModelProperty(value = "月份")
	private String month;

	@ApiModelProperty(value = "成交量")
	private BigDecimal tradingVolume;

	@ApiModelProperty(value = "成交用户数")
	private Long tradingUserCount;
}

