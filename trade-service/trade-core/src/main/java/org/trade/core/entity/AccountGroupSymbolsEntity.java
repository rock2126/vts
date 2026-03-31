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
package org.trade.core.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;
import io.swagger.v3.oas.annotations.media.Schema;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import org.trade.core.enums.UsableStatus;

import java.io.Serializable;

/**
 * 交易账户组关联产品 实体类
 *
 * @author trade
 * @since 2024-04-25
 */
@Data
@TableName("trade_account_group_symbols")
@Schema(description = "AccountGroupSymbols对象", description = "交易账户组关联产品")
public class AccountGroupSymbolsEntity implements Serializable {

	private static final long serialVersionUID = 1L;
	/**
	 * 主键
	 */
	@JsonSerialize(using = ToStringSerializer.class)
	@Schema(description = "主键")
	@TableId(value = "id", type = IdType.ASSIGN_ID)
	private Long id;

	/**
	 * 关联交易账户组
	 */
	@JsonSerialize(using = ToStringSerializer.class)
	@Schema(description = "关联交易账户组")
	private Long accountGroupId;
	/**
	 * 交易品种
	 */
	@Schema(description = "交易品种")
	private String symbols;
	/**
	 * 关联交易品种配置
	 */
	@JsonSerialize(using = ToStringSerializer.class)
	@Schema(description = "关联交易品种配置")
	private Long symbolConfId;
	/**
	 * 是否默认配置
	 */
	@Schema(description = "是否默认配置")
	private Boolean isDefault;
	/**
	 * 排序
	 */
	@Schema(description = "排序")
	private Integer sort;
	/**
	 * 状态
	 */
	@Schema(description = "状态")
	private UsableStatus status;
	/**
	 * 是否删除
	 */
	@JsonIgnore
	@Schema(description = "是否删除", hidden = true)
	private Boolean isDeleted;

}
