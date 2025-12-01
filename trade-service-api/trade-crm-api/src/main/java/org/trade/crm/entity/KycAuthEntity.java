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
package org.trade.crm.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import java.util.Date;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import org.trade.crm.enums.ExamineStatus;
import org.trade.crm.enums.IdentificationType;

import java.io.Serializable;

/**
 * KYC身份认证 实体类
 *
 * @author trade
 * @since 2024-05-11
 */
@Data
@TableName("crm_kyc_auth")
@ApiModel(value = "KycAuth对象", description = "KYC身份认证")
public class KycAuthEntity implements Serializable {

	private static final long serialVersionUID = 1L;
	/**
	 * 主键
	 */
	@JsonSerialize(using = ToStringSerializer.class)
	@ApiModelProperty(value = "主键")
	@TableId(value = "id", type = IdType.ASSIGN_ID)
	private Long id;

	/**
	 * 国家
	 */
	@ApiModelProperty(value = "国家")
	private String country;
	/**
	 * 客户ID
	 */
	@JsonSerialize(using = ToStringSerializer.class)
	@ApiModelProperty(value = "客户ID")
	private Long clientId;
	/**
	 * 证件类型
	 */
	@ApiModelProperty(value = "证件类型")
	private IdentificationType identificationType;
	/**
	 * 姓(姓氏)
	 */
	@ApiModelProperty(value = "姓(姓氏)")
	private String lastName;
	/**
	 * 名(名字)
	 */
	@ApiModelProperty(value = "名(名字)")
	private String firstName;
	/**
	 * 证件号
	 */
	@ApiModelProperty(value = "证件号")
	private String identificationCode;
	/**
	 * 认证图片
	 */
	@ApiModelProperty(value = "认证图片")
	private String authImgsUrl;
	/**
	 * 备注
	 */
	@ApiModelProperty(value = "备注")
	private String remark;
	/**
	 * 创建时间
	 */
	@ApiModelProperty(value = "创建时间")
	private Date createdTime;
	/**
	 * 审核人ID
	 */
	@JsonSerialize(using = ToStringSerializer.class)
	@ApiModelProperty(value = "审核人ID")
	private Long auditUserId;
	/**
	 * 审核时间
	 */
	@ApiModelProperty(value = "审核时间")
	private Date auditTime;
	/**
	 * 状态
	 */
	@ApiModelProperty(value = "状态")
	private ExamineStatus status;
	/**
	 * 是否删除
	 */
	@JsonIgnore
	@ApiModelProperty(value = "是否删除")
	private Boolean isDeleted;

}
