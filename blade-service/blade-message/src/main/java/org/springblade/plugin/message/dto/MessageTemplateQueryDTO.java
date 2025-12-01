package org.springblade.plugin.message.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class MessageTemplateQueryDTO {

	private static final long serialVersionUID = 1L;


	@ApiModelProperty(value = "触发事件字典key")
	private String code;


	@ApiModelProperty(value = "模板标题")
	private String title;
}
