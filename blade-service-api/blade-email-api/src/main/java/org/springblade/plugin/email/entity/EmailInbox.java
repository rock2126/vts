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

import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.springblade.core.tenant.mp.TenantEntity;
import org.springframework.format.annotation.DateTimeFormat;

import java.util.Date;

/**
 * 收件箱实体类
 *
 * @author Ricky
 * @since 2021-05-12
 */
@Data
@TableName("blade_email_inbox")
@EqualsAndHashCode(callSuper = true)
@Schema(description = "EmailInbox对象", description = "收件箱")
public class EmailInbox extends TenantEntity {

	private static final long serialVersionUID = 1L;

	/**
	 * 所属邮箱标识ID
	 */
	@Schema(description = "所属邮箱标识ID")
	private Long cofMailId;

	/**
	 * 邮件服务器标识ID
	 */
	@Schema(description = "邮件服务器标识ID")
	private String uId;
	/**
	* 主题
	*/
	@Schema(description = "主题")
	private String subject;
	/**
	* 发件人
	*/
	@Schema(description = "发件人")
	private String fromUser;
	/**
	* 收件人
	*/
	@Schema(description = "收件人")
	private String toUser;
	/**
	* 抄送人
	*/
	@Schema(description = "抄送人")
	private String ccUser;
	/**
	* 密送人
	*/
	@Schema(description = "密送人")
	private String bccUser;
	/**
	* 邮件内容
	*/
	@Schema(description = "邮件内容")
	private String content;

	/**
	 * 附件信息
	 */
	@Schema(description = "附件信息")
	private String attachInfo;

	@DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss"	)
	@JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss"	)
	@Schema("更新时间")
	private Date sendTime;

}
