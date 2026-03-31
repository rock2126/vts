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
package org.springblade.system.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonIgnore;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.springblade.core.tenant.mp.TenantEntity;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDateTime;
import java.util.Date;

/**
 * 实体类
 *
 * @author Chill
 */
@Data
@TableName("blade_user")
@EqualsAndHashCode(callSuper = true)
public class User extends TenantEntity {

	private static final long serialVersionUID = 1L;

	/**
	 * 用户编号
	 */
	@Schema(description = "用户编号")
	private String code;
	/**
	 * 用户平台
	 */
	@Schema(description = "用户平台")
	private Integer userType;
	/**
	 * 账号
	 */
	@Schema(description = "账号")
	private String account;
	/**
	 * 密码
	 */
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
	 * 角色id
	 */
	@Schema(description = "角色id")
	private String roleId;
	/**
	 * 部门id
	 */
	@Schema(description = "部门id")
	private String deptId;
	/**
	 * 岗位id
	 */
	@Schema(description = "岗位id")
	private String postId;

	/**
	 * 最后登录时间
	 */
	@Schema(description = "最后登录时间")
	@DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
	private LocalDateTime lastLoginTime;

	/**
	 * 最后登录IP
	 */
	@Schema(description = "最后登录IP")
	private String lastLoginIp;

	/**
	 * 最后登录地址
	 */
	@Schema(description = "最后登录地址")
	private String lastLoginAddress;

	/**
	 * 语言
	 */
	@Schema(description = "语言")
	private String language;

	@Schema(description ="谷歌验证状态（0-未绑定；1-已绑定）")
	private Integer googleStatus;


	@Schema(description ="谷歌验证秘钥")
	private String googleSecretKey;

}
