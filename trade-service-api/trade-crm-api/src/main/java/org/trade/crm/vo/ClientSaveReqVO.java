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
package org.trade.crm.vo;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import org.trade.crm.enums.UsableStatus;

import jakarta.validation.constraints.NotBlank;
import java.io.Serializable;
import java.util.Date;

/**
 * 经理用户 视图实体类
 *
 * @author trade
 * @since 2024-05-19
 */
@Data
public class ClientSaveReqVO implements Serializable {
	private static final long serialVersionUID = 1L;

	// ------------------------------- 用户信息 -------------------------------

	/**
	 * 主健ID
	 */
	@JsonSerialize(using = ToStringSerializer.class)
	@Schema(description = "主健ID")
	private Long id;
	/**
	 * 账号
	 */
//	@NotBlank(message = "{param.not_null}")
//	@Schema(description = "账号", requiredMode = Schema.RequiredMode.REQUIRED)
//	private String account;
	/**
	 * 密码
	 */
	@NotBlank(message = "{param.not_null}")
	@Schema(description = "密码")
	private String password;
	/**
	 * 昵称
	 */
	@Schema(description = "昵称")
	private String name;
	/**
	 * 真名
	 */
	@Schema(description = "真名")
	private String realName;
	/**
	 * 头像
	 */
	@Schema(description = "头像")
	private String avatar;
	/**
	 * 邮箱
	 */
	@Schema(description = "邮箱")
	private String email;
	/**
	 * 手机号码区域代码
	 */
	@Schema(description = "手机号码区域代码")
	private String phoneAreaCode;
	/**
	 * 手机
	 */
	@Schema(description = "手机")
	private String phone;
	/**
	 * 生日
	 */
	@Schema(description = "生日")
	private Date birthday;
	/**
	 * 性别
	 */
	@Schema(description = "性别")
	private Integer sex;
	/**
	 * 状态
	 */
	@Schema(description = "状态")
	private UsableStatus status;

	// ------------------------------- 客户信息 -------------------------------

	/**
	 * 客户组ID
	 */
	@JsonSerialize(using = ToStringSerializer.class)
	@Schema(description = "客户组ID")
	private Long clientGroupId;
	/**
	 * 国家
	 */
	@Schema(description = "国家")
	private String country;
	/**
	 * 地址
	 */
	@Schema(description = "地址")
	private String address;
	/**
	 * 备注
	 */
	@Schema(description = "备注")
	private String remark;

	@JsonSerialize(using = ToStringSerializer.class)
	@Schema(description = "账户组ID")
	private Long accountGroupId;

	@Schema(description = "用户类型")
	private Integer userType;

	@Schema(description = "客户组码123456")
	private String code;

}
