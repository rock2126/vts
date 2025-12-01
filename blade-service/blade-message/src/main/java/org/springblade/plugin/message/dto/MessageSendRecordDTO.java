package org.springblade.plugin.message.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.springblade.plugin.message.enums.MessageStatusEnum;
import org.springframework.format.annotation.DateTimeFormat;

import java.util.Date;

@Data
public class MessageSendRecordDTO {
	@DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
	@ApiModelProperty(value = "开始时间")
	private Date startTime;

	@ApiModelProperty(value = "结束时间")
	@DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
	private Date endTime;

	@ApiModelProperty(value = "状态（SENDING待发送，SUCCESS已发送，FAIL发送失败）")
	private MessageStatusEnum status;

	@ApiModelProperty(value = "标题")
	private String title;

}
