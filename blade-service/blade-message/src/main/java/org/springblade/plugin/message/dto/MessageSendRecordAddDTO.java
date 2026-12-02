package org.springblade.plugin.message.dto;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import org.springblade.plugin.message.entity.MessageSendRecordsEntity;
import org.springblade.plugin.message.enums.MessageStatusEnum;
import org.springblade.plugin.message.enums.RecipientTypeEnum;
import org.springblade.plugin.message.enums.SendTimeEnum;

import java.util.Date;

@Data
public class MessageSendRecordAddDTO {

//	@JsonSerialize(using = ToStringSerializer.class)
//	@Schema(description = "主键")
//	private Long id;

	@Schema(description = "标题")
	private String title;

	@Schema(description = "内容")
	private String content;

	@Schema(description = "客户组ID")
	private String clientGroupIds;

	@Schema(description = "账户组ID，多个逗号隔开")
	private String accountGroupId;

	@Schema(description = "用户UID，多个逗号隔开")
	private String userUid;

	@Schema(description = "接收对象类型（ALL_USERS全部用户，CLIENT_GROUP客户组，CUSTOMER客户，ACCOUNT_TYPE账户类型）")
	private RecipientTypeEnum recipientType;

	@Schema(description = "定时发送时间")
	private Date scheduledTime;

	@Schema(description = "IMMEDIATE即时发送，SCHEDULED定时发送")
	private SendTimeEnum immediateSend;


}
