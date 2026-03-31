package org.springblade.plugin.email.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import org.springblade.plugin.email.entity.EmailChannel;

@Data
public class EmailChannelDTO extends EmailChannel {

	@Schema(description = "通道名称")
	private String channelName;

	@Schema(description = "字典通道类型key(email_channel_type)")
	private String channelTypeCode;

}
