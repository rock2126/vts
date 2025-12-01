package org.trade.follow.vo.detail;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.springblade.common.serialize.BigDecimalSerialize;

import java.math.BigDecimal;

@Data
public class FollowerInProgressBagVO {

	@ApiModelProperty(value = "项目名称")
	private String projectName;
	@ApiModelProperty(value = "账户组")
	private String groupName;

	@ApiModelProperty(value = "头像")
	private String imageUrl;

	@ApiModelProperty(value = "净利润")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal netProfitAndLoss;

	@ApiModelProperty(value = "跟单金额")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal followAmount;


	@ApiModelProperty(value = "账户保证金")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal tradeAmountTotal;


	@ApiModelProperty(value = "已实现盈亏")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal profitLoss;

	@ApiModelProperty(value = "分润金额")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal profitSharingAmount;

	@ApiModelProperty(value = "跟单人Id")
	@JsonSerialize(using = ToStringSerializer.class)
	private Long followerId;

	@ApiModelProperty(value = "跟单人交易账户Id")
	@JsonSerialize(using = ToStringSerializer.class)
	private Long tradeAccountId;

	@ApiModelProperty(value = "带单人Id")
	@JsonSerialize(using = ToStringSerializer.class)
	private Long leadId;
}
