package org.trade.social.vo.detail;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import org.springblade.common.serialize.BigDecimalSerialize;

import java.io.Serializable;
import java.math.BigDecimal;

@Data
public class LeadManagementVO implements Serializable {

	@Schema(description = "带单人Id")
	@JsonSerialize(using = ToStringSerializer.class)
	private Long leadId;

	@Schema(description = "项目名称")
	private String projectName;

	@Schema(description = "头像")
	private String imageUrl;

	@Schema(description = "交易账户Id")
	@JsonSerialize(using = ToStringSerializer.class)
	private Long tradeAccountId;

	@Schema(description = "分组名称")
	private String groupName;

	@Schema(description = "分润总和")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal shareProfitTotal;

	@Schema(description = "今日分润")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal shareProfitToday;

	@Schema(description = "跟单人数")
	@JsonSerialize(using = ToStringSerializer.class)
	private Long followerNumber;

	@Schema(description = "入住天数")
	@JsonSerialize(using = ToStringSerializer.class)
	private Long createDayTotal;

	@Schema(description = "带单保证金额余额")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal remainingGuaranteedAmount;

	@Schema(description = "资产管理规模")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal assetScaleTotal;

	@Schema(description = "分润比例")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal profitSharingRatio;

	@Schema(description = "是否被禁用")
	private Integer enabledFlag;
	@Schema(description = "是否开启带单")
	private Integer openFlag;
	@Schema(description = "组别")
	private String groupCode;

}
