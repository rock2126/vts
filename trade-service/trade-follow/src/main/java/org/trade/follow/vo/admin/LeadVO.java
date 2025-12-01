package org.trade.follow.vo.admin;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class LeadVO {

	@ApiModelProperty(value = "带单人Id")
	@JsonSerialize(using = ToStringSerializer.class)
	private Long leadId;
	@ApiModelProperty(value = "项目名称")
	private String projectName;
	@ApiModelProperty(value = "交易账户")
	@JsonSerialize(using = ToStringSerializer.class)
	private Long tradeAccountId;
	@ApiModelProperty(value = "账户组")
	private String groupName;
	@ApiModelProperty(value = "组别")
	private String groupCode;
}
