package org.springblade.plugin.message.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
public class MessageTemplateQueryDTO {

	private static final long serialVersionUID = 1L;


	@Schema(description = "触发事件字典key")
	private String code;


	@Schema(description = "模板标题")
	private String title;
}
