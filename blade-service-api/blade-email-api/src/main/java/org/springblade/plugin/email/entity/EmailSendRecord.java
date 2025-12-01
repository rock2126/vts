package org.springblade.plugin.email.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;

@Data
@TableName("blade_email_send_records")
public class EmailSendRecord {

	@ApiModelProperty(value = "ID")
	private Long id;

	@ApiModelProperty(value = "邮件标题")
	private String title;

	@ApiModelProperty(value = "邮件内容")
	private String content;

	@ApiModelProperty(value = "业务线ID，多个逗号隔开")
	private String businessLine;

	@ApiModelProperty(value = "用户UID，多个逗号隔开")
	private String userUid;

	@ApiModelProperty(value = "账户组ID，多个逗号隔开")
	private String accountGroupId;

	@ApiModelProperty(value = "密送人ID")
	private String bccToId;

	@ApiModelProperty(value = "接收对象类型（1全部用户，2业务线，3客户，4账户类型）")
	private Integer recipientType;

	@ApiModelProperty(value = "发送类型，0短信，1邮件，2站内信")
	private Integer sendType;

	@ApiModelProperty(value = "状态（1已发送，2待发送，3发送失败）")
	private Integer status;

	@ApiModelProperty(value = "发送通道")
	private String sendChannel;

	@ApiModelProperty(value = "定时发送时间")
	private Date scheduledTime;

	@ApiModelProperty(value = "1即时发送，0定时发送")
	private Integer immediateSend;

	@ApiModelProperty(value = "操作人")
	private Long createUser;

	@ApiModelProperty(value = "创建时间")
	private Date createTime;

	@ApiModelProperty(value = "修改时间")
	private Date updateTime;

	@ApiModelProperty(value = "修改人")
	private Long updateUser;

	@ApiModelProperty(value = "是否删除")
	private Integer isDeleted;
}
