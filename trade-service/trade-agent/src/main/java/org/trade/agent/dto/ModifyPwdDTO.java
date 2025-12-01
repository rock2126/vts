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
package org.trade.agent.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * 代理商用户 数据传输对象实体类
 *
 * @author BladeX
 * @since 2025-04-09
 */
@Data
public class ModifyPwdDTO {

	private static final long serialVersionUID = 1L;


	@ApiModelProperty(value = "邮箱或者手机号")
	private String emailOrPhone;

	@ApiModelProperty(value = "验证码")
	@NotNull(message = "{param.not_null}")
	private String checkCode;

	@ApiModelProperty(value = "密码")
	@NotBlank(message = "{param.not_null}")
	private String password;

	@ApiModelProperty(value = "确认密码")
	@NotBlank(message = "{param.not_null}")
	private String confirmPassword;


}
