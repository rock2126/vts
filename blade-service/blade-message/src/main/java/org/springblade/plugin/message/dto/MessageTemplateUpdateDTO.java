package org.springblade.plugin.message.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
public class MessageTemplateUpdateDTO {

	@Schema(description = "主键ID")
	private Long id;

	@Schema(description = "发送开关")
	private Boolean sendSwitch;


}
