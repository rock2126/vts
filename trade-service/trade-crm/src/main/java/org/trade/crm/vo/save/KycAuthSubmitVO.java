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
package org.trade.crm.vo.save;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.trade.crm.enums.IdentificationType;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.io.Serializable;

/**
 * KYC身份认证 提交审核
 *
 * @author trade
 * @since 2024-05-11
 */
@Data
@ApiModel(value = "KycAuthSubmitVO对象", description = "KYC身份认证提交审核")
public class KycAuthSubmitVO implements Serializable {
	private static final long serialVersionUID = 1L;

	/**
	 * 国家
	 */
	@ApiModelProperty(value = "国家")
	private String country;
	/**
	 * 证件类型
	 */
	@NotNull(message = "{param.not_null}")
	@ApiModelProperty(value = "证件类型", required = true)
	private IdentificationType identificationType;
	/**
	 * 姓(姓氏)
	 */
	@NotBlank(message = "{param.not_null}")
	@ApiModelProperty(value = "姓(姓氏)", required = true)
	private String lastName;
	/**
	 * 名(名字)
	 */
	@NotBlank(message = "{param.not_null}")
	@ApiModelProperty(value = "名(名字)", required = true)
	private String firstName;
	/**
	 * 证件号
	 */
	@NotBlank(message = "{param.not_null}")
	@ApiModelProperty(value = "证件号", required = true)
	private String identificationCode;
	/**
	 * 认证图片
	 */
	@NotBlank(message = "{param.not_null}")
	@ApiModelProperty(value = "认证图片", required = true)
	private String authImgsUrl;

}
