package org.springblade.plugin.email.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import org.springblade.plugin.email.entity.EmailChannel;
import org.springblade.plugin.email.enums.EnableStatusEnum;
import org.springblade.plugin.email.enums.StatusTypeEnum;

@Data
public class EmailChannelUpdateDTO{

	@Schema(description = "主键ID")
	private Long id;

	@Schema(description = "状态")
	private StatusTypeEnum status;


}
