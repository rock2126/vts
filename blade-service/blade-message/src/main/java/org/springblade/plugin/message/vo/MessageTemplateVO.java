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
package org.springblade.plugin.message.vo;

import com.baomidou.mybatisplus.annotation.TableId;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.v3.oas.annotations.media.Schema;
import org.springblade.plugin.message.entity.MessageTemplateEntity;
import org.springblade.core.tool.node.INode;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.springblade.plugin.message.enums.MessageTypeEnum;

import java.util.Date;
import java.util.List;

/**
 * 消息模版 视图实体类
 *
 * @author trade
 * @since 2024-09-20
 */
@Data
public class MessageTemplateVO {
	private static final long serialVersionUID = 1L;


	/**
	 * 主键
	 */
	@JsonSerialize(using = ToStringSerializer.class)
	@Schema(description = "消息模板ID")
	private Long id;

	/**
	 * 消息Code
	 */
	@Schema(description = "触发事件字典key")
	private String code;
	/**
	 * 消息类型
	 */
	@Schema(description = "发送方式")
	private MessageTypeEnum type;
	/**
	 * 标题
	 */
	@Schema(description = "默认标题")
	private String title;
	/**
	 * 内容
	 */
	@Schema(description = "默认内容")
	private String content;

	/**
	 * 语言
	 */
	@Schema(description = "默认语言")
	private String language;
	/**
	 * 发送开关
	 */
	@Schema(description = "发送开关")
	private Boolean sendSwitch;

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

	@Schema(description = "消息多语言模板列表")
	private List<MessageTemplateLanguageVO> messageTemplateLanguageVOList;
}
