package org.trade.operation.vo;

import com.alibaba.excel.annotation.ExcelProperty;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import org.springblade.common.serialize.BigDecimalSerialize;

import java.math.BigDecimal;

/**
 *
 * Created by lwb on 2024/8/2.
 */
@Data
@Schema(description = "盈利产品排行", description = "盈利产品排行")
public class StatProfitVO {

	@Schema(description = "产品名称")
	private String symbol;

	@Schema(description = "交易次数")
	private Integer tradeCount;

	@Schema(description = "交易手数")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal tradingVolume;

	@Schema(description = "盈亏金额")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal profit;

	@Schema(description = "交易人次")
	private Integer personCount;
}
