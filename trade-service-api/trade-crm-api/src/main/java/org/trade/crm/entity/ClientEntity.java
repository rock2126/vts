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
import lombok.Data;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import org.trade.crm.enums.IdentificationType;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.io.Serializable;

/**
 * 客户 实体类
 *
 * @author trade
 * @since 2024-05-20
 */
@Data
@TableName("crm_client")
@ApiModel(value = "Client对象", description = "客户")
public class ClientEntity implements Serializable {

	private static final long serialVersionUID = 1L;
	/**
	 * 主键
	 */
	@JsonSerialize(using = ToStringSerializer.class)
	@ApiModelProperty(value = "主键")
	@TableId(value = "id", type = IdType.ASSIGN_ID)
	private Long id;

	/**
	 * 客户组ID
	 */
	@JsonSerialize(using = ToStringSerializer.class)
	@ApiModelProperty(value = "客户组ID")
	private Long clientGroupId;
	/**
	 * 国家
	 */
	@ApiModelProperty(value = "国家")
	private String country;
	/**
	 * 地址
	 */
	@ApiModelProperty(value = "地址")
	private String address;
	/**
	 * 证件类型
	 */
	@ApiModelProperty(value = "证件类型", required = true)
	private IdentificationType identificationType;
	/**
	 * 姓(姓氏)
	 */
	@ApiModelProperty(value = "姓(姓氏)", required = true)
	private String lastName;
	/**
	 * 名(名字)
	 */
	@ApiModelProperty(value = "名(名字)", required = true)
	private String firstName;
	/**
	 * 证件号
	 */
	@ApiModelProperty(value = "证件号", required = true)
	private String identificationCode;
	/**
	 * 是否绑定银行卡
	 */
	@ApiModelProperty(value = "是否绑定银行卡")
	private Boolean isBankcardBind;
	/**
	 * 是否基础认证
	 */
	@ApiModelProperty(value = "是否基础认证")
	private Boolean isBaseAuth;
	/**
	 * 是否KYC认证
	 */
	@ApiModelProperty(value = "是否KYC认证")
	private Boolean isKycAuth;
	/**
	 * KYC身份认证ID
	 */
	@JsonSerialize(using = ToStringSerializer.class)
	@ApiModelProperty(value = "KYC身份认证ID")
	private Long kycAuthId;
	/**
	 * 备注
	 */
	@ApiModelProperty(value = "备注")
	private String remark;

	@ApiModelProperty(value = "bizToken")
	private String bizToken;

}
