package org.trade.follow.vo.detail;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.springblade.common.serialize.BigDecimalSerialize;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class FollowerEndVO {

	@ApiModelProperty(value = "项目名称")
	private String projectName;
	@ApiModelProperty(value = "头像")
	private String imageUrl;

	@ApiModelProperty(value = "净利润")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal netProfitAndLoss;

	@ApiModelProperty(value = "已实现盈亏")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal profitLoss;

	@ApiModelProperty(value = "跟单金额")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal followAmount;

	@ApiModelProperty(value = "跟随天数")
	@JsonSerialize(using = ToStringSerializer.class)
	private Long followerDays;

	@ApiModelProperty(value = "跟随开始时间")
	private LocalDateTime followerStartTime;
	@ApiModelProperty(value = "跟随结束时间")
	private LocalDateTime followerEndTime;

	@ApiModelProperty(value = "分润金额")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal profitSharingAmount;
	@ApiModelProperty(value = "跟单人Id")
	@JsonSerialize(using = ToStringSerializer.class)
	private Long followerId;
	@ApiModelProperty(value = "带单人Id")
	@JsonSerialize(using = ToStringSerializer.class)
	private Long leadId;
	@ApiModelProperty(value = "交易账户Id")
	@JsonSerialize(using = ToStringSerializer.class)
	private Long tradeAccountId;
}
