package org.springblade.plugin.email.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.Date;

@Data
@TableName("blade_email_send_records")
public class EmailSendRecord {

	@Schema(description = "ID")
	private Long id;

	@Schema(description = "邮件标题")
	private String title;

	@Schema(description = "邮件内容")
	private String content;

	@Schema(description = "客户组ID，多个逗号隔开")
	private String clientGroupIds;

	@Schema(description = "用户UID，多个逗号隔开")
	private String userUid;

	@Schema(description = "账户组ID，多个逗号隔开")
	private String accountGroupId;

	@Schema(description = "密送人ID")
	private String bccToId;

	@Schema(description = "接收对象类型（1全部用户，2客户组，3客户，4账户类型）")
	private Integer recipientType;

	@Schema(description = "发送类型，0短信，1邮件，2站内信")
	private Integer sendType;

	@Schema(description = "状态（1已发送，2待发送，3发送失败）")
	private Integer status;

	@Schema(description = "发送通道")
	private String sendChannel;

	@Schema(description = "定时发送时间")
	private Date scheduledTime;

	@Schema(description = "1即时发送，0定时发送")
	private Integer immediateSend;

	@Schema(description = "操作人")
	private Long createUser;

	@Schema(description = "创建时间")
	private Date createTime;

	@Schema(description = "修改时间")
	private Date updateTime;

	@Schema(description = "修改人")
	private Long updateUser;

	@Schema(description = "是否删除")
	private Integer isDeleted;
}
