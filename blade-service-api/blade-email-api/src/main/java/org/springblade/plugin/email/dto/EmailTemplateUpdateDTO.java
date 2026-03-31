package org.springblade.plugin.email.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import org.springblade.plugin.email.enums.StatusTypeEnum;

@Data
public class EmailTemplateUpdateDTO {

	@Schema(description = "主键ID")
	private Long id;

	@Schema(description = "发送开关")
	private Boolean sendSwitch;


}
