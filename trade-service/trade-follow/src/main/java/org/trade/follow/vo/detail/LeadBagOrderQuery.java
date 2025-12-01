package org.trade.follow.vo.detail;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class LeadBagOrderQuery {
	@ApiModelProperty(value = "带单人Id")
	@JsonSerialize(using = ToStringSerializer.class)
	private Long leadId;
	@ApiModelProperty(value = "开始时间")
	private LocalDateTime startTime;
	@ApiModelProperty(value = "结束时间")
	private LocalDateTime endTime;
	@ApiModelProperty(value = "分组名称")
	private String groupName;
	@ApiModelProperty(value = "分组名称")
	private Long tradeAccountId;
	@ApiModelProperty(value = "项目名称")
	private String projectName;
	@ApiModelProperty(value = "订单Id")
	@JsonSerialize(using = ToStringSerializer.class)
	private Long orderId;
}
