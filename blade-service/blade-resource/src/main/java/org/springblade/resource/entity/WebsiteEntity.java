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
package org.springblade.resource.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import java.util.Date;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import java.io.Serializable;

/**
 * StelluX网站内容 实体类
 *
 * @author BladeX
 * @since 2025-07-09
 */
@Data
@TableName("stellux_website")
@ApiModel(value = "Website对象", description = "StelluX网站内容")
public class WebsiteEntity implements Serializable {

	private static final long serialVersionUID = 1L;
	/**
	 * 主键
	 */
	@JsonSerialize(using = ToStringSerializer.class)
	@ApiModelProperty(value = "主键")
	@TableId(value = "id", type = IdType.ASSIGN_ID)
	private Long id;

	/**
	 * 类型
	 */
	@ApiModelProperty(value = "类型")
	private String blogType;
	/**
	 * 标题(中文)
	 */
	@ApiModelProperty(value = "标题(中文)")
	private String titleCn;
	/**
	 * 内容(中文)
	 */
	@ApiModelProperty(value = "内容(中文)")
	private String contentCn;
	/**
	 * 标题(英文)
	 */
	@ApiModelProperty(value = "标题(英文)")
	private String titleEn;
	/**
	 * 内容(英文)
	 */
	@ApiModelProperty(value = "内容(英文)")
	private String contentEn;
	/**
	 * 发送时间
	 */
	@ApiModelProperty(value = "发送时间")
	private Date sendTime;
	/**
	 * 创建时间
	 */
	@ApiModelProperty(value = "创建时间")
	private Date createTime;

}
