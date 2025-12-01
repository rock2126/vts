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

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.trade.crm.enums.UsableStatus;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.Date;

/**
 * 客户手机号修改 视图实体类
 *
 * @author trade
 * @since 2024-05-19
 */
@Data
public class ClientPhoneEditVO implements Serializable {
	private static final long serialVersionUID = 1L;

	/**
	 * 旧手机验证码
	 */
	@NotNull(message = "{param.not_null}")
	@ApiModelProperty(value = "旧手机验证码", required = true)
	private Integer oldPhoneCode;

	/**
	 * 新手机验证码
	 */
	@NotNull(message = "{param.not_null}")
	@ApiModelProperty(value = "新手机验证码", required = true)
	private Integer newPhoneCode;

	/**
	 * 新手机
	 */
	@NotBlank(message = "{param.not_null}")
	@ApiModelProperty(value = "新手机", required = true)
	private String newPhone;

	/**
	 * 手机号码区域代码
	 */
	@NotBlank(message = "{param.not_null}")
	@ApiModelProperty(value = "手机号码区域代码", required = true)
	private String phoneAreaCode;
}
