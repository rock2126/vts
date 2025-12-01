package org.springblade.plugin.email.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.springblade.plugin.email.enums.StatusTypeEnum;

@Data
public class EmailTemplateUpdateDTO {

	@ApiModelProperty(value = "主键ID")
	private Long id;

	@ApiModelProperty(value = "发送开关")
	private Boolean sendSwitch;


}
