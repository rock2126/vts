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
package org.trade.core.vo.save;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * 交易账户创建
 *
 * @author trade
 * @since 2024-04-24
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class AccountCreateVO implements Serializable {
	private static final long serialVersionUID = 1L;

	/**
	 * 客户ID
	 */
	@JsonSerialize(using = ToStringSerializer.class)
	@Schema(description = "客户ID", requiredMode = Schema.RequiredMode.REQUIRED)
	private Long clientId;
	/**
	 * 账户组ID
	 */
	@JsonSerialize(using = ToStringSerializer.class)
	@Schema(description = "账户组ID", requiredMode = Schema.RequiredMode.REQUIRED)
	private Long accountGroupId;
	/**
	 * 名称
	 */
	@Schema(description = "名称")
	private String name;
	/**
	 * 备注
	 */
	@Schema(description = "备注")
	private String remark;

}
