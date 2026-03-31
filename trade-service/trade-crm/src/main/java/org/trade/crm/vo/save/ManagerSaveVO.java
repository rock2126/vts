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
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.trade.crm.entity.ManagerEntity;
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
public class ManagerSaveVO implements Serializable {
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
	@NotBlank(message = "{param.not_null}")
	@Schema(description = "账号", requiredMode = Schema.RequiredMode.REQUIRED)
	private String account;
	/**
	 * 密码
	 */
	@Schema(description = "密码【加密】")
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
	private Integer status;
	/**
	 * 角色id
	 */
	@NotBlank(message = "{param.not_null}")
	@Schema(description = "角色id", requiredMode = Schema.RequiredMode.REQUIRED)
	private String roleId;
	/**
	 * 部门id
	 */
//	@Schema(description = "部门id")
//	private String deptId;
	/**
	 * 岗位id
	 */
//	@NotBlank(message = "{param.not_null}")
//	@Schema(description = "岗位id", requiredMode = Schema.RequiredMode.REQUIRED)
//	private String postId;

	// ------------------------------- 经理信息 -------------------------------

	/**
	 * 客户组
	 */
	@Schema(description = "客户组")
	private String clientGroup;
	/**
	 * 备注
	 */
	@Schema(description = "备注")
	private String remark;
	/**
	 * IP白名单
	 */
	@Schema(description = "IP白名单")
	private String ipWhitelist;
}
