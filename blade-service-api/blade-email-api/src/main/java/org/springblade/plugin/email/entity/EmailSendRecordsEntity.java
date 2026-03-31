/*
 *      Copyright (c) 2018-2028, Chill Zhuang All rights reserved.
 *
 *  Redistribution and use in source and binary forms, with or without
 *  modification, are permitted provided that the following conditions are met:
 *
 *  Redistributions of source code must retain the above copyright notice,
 *  this list of conditions and the following disclaimer.
 *  Redistributions in binary form must reproduce the above copyright
 *  notice, this list of conditions and the following disclaimer in the
 *  documentation and/or other materials provided with the distribution.
 *  Neither the name of the dreamlu.net developer nor the names of its
 *  contributors may be used to endorse or promote products derived from
 *  this software without specific prior written permission.
 *  Author: Chill 庄骞 (smallchill@163.com)
 */
package org.springblade.plugin.email.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import org.apache.ibatis.type.JdbcType;
import org.springblade.plugin.email.enums.MessageStatusEnum;
import org.springblade.plugin.email.enums.RecipientTypeEnum;
import org.springblade.plugin.email.enums.SendTimeEnum;

import java.io.Serializable;
import java.util.Date;

/**
 * 消息模版 实体类
 *
 * @author trade
 * @since 2024-09-20
 */
@Data
@TableName("blade_email_send_records")
@Schema(description = "blade_email_send_records对象", description = "发送邮件")
public class EmailSendRecordsEntity implements Serializable {

	private static final long serialVersionUID = 1L;

	@JsonSerialize(using = ToStringSerializer.class)
	@Schema(description = "主键")
	@TableId(value = "id", type = IdType.ASSIGN_ID)
	private Long id;

	@Schema(description = "标题")
	private String title;

	@Schema(description = "内容")
	private String content;

	@Schema(description = "业务线ID")
	private String businessLine;

	@Schema(description = "账户组ID，多个逗号隔开")
	private String accountGroupId;

	@Schema(description = "用户UID，多个逗号隔开")
	private String userUid;

	@Schema(description = "接收对象类型（ALL_USERS全部用户，BUSINESS_LINE业务线，CUSTOMER客户，ACCOUNT_TYPE账户类型）")
	private RecipientTypeEnum recipientType;

	@Schema(description = "发送类型，0短信，1邮件，2站内信")
	private Integer sendType;

	@Schema(description = "状态（SENDING待发送，SUCCESS已发送，FAIL发送失败）")
	private MessageStatusEnum status;

	@Schema(description = "发送通道")
	private String sendChannel;

	@Schema(description = "定时发送时间")
	private Date scheduledTime;

	@Schema(description = "1即时发送，0定时发送")
	private SendTimeEnum immediateSend;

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
