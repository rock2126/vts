package org.trade.follow.vo.admin;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import org.springblade.common.serialize.BigDecimalSerialize;

import java.io.Serializable;
import java.math.BigDecimal;

@Data
public class LeadProjectSettingVO implements Serializable {

	/**
	 * 带单人Id
	 */
	@Schema(description = "带单人Id")
	@JsonSerialize(using = ToStringSerializer.class)
	private Long leadId;

	@Schema(description = "利润分成比例限制")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal profitSharingRatioLimit;

	@Schema(description = "资产要求限制")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal assetRequirementLimit;

	@Schema(description = "最大支持人数限制")
	private Integer maxSupportCountLimit;

	@Schema(description = "资产规模限制")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal assetScaleLimit;
}
