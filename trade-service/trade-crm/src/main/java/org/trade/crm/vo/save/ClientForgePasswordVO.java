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

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.io.Serializable;

/**
 * 客户密码修改 视图实体类
 *
 * @author trade
 * @since 2024-05-19
 */
@Data
public class ClientForgePasswordVO implements Serializable {
	private static final long serialVersionUID = 1L;

	/**
	 * 邮箱或者手机
	 */
	@NotBlank(message = "{param.not_null}")
	@Schema(description = "邮箱或者手机", requiredMode = Schema.RequiredMode.REQUIRED)
	private String emailOrPhone;

	/**
	 * 验证码
	 */
	@NotNull(message = "{param.not_null}")
	@Schema(description = "验证码", requiredMode = Schema.RequiredMode.REQUIRED)
	private Integer validateCode;

	/**
	 * 新密码
	 */
	@NotBlank(message = "{param.not_null}")
	@Schema(description = "新密码", requiredMode = Schema.RequiredMode.REQUIRED)
	private String newPassword;
}
