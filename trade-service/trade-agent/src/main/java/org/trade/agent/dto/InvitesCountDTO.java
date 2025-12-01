package org.trade.agent.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.trade.agent.enums.CountTimeTypeEnum;

@Data
public class InvitesCountDTO {
	@ApiModelProperty(value = "时间类型")
	private CountTimeTypeEnum countTimeType;

	@ApiModelProperty(value = "代理商ID",hidden = true)
	private Long agentId;
}
