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

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.io.Serializable;

/**
 * 客户邮箱修改 视图实体类
 *
 * @author trade
 * @since 2024-05-19
 */
@Data
public class ClientEmailEditVO implements Serializable {
	private static final long serialVersionUID = 1L;

	/**
	 * 旧邮箱验证码
	 */
	@NotNull(message = "{param.not_null}")
	@ApiModelProperty(value = "旧邮箱验证码", required = true)
	private Integer oldEmailCode;

	/**
	 * 新邮箱验证码
	 */
	@NotNull(message = "{param.not_null}")
	@ApiModelProperty(value = "新邮箱验证码", required = true)
	private Integer newEmailCode;

	/**
	 * 新邮箱
	 */
	@NotBlank(message = "{param.not_null}")
	@ApiModelProperty(value = "新邮箱", required = true)
	private String newEmail;
}
