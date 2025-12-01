package org.trade.follow.vo.detail;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class FollowerHistoryOrderQuery {

	@ApiModelProperty(value = "跟单人Id")
	@JsonSerialize(using = ToStringSerializer.class)
	private Long followerId;
	@ApiModelProperty(value = "带单人Id")
	@JsonSerialize(using = ToStringSerializer.class)
	private Long leadId;
	@ApiModelProperty(value = "交易账户Id")
	@JsonSerialize(using = ToStringSerializer.class)
	private Long tradeAccountId;
	@ApiModelProperty(value = "订单保证金")
	private LocalDateTime startTime;
	@ApiModelProperty(value = "订单保证金")
	private LocalDateTime endTime;
	@ApiModelProperty(value = "跟单类型：10 表示固定金额，20 表示固定比例")
	private Integer followerType;
	@ApiModelProperty(value = "跟单订单Id")
	@JsonSerialize(using = ToStringSerializer.class)
	private Long followerOrderId;


}
