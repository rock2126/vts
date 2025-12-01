package org.springblade.plugin.message.dto;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.springblade.plugin.message.entity.MessageSendRecordsEntity;
import org.springblade.plugin.message.enums.MessageStatusEnum;
import org.springblade.plugin.message.enums.RecipientTypeEnum;
import org.springblade.plugin.message.enums.SendTimeEnum;

import java.util.Date;

@Data
public class MessageSendRecordAddDTO {

//	@JsonSerialize(using = ToStringSerializer.class)
//	@ApiModelProperty(value = "主键")
//	private Long id;

	@ApiModelProperty(value = "标题")
	private String title;

	@ApiModelProperty(value = "内容")
	private String content;

	@ApiModelProperty(value = "业务线ID")
	private String businessLine;

	@ApiModelProperty(value = "账户组ID，多个逗号隔开")
	private String accountGroupId;

	@ApiModelProperty(value = "用户UID，多个逗号隔开")
	private String userUid;

	@ApiModelProperty(value = "接收对象类型（ALL_USERS全部用户，BUSINESS_LINE业务线，CUSTOMER客户，ACCOUNT_TYPE账户类型）")
	private RecipientTypeEnum recipientType;

	@ApiModelProperty(value = "定时发送时间")
	private Date scheduledTime;

	@ApiModelProperty(value = "IMMEDIATE即时发送，SCHEDULED定时发送")
	private SendTimeEnum immediateSend;


}
