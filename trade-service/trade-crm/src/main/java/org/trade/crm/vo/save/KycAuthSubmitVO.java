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

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import org.trade.crm.enums.IdentificationType;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.io.Serializable;

/**
 * KYC身份认证 提交审核
 *
 * @author trade
 * @since 2024-05-11
 */
@Data
@Schema(description = "KycAuthSubmitVO对象", description = "KYC身份认证提交审核")
public class KycAuthSubmitVO implements Serializable {
	private static final long serialVersionUID = 1L;

	/**
	 * 国家
	 */
	@Schema(description = "国家")
	private String country;
	/**
	 * 证件类型
	 */
	@NotNull(message = "{param.not_null}")
	@Schema(description = "证件类型", requiredMode = Schema.RequiredMode.REQUIRED)
	private IdentificationType identificationType;
	/**
	 * 姓(姓氏)
	 */
	@NotBlank(message = "{param.not_null}")
	@Schema(description = "姓(姓氏)", requiredMode = Schema.RequiredMode.REQUIRED)
	private String lastName;
	/**
	 * 名(名字)
	 */
	@NotBlank(message = "{param.not_null}")
	@Schema(description = "名(名字)", requiredMode = Schema.RequiredMode.REQUIRED)
	private String firstName;
	/**
	 * 证件号
	 */
	@NotBlank(message = "{param.not_null}")
	@Schema(description = "证件号", requiredMode = Schema.RequiredMode.REQUIRED)
	private String identificationCode;
	/**
	 * 认证图片
	 */
	@NotBlank(message = "{param.not_null}")
	@Schema(description = "认证图片", requiredMode = Schema.RequiredMode.REQUIRED)
	private String authImgsUrl;

}
