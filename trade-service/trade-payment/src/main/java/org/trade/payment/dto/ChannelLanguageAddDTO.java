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
package org.trade.payment.dto;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.trade.payment.enums.LanguageDefEnum;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.Date;

/**
 * 渠道管理配置表 实体类
 *
 * @author sam
 * @since 2024-12-10
 */
@Data
@ApiModel(value = "渠道多语言", description = "渠道多语言")
public class ChannelLanguageAddDTO implements Serializable {

	@JsonSerialize(using = ToStringSerializer.class)
	@ApiModelProperty(value = "主键",hidden = true)
	private Long id;


	@JsonSerialize(using = ToStringSerializer.class)
	@NotNull(message = "{param.not_null}")
	@ApiModelProperty(value = "渠道ID",hidden = true)
	private Long chennelId;

	@ApiModelProperty(value = "出入金说明")
	@NotBlank(message = "{param.not_null}")
	private String explanation;

	@ApiModelProperty(value = "出入金须知")
	@NotBlank(message = "{param.not_null}")
	private String notice;


	@ApiModelProperty(value = "语言编码")
	private String language;


	@ApiModelProperty(value = "是否默认语言")
	@NotNull(message = "{param.not_null}")
	private LanguageDefEnum defaultFlag;


	/**
	 * 备注
	 */
	@ApiModelProperty(value = "备注",hidden = true)
	private String remark;


	/**
	 * 创建时间
	 */
	@ApiModelProperty(value = "创建时间",hidden = true)
	private Date createTime;


	/**
	 * 更新时间
	 */
	@ApiModelProperty(value = "更新时间",hidden = true)
	private Date updateTime;


	/**
	 * 是否删除
	 */
	@JsonIgnore
	@ApiModelProperty(value = "是否删除",hidden = true)
	private Boolean isDeleted;


}
