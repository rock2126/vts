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
package org.springblade.plugin.message.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.Date;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import org.springblade.plugin.message.enums.MessageGradeEnum;
import org.springblade.plugin.message.enums.MessageTypeEnum;

import java.io.Serializable;

/**
 * 消息模版 实体类
 *
 * @author trade
 * @since 2024-09-20
 */
@Data
@TableName("blade_message_template")
@Schema(description = "MessageTemplate对象", description = "消息模版")
public class MessageTemplateEntity implements Serializable {

	private static final long serialVersionUID = 1L;
	/**
	 * 主键
	 */
	@JsonSerialize(using = ToStringSerializer.class)
	@Schema(description = "主键")
	@TableId(value = "id", type = IdType.ASSIGN_ID)
	private Long id;

	/**
	 * 消息Code
	 */
	@Schema(description = "消息Code")
	private String code;
	/**
	 * 消息类型
	 */
	@Schema(description = "发送方式")
	private MessageTypeEnum type;
	/**
	 * 标题
	 */
	@Schema(description = "标题")
	private String title;
	/**
	 * 内容
	 */
	@Schema(description = "内容")
	private String content;
	/**
	 * 消息等级
	 */
	@Schema(description = "消息等级",hidden = true)
	private MessageGradeEnum grade;
	/**
	 * 语言
	 */
	@Schema(description = "语言")
	private String language;
	/**
	 * 发送开关
	 */
	@Schema(description = "发送开关")
	private Boolean sendSwitch;
	/**
	 * 是否保存
	 */
	@Schema(description = "是否保存",hidden = true)
	private Boolean isSave;
	/**
	 * 备注
	 */
	@Schema(description = "备注")
	private String remark;
	/**
	 * 创建时间
	 */
	@Schema(description = "创建时间")
	@JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
	private Date createTime;

}
