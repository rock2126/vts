package org.springblade.plugin.email.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.springblade.plugin.email.entity.EmailChannel;

@Data
public class EmailChannelDTO extends EmailChannel {

	@ApiModelProperty(value = "通道名称")
	private String channelName;

	@ApiModelProperty(value = "字典通道类型key(email_channel_type)")
	private String channelTypeCode;

}
