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
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.springblade.core.tenant.mp.TenantEntity;

/**
 * 我的邮箱配置实体类
 *
 * @author Ricky
 * @since 2021-05-12
 */
@Data
@TableName("blade_email_config")
@EqualsAndHashCode(callSuper = true)
@ApiModel(value = "EmailConfig对象", description = "我的邮箱配置")
public class EmailConfig extends TenantEntity {

	private static final long serialVersionUID = 1L;

	/**
	* 接收服务器类型
	*/
	@ApiModelProperty(value = "接收服务器类型")
	private Integer receiveType;
	/**
	 * 接收服务器地址
	 */
	@ApiModelProperty(value = "接收服务器地址")
	private String receiveHost;
	/**
	 * 接收服务器端口
	 */
	@ApiModelProperty(value = "接收服务器端口")
	private Integer receivePort;

	/**
	 * 接收是否开启SSL
	 */
	@ApiModelProperty(value = "接收是否开启SSL")
	private Integer receiveSsl;

	/**
	* 邮箱地址
	*/
	@ApiModelProperty(value = "邮箱地址")
	private String userName;
	/**
	* 密码
	*/
	@ApiModelProperty(value = "密码")
	private String password;
	/**
	* 邮箱服务器
	*/
	@ApiModelProperty(value = "邮箱服务器")
	private String smtpHost;
	/**
	* 邮件发送端口
	*/
	@ApiModelProperty(value = "邮件发送端口")
	private Integer smtpPort;
	/**
	 * SMTP是否开启SSL
	 */
	@ApiModelProperty(value = "SMTP是否开启SSL")
	private Integer smtpSsl;
	/**
	* 超时时间
	*/
	@ApiModelProperty(value = "超时时间")
	private String timeout;

	/**
	 * 初始化状态
	 */
	@ApiModelProperty(value = "初始化状态")
	private Integer initStatus;


}
