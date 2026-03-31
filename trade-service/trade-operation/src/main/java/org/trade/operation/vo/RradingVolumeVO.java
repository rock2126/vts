package org.trade.operation.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import org.trade.core.entity.TradeRecordsEntity;

import java.math.BigDecimal;

/**
 * Created by lwb on 2024/11/19.
 */
@Data
@Schema(description = "成交量", description = "成交量VO")
public class RradingVolumeVO {

	@Schema(description = "月份")
	private String month;

	@Schema(description = "成交量")
	private BigDecimal tradingVolume;

	@Schema(description = "成交用户数")
	private Long tradingUserCount;
}

