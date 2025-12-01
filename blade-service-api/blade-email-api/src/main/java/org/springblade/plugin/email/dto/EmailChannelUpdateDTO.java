package org.springblade.plugin.email.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.springblade.plugin.email.entity.EmailChannel;
import org.springblade.plugin.email.enums.EnableStatusEnum;
import org.springblade.plugin.email.enums.StatusTypeEnum;

@Data
public class EmailChannelUpdateDTO{

	@ApiModelProperty(value = "主键ID")
	private Long id;

	@ApiModelProperty(value = "状态")
	private StatusTypeEnum status;


}
