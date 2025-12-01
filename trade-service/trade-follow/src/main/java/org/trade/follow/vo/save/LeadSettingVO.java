package org.trade.follow.vo.save;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.springblade.common.serialize.BigDecimalSerialize;

import javax.validation.constraints.NotBlank;
import java.io.Serializable;
import java.math.BigDecimal;

@Data
public class LeadSettingVO implements Serializable {

	/**
	 * 带单人Id
	 */
	@ApiModelProperty(value = "带单人Id")
	@JsonSerialize(using = ToStringSerializer.class)
	private Long leadId;

	@ApiModelProperty(value = "项目名称")
	private String projectName;

	@ApiModelProperty(value = "头像")
	private String imageUrl;

	@ApiModelProperty(value = "利润分成比例")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal profitSharingRatio;

	@ApiModelProperty(value = "资产要求")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal assetRequirement;

	@ApiModelProperty(value = "最大支持人数")
	private Integer maxSupportCount;
	@ApiModelProperty(value = "资产规模")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal assetScale;

	@ApiModelProperty(value = "标签")
	private String tags;
}
