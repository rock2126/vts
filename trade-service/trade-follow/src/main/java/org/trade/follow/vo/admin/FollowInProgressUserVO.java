package org.trade.follow.vo.admin;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.springblade.common.serialize.BigDecimalSerialize;

import java.math.BigDecimal;

@Data
public class FollowInProgressUserVO {
	@ApiModelProperty(value = "跟单人uuid")
	@JsonSerialize(using = ToStringSerializer.class)
	private Long followerId;
	@ApiModelProperty(value = "交易账户Id")
	@JsonSerialize(using = ToStringSerializer.class)
	private Long tradeAccountId;
	@ApiModelProperty(value = "类型 10=固定金额 20=固定比例")
	private Integer type;
	@ApiModelProperty(value = "账户余额")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal money;
	@ApiModelProperty(value = "净盈亏")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal netProfitAndLoss;


	@ApiModelProperty(value = "已实现盈亏")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal profitLoss;

	@ApiModelProperty(value = "分润金额")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal profitSharingAmount;
	@ApiModelProperty(value = "跟单天数")
	@JsonSerialize(using = ToStringSerializer.class)
	private Long followerDays;
}
