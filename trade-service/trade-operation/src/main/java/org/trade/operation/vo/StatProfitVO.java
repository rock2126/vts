package org.trade.operation.vo;

import com.alibaba.excel.annotation.ExcelProperty;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.springblade.common.serialize.BigDecimalSerialize;

import java.math.BigDecimal;

/**
 *
 * Created by lwb on 2024/8/2.
 */
@Data
@ApiModel(value = "盈利产品排行", description = "盈利产品排行")
public class StatProfitVO {

	@ApiModelProperty(value = "产品名称")
	private String symbol;

	@ApiModelProperty(value = "交易次数")
	private Integer tradeCount;

	@ApiModelProperty(value = "交易手数")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal tradingVolume;

	@ApiModelProperty(value = "盈亏金额")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal profit;

	@ApiModelProperty(value = "交易人次")
	private Integer personCount;
}
