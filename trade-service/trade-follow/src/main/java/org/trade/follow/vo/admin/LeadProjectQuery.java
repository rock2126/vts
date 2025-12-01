package org.trade.follow.vo.admin;


import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class LeadProjectQuery {

	@ApiModelProperty(value = "分组名称")
	private String groupName;
	@ApiModelProperty(value = "项目状态 0=关  1=开")
	private Integer openFlag;
	@ApiModelProperty(value = "带单人UUId")
	@JsonSerialize(using = ToStringSerializer.class)
	private Long leadId;
}
