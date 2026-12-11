package org.trade.social.vo.save;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import org.springblade.common.serialize.BigDecimalSerialize;

import jakarta.validation.constraints.NotBlank;
import java.io.Serializable;
import java.math.BigDecimal;

@Data
public class LeadSettingVO implements Serializable {

	/**
	 * 带单人Id
	 */
	@Schema(description = "带单人Id")
	@JsonSerialize(using = ToStringSerializer.class)
	private Long leadId;

	@Schema(description = "项目名称")
	private String projectName;

	@Schema(description = "头像")
	private String imageUrl;

	@Schema(description = "利润分成比例")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal profitSharingRatio;

	@Schema(description = "资产要求")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal assetRequirement;

	@Schema(description = "最大支持人数")
	private Integer maxSupportCount;
	@Schema(description = "资产规模")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal assetScale;

	@Schema(description = "标签")
	private String tags;

	@Schema(description = "简介")
	private String desc;
}
