package org.trade.follow.vo.detail;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class LeadBagOrderQuery {
	@Schema(description = "带单人Id")
	@JsonSerialize(using = ToStringSerializer.class)
	private Long leadId;
	@Schema(description = "开始时间")
	private LocalDateTime startTime;
	@Schema(description = "结束时间")
	private LocalDateTime endTime;
	@Schema(description = "分组名称")
	private String groupName;
	@Schema(description = "分组名称")
	private Long tradeAccountId;
	@Schema(description = "项目名称")
	private String projectName;
	@Schema(description = "订单Id")
	@JsonSerialize(using = ToStringSerializer.class)
	private Long orderId;
}
