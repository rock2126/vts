package org.trade.operation.vo;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.springblade.common.serialize.BigDecimalSerialize;

import java.math.BigDecimal;

/**
 * Created by lwb on 2024/9/11.
 */
@Data
@ApiModel(value = "crm首页交易Volume", description = "crm首页交易Volume")
public class StatCrmTradingVO {

	@ApiModelProperty(value = "日期时间")
	private String showDateStr;

	@ApiModelProperty(value = "开仓交易量")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal openVolume;

	@ApiModelProperty(value = "平仓交易量")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal closeVolume;

	@ApiModelProperty(value = "交易量")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal volume;

}
