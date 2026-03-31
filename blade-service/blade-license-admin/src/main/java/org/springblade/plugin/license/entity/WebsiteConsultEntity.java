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
package org.springblade.plugin.license.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.Date;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import java.io.Serializable;

/**
 * 官网留言咨询 实体类
 *
 * @author BladeX
 * @since 2025-05-22
 */
@Data
@TableName("tb_website_consult")
@Schema(description = "WebsiteConsult对象", description = "官网留言咨询")
public class WebsiteConsultEntity implements Serializable {

	private static final long serialVersionUID = 1L;
	/**
	 * 主键
	 */
	@JsonSerialize(using = ToStringSerializer.class)
	@Schema(description = "主键")
	@TableId(value = "id", type = IdType.AUTO)
	private Long id;

	/**
	 * 姓
	 */
	@Schema(description = "姓")
	private String surname;
	/**
	 * 名
	 */
	@Schema(description = "名")
	private String name;
	/**
	 * 邮箱
	 */
	@Schema(description = "邮箱")
	private String email;
	/**
	 * 手机
	 */
	@Schema(description = "手机")
	private String phone;
	/**
	 * 公司
	 */
	@Schema(description = "公司")
	private String company;
	/**
	 * 咨询内容
	 */
	@Schema(description = "咨询内容")
	private String consultation;
	/**
	 * 请求IP
	 */
	@Schema(description = "请求IP")
	private String ip;
	/**
	 * 创建时间
	 */
	@Schema(description = "创建时间")
	private Date createTime;

}
