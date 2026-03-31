package org.trade.operation.vo;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import org.springblade.common.serialize.BigDecimalSerialize;

import java.math.BigDecimal;

/**
 * Created by lwb on 2024/9/11.
 */
@Data
@Schema(description = "crm首页交易Volume", description = "crm首页交易Volume")
public class StatCrmTradingVO {

	@Schema(description = "日期时间")
	private String showDateStr;

	@Schema(description = "开仓交易量")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal openVolume;

	@Schema(description = "平仓交易量")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal closeVolume;

	@Schema(description = "交易量")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal volume;

}
