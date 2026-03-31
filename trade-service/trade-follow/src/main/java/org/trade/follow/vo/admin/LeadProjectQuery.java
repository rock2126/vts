package org.trade.follow.vo.admin;


import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
public class LeadProjectQuery {

	@Schema(description = "分组名称")
	private String groupName;
	@Schema(description = "项目状态 0=关  1=开")
	private Integer openFlag;
	@Schema(description = "带单人UUId")
	@JsonSerialize(using = ToStringSerializer.class)
	private Long leadId;
}
