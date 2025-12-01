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

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.trade.agent.enums.AccountypeEnum;
import org.trade.agent.enums.MoneyTypeEnum;
import org.trade.agent.enums.PlatformEnum;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * 代理商用户 数据传输对象实体类
 *
 * @author BladeX
 * @since 2025-04-09
 */
@Data
public class UserRegDTO {

	private static final long serialVersionUID = 1L;

	@ApiModelProperty(value = "邀请码,需要解密获得")
	@NotBlank(message = "{param.not_null}")
	private String invitationCode;

	@ApiModelProperty(value = "手机号")
	@NotBlank(message = "{param.not_null}")
	private String phone;

	@ApiModelProperty(value = "手机号码区域代码")
	@NotBlank(message = "{param.not_null}")
	private String phoneAreaCode;

	@ApiModelProperty(value = "验证码")
	@NotBlank(message = "{param.not_null}")
	private String checkCode;

	@ApiModelProperty(value = "邮箱")
	private String email;

	@ApiModelProperty(value = "密码")
	@NotBlank(message = "{param.not_null}")
	private String password;

	@ApiModelProperty(value = "确认密码")
	@NotBlank(message = "{param.not_null}")
	private String confirmPassword;

	@ApiModelProperty(value = "交易平台")
	@NotNull(message = "{param.not_null}")
	private PlatformEnum platformEnumType;

	@JsonSerialize(using = ToStringSerializer.class)
	@ApiModelProperty(value = "用户组ID",hidden = true)
	private Long accountGroupId;

	@ApiModelProperty(value = "帐户货币")
	@NotNull(message = "{param.not_null}")
	private MoneyTypeEnum currency;

	@ApiModelProperty(value = "国家")
	@NotBlank(message = "{param.not_null}")
	private String country;

	@ApiModelProperty(value = "注册类型")
	@NotBlank(message = "{param.not_null}")
	private String registerType;


}
