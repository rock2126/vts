package org.trade.social.vo.admin;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
public class LeadVO {

	@Schema(description = "带单人Id")
	@JsonSerialize(using = ToStringSerializer.class)
	private Long leadId;
	@Schema(description = "项目名称")
	private String projectName;
	@Schema(description = "交易账户")
	@JsonSerialize(using = ToStringSerializer.class)
	private Long tradeAccountId;
	@Schema(description = "账户组")
	private String groupName;
	@Schema(description = "组别")
	private String groupCode;
}
