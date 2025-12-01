package org.springblade.plugin.message.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class MessageTemplateUpdateDTO {

	@ApiModelProperty(value = "主键ID")
	private Long id;

	@ApiModelProperty(value = "发送开关")
	private Boolean sendSwitch;


}
