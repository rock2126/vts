package org.trade.follow.vo.admin;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = false)
public class AuditParam extends LeadProjectSettingVO {

	@Schema(description = "审核状态")
	private Integer auditStatus;
	@Schema(description = "审核原因")
	private String auditReason;
}
