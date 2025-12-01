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
package org.springblade.system.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * 国家 实体类
 *
 * @author BladeX
 * @since 2024-07-05
 */
@Data
@TableName("blade_country")
@ApiModel(value = "Country对象", description = "国家")
public class CountryEntity implements Serializable {

	private static final long serialVersionUID = 1L;
	/**
	 * 主键
	 */
	@JsonSerialize(using = ToStringSerializer.class)
	@ApiModelProperty(value = "主键")
	@TableId(value = "id", type = IdType.ASSIGN_ID)
	private Long id;

	/**
	 * 缩码
	 */
	@ApiModelProperty(value = "缩码")
	private String abbr;
	/**
	 * 国家(地区)名(英文)
	 */
	@ApiModelProperty(value = "国家(地区)名(英文)")
	private String nameEn;
	/**
	 * 国家(地区)名(简体)
	 */
	@ApiModelProperty(value = "国家(地区)名(简体)")
	private String nameCn;
	/**
	 * 国家(地区)名(繁体)
	 */
	@ApiModelProperty(value = "国家(地区)名(繁体)")
	private String nameTw;
	/**
	 * 国际电话区号
	 */
	@ApiModelProperty(value = "国际电话区号")
	private String areaCode;
	/**
	 * 排序
	 */
	@JsonInclude(JsonInclude.Include.NON_NULL)
	@ApiModelProperty(value = "排序")
	private Integer sort;
	/**
	 * 备注
	 */
	@JsonInclude(JsonInclude.Include.NON_NULL)
	@ApiModelProperty(value = "备注")
	private String remark;

}
