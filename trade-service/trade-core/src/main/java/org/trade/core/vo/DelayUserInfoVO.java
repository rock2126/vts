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
package org.trade.core.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.trade.core.entity.DelayUserEntity;

/**
 * 交易延迟用户记录 视图实体类
 *
 * @author BladeX
 * @since 2025-02-10
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class DelayUserInfoVO extends DelayUserEntity {
	private static final long serialVersionUID = 1L;

	/**
	 * 账号
	 */
	@ApiModelProperty(value = "账号")
	private String account;

	/**
	 * 邮箱
	 */
	@ApiModelProperty(value = "邮箱")
	private String email;

	/**
	 * 手机
	 */
	@ApiModelProperty(value = "手机")
	private String phone;

}
