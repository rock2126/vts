package org.trade.follow.vo.detail;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class FollowerHistoryOrderQuery {

	@Schema(description = "跟单人Id")
	@JsonSerialize(using = ToStringSerializer.class)
	private Long followerId;
	@Schema(description = "带单人Id")
	@JsonSerialize(using = ToStringSerializer.class)
	private Long leadId;
	@Schema(description = "交易账户Id")
	@JsonSerialize(using = ToStringSerializer.class)
	private Long tradeAccountId;
	@Schema(description = "订单保证金")
	private LocalDateTime startTime;
	@Schema(description = "订单保证金")
	private LocalDateTime endTime;
	@Schema(description = "跟单类型：10 表示固定金额，20 表示固定比例")
	private Integer followerType;
	@Schema(description = "跟单订单Id")
	@JsonSerialize(using = ToStringSerializer.class)
	private Long followerOrderId;


}
