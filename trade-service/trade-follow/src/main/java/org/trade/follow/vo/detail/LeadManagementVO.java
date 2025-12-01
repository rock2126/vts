package org.trade.follow.vo.detail;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.springblade.common.serialize.BigDecimalSerialize;

import java.io.Serializable;
import java.math.BigDecimal;

@Data
public class LeadManagementVO implements Serializable {

	@ApiModelProperty(value = "带单人Id")
	@JsonSerialize(using = ToStringSerializer.class)
	private Long leadId;

	@ApiModelProperty(value = "项目名称")
	private String projectName;

	@ApiModelProperty(value = "头像")
	private String imageUrl;

	@ApiModelProperty(value = "交易账户Id")
	@JsonSerialize(using = ToStringSerializer.class)
	private Long tradeAccountId;

	@ApiModelProperty(value = "分组名称")
	private String groupName;

	@ApiModelProperty(value = "分润总和")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal shareProfitTotal;

	@ApiModelProperty(value = "今日分润")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal shareProfitToday;

	@ApiModelProperty(value = "跟单人数")
	@JsonSerialize(using = ToStringSerializer.class)
	private Long followerNumber;

	@ApiModelProperty(value = "入住天数")
	@JsonSerialize(using = ToStringSerializer.class)
	private Long createDayTotal;

	@ApiModelProperty(value = "带单保证金额余额")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal remainingGuaranteedAmount;

	@ApiModelProperty(value = "资产管理规模")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal assetScaleTotal;

	@ApiModelProperty(value = "分润比例")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal profitSharingRatio;

	@ApiModelProperty(value = "是否被禁用")
	private Integer enabledFlag;
	@ApiModelProperty(value = "是否开启带单")
	private Integer openFlag;
	@ApiModelProperty(value = "组别")
	private String groupCode;

}
