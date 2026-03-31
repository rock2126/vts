package org.trade.agent.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import org.trade.agent.enums.CountTimeTypeEnum;

@Data
public class InvitesCountDTO {
	@Schema(description = "时间类型")
	private CountTimeTypeEnum countTimeType;

	@Schema(description = "代理商ID",hidden = true)
	private Long agentId;
}
