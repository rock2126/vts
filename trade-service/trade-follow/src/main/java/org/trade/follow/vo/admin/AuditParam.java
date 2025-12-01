package org.trade.follow.vo.admin;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class AuditParam extends LeadProjectSettingVO {

	@ApiModelProperty(value = "审核状态")
	private Integer auditStatus;
	@ApiModelProperty(value = "审核原因")
	private String auditReason;
}
